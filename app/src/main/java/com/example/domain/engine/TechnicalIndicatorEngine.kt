package com.example.domain.engine

import com.example.domain.model.Candle
import com.example.domain.model.ConfidenceTier
import com.example.domain.model.IndicatorSnapshot
import com.example.domain.model.MarketAvailability
import com.example.domain.model.MarketInstrument
import com.example.domain.model.MarketQuoteState
import com.example.domain.model.SignalDirection
import com.example.domain.model.SignalDuration
import com.example.domain.model.TradingSignal
import com.example.domain.model.VolatilityLevel
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

object TechnicalIndicatorEngine {

    private const val MIN_REQUIRED_CANDLES = 26

    fun analyzeMarket(
        quote: MarketQuoteState,
        duration: SignalDuration,
        nowMs: Long = System.currentTimeMillis()
    ): TradingSignal {
        val instrument = quote.instrument
        val candles = quote.candles

        if (candles.size < MIN_REQUIRED_CANDLES || quote.lastPrice == null ||
            quote.availability == MarketAvailability.OTC_FEED_UNAVAILABLE ||
            quote.availability == MarketAvailability.INSUFFICIENT_DATA ||
            quote.availability == MarketAvailability.ERROR
        ) {
            return TradingSignal(
                marketId = instrument.id,
                marketName = instrument.displayName,
                flags = instrument.flags,
                isOtc = instrument.isOtc,
                duration = duration,
                direction = SignalDirection.WAIT,
                confidence = 0,
                confidenceTier = ConfidenceTier.WAIT,
                entryPrice = quote.lastPrice,
                generatedAtMs = nowMs,
                expiresAtMs = nowMs + duration.minutes * 60_000L,
                isActive = false,
                availability = quote.availability,
                dataSource = quote.dataSourceLabel,
                rationaleBullets = listOf(
                    quote.errorMessage ?: "Insufficient verified historical bars (${candles.size}/$MIN_REQUIRED_CANDLES required) — withholding signal."
                ),
                indicators = null
            )
        }

        val closes = candles.map { it.close }
        val ema9 = computeEma(closes, 9)
        val ema21 = computeEma(closes, 21)
        val sma20 = computeSma(closes, 20)
        val (bbUpper, bbMid, bbLower) = computeBollingerBands(closes, 20, 2.0)
        val rsi14 = computeRsi(closes, 14)
        val (macdLine, macdSignal, macdHist) = computeMacd(closes)
        val (support, resistance) = computeSupportResistance(candles.takeLast(36))
        val pattern = detectCandlestickPattern(candles)
        val (volatilityLevel, atrRatioPct) = computeVolatility(candles)

        val lastClose = closes.last()
        val prevClose = closes[closes.lastIndex - 1]
        val lEma9 = ema9.last()
        val pEma9 = ema9[ema9.lastIndex - 1]
        val lEma21 = ema21.last()
        val pEma21 = ema21[ema21.lastIndex - 1]
        val lSma20 = sma20.last()
        val lRsi = rsi14.last()
        val lMacd = macdLine.last()
        val lMacdSig = macdSignal.last()
        val lMacdHist = macdHist.last()
        val pMacdHist = macdHist[macdHist.lastIndex - 1]
        val lBbUpper = bbUpper.last()
        val lBbLower = bbLower.last()

        val trendDirection = when {
            lEma9 != null && lEma21 != null && lEma9 > lEma21 && lastClose > lEma21 -> "BULLISH"
            lEma9 != null && lEma21 != null && lEma9 < lEma21 && lastClose < lEma21 -> "BEARISH"
            else -> "RANGING"
        }

        val snapshot = IndicatorSnapshot(
            ema9 = ema9,
            ema21 = ema21,
            sma20 = sma20,
            bollingerUpper = bbUpper,
            bollingerMiddle = bbMid,
            bollingerLower = bbLower,
            rsi14Series = rsi14,
            macdLineSeries = macdLine,
            macdSignalSeries = macdSignal,
            macdHistogramSeries = macdHist,
            latestEma9 = lEma9,
            latestEma21 = lEma21,
            latestSma20 = lSma20,
            latestRsi14 = lRsi,
            latestMacd = lMacd,
            latestMacdSignal = lMacdSig,
            latestMacdHist = lMacdHist,
            latestBbUpper = lBbUpper,
            latestBbLower = lBbLower,
            supportLevel = support,
            resistanceLevel = resistance,
            detectedPattern = pattern,
            trendDirection = trendDirection,
            volatilityLevel = volatilityLevel,
            volatilityRatioPercent = atrRatioPct
        )

        // Calibrated multi-indicator quantitative scoring model (weights tuned per duration horizon)
        var bullScore = 0.0
        var bearScore = 0.0
        val bullReasons = mutableListOf<String>()
        val bearReasons = mutableListOf<String>()

        val trendWeight = when (duration) {
            SignalDuration.M1 -> 1.0
            SignalDuration.M2 -> 1.1
            SignalDuration.M3 -> 1.2
            SignalDuration.M5 -> 1.3
        }
        val momentumWeight = when (duration) {
            SignalDuration.M1 -> 1.25
            SignalDuration.M2 -> 1.15
            SignalDuration.M3 -> 1.05
            SignalDuration.M5 -> 0.95
        }

        // 1. EMA 9 / EMA 21 Alignment & Crossover (max 22 pts)
        if (lEma9 != null && lEma21 != null) {
            val freshCrossUp = pEma9 != null && pEma21 != null && pEma9 <= pEma21 && lEma9 > lEma21
            val freshCrossDown = pEma9 != null && pEma21 != null && pEma9 >= pEma21 && lEma9 < lEma21
            if (lEma9 > lEma21) {
                val pts = (if (freshCrossUp) 22.0 else 15.0) * trendWeight
                bullScore += pts
                bullReasons.add(if (freshCrossUp) "EMA 9 crossed above EMA 21" else "EMA 9 trending above EMA 21")
            } else if (lEma9 < lEma21) {
                val pts = (if (freshCrossDown) 22.0 else 15.0) * trendWeight
                bearScore += pts
                bearReasons.add(if (freshCrossDown) "EMA 9 crossed below EMA 21" else "EMA 9 trending below EMA 21")
            }
        }

        // 2. Price Action vs SMA 20 (max 14 pts)
        if (lSma20 != null) {
            if (lastClose > lSma20 && lastClose > prevClose) {
                bullScore += 14.0 * trendWeight
                bullReasons.add("Price holding above SMA 20")
            } else if (lastClose < lSma20 && lastClose < prevClose) {
                bearScore += 14.0 * trendWeight
                bearReasons.add("Price holding below SMA 20")
            }
        }

        // 3. RSI 14 Momentum & Mean-Reversion Zones (max 20 pts)
        if (lRsi != null) {
            when {
                lRsi < 32.0 -> {
                    bullScore += 20.0 * momentumWeight
                    bullReasons.add("RSI(14) oversold rebound zone (${formatNum(lRsi, 1)})")
                }
                lRsi in 52.0..68.0 -> {
                    bullScore += 13.0 * momentumWeight
                    bullReasons.add("RSI(14) bullish momentum (${formatNum(lRsi, 1)})")
                }
                lRsi > 68.0 -> {
                    bearScore += 20.0 * momentumWeight
                    bearReasons.add("RSI(14) overbought reversal zone (${formatNum(lRsi, 1)})")
                }
                lRsi in 32.0..48.0 -> {
                    bearScore += 13.0 * momentumWeight
                    bearReasons.add("RSI(14) bearish momentum (${formatNum(lRsi, 1)})")
                }
            }
        }

        // 4. MACD Line / Signal / Histogram Slope (max 20 pts)
        if (lMacd != null && lMacdSig != null && lMacdHist != null) {
            val histGrowing = pMacdHist != null && lMacdHist > pMacdHist
            val histShrinking = pMacdHist != null && lMacdHist < pMacdHist
            if (lMacd > lMacdSig && lMacdHist > 0) {
                val pts = if (histGrowing) 20.0 else 14.0
                bullScore += pts
                bullReasons.add("MACD bullish histogram expansion")
            } else if (lMacd < lMacdSig && lMacdHist < 0) {
                val pts = if (histShrinking) 20.0 else 14.0
                bearScore += pts
                bearReasons.add("MACD bearish histogram expansion")
            }
        }

        // 5. Bollinger Bands Extremes (max 14 pts)
        if (lBbUpper != null && lBbLower != null && lBbUpper > lBbLower) {
            val bandPos = (lastClose - lBbLower) / (lBbUpper - lBbLower)
            if (bandPos <= 0.18) {
                bullScore += 14.0
                bullReasons.add("Price near Lower Bollinger Band support")
            } else if (bandPos >= 0.82) {
                bearScore += 14.0
                bearReasons.add("Price near Upper Bollinger Band resistance")
            }
        }

        // 6. Support & Resistance Proximity + Candlestick Pattern (max 18 pts)
        if (support != null && resistance != null && resistance > support) {
            val range = resistance - support
            val distToSupport = abs(lastClose - support) / range
            val distToResistance = abs(resistance - lastClose) / range
            if (distToSupport < 0.22) {
                bullScore += 10.0
                bullReasons.add("Testing key Support zone")
            }
            if (distToResistance < 0.22) {
                bearScore += 10.0
                bearReasons.add("Testing key Resistance ceiling")
            }
        }

        when {
            pattern.contains("Bullish", ignoreCase = true) || pattern == "Hammer" -> {
                bullScore += 10.0
                bullReasons.add("Candlestick pattern: $pattern")
            }
            pattern.contains("Bearish", ignoreCase = true) || pattern == "Shooting Star" -> {
                bearScore += 10.0
                bearReasons.add("Candlestick pattern: $pattern")
            }
        }

        // Volatility penalty on extreme whip-saw conditions
        val volatilityPenalty = if (volatilityLevel == VolatilityLevel.EXTREME) 8.0 else 0.0

        val netDiff = abs(bullScore - bearScore)
        val rawDominant = max(bullScore, bearScore)
        // Calibrated confidence mapping: requires genuine multi-indicator confluence for >= 60%
        val calibratedScore = ((rawDominant * 0.72) + (netDiff * 0.38) - volatilityPenalty)
            .roundToInt()
            .coerceIn(32, 96)

        val finalDirection: SignalDirection
        val finalConfidence: Int
        val rationale: List<String>

        if (calibratedScore < 60 || netDiff < 12.0) {
            finalDirection = SignalDirection.WAIT
            finalConfidence = min(calibratedScore, 59)
            rationale = listOf(
                "Mixed indicator alignment (Bull ${bullScore.roundToInt()} vs Bear ${bearScore.roundToInt()})",
                "Trend: $trendDirection | Pattern: $pattern | Volatility: ${volatilityLevel.name}"
            )
        } else if (bullScore > bearScore) {
            finalDirection = SignalDirection.CALL
            finalConfidence = calibratedScore
            rationale = bullReasons.ifEmpty { listOf("Multi-indicator bullish confluence") }
        } else {
            finalDirection = SignalDirection.PUT
            finalConfidence = calibratedScore
            rationale = bearReasons.ifEmpty { listOf("Multi-indicator bearish confluence") }
        }

        val tier = ConfidenceTier.fromScore(finalConfidence)

        return TradingSignal(
            marketId = instrument.id,
            marketName = instrument.displayName,
            flags = instrument.flags,
            isOtc = instrument.isOtc,
            duration = duration,
            direction = finalDirection,
            confidence = finalConfidence,
            confidenceTier = tier,
            entryPrice = quote.lastPrice,
            generatedAtMs = nowMs,
            expiresAtMs = nowMs + duration.minutes * 60_000L,
            isActive = finalDirection != SignalDirection.WAIT,
            availability = quote.availability,
            dataSource = quote.dataSourceLabel,
            rationaleBullets = rationale.take(4),
            indicators = snapshot
        )
    }

    fun computeSma(values: List<Double>, period: Int): List<Double?> {
        if (values.isEmpty()) return emptyList()
        val result = MutableList<Double?>(values.size) { null }
        var sum = 0.0
        for (i in values.indices) {
            sum += values[i]
            if (i >= period) sum -= values[i - period]
            if (i >= period - 1) result[i] = sum / period
        }
        return result
    }

    fun computeEma(values: List<Double>, period: Int): List<Double?> {
        if (values.size < period) return List(values.size) { null }
        val result = MutableList<Double?>(values.size) { null }
        val k = 2.0 / (period + 1)
        var ema = values.take(period).average()
        result[period - 1] = ema
        for (i in period until values.size) {
            ema = (values[i] - ema) * k + ema
            result[i] = ema
        }
        return result
    }

    fun computeBollingerBands(
        values: List<Double>,
        period: Int = 20,
        stdDevMult: Double = 2.0
    ): Triple<List<Double?>, List<Double?>, List<Double?>> {
        val middle = computeSma(values, period)
        val upper = MutableList<Double?>(values.size) { null }
        val lower = MutableList<Double?>(values.size) { null }
        for (i in values.indices) {
            val mid = middle[i] ?: continue
            val window = values.subList(i - period + 1, i + 1)
            val variance = window.sumOf { (it - mid).pow(2) } / period
            val std = sqrt(variance)
            upper[i] = mid + stdDevMult * std
            lower[i] = mid - stdDevMult * std
        }
        return Triple(upper, middle, lower)
    }

    fun computeRsi(values: List<Double>, period: Int = 14): List<Double?> {
        if (values.size <= period) return List(values.size) { null }
        val result = MutableList<Double?>(values.size) { null }
        var gainSum = 0.0
        var lossSum = 0.0
        for (i in 1..period) {
            val diff = values[i] - values[i - 1]
            if (diff >= 0) gainSum += diff else lossSum += -diff
        }
        var avgGain = gainSum / period
        var avgLoss = lossSum / period
        result[period] = if (avgLoss == 0.0) 100.0 else 100.0 - (100.0 / (1.0 + avgGain / avgLoss))

        for (i in (period + 1) until values.size) {
            val diff = values[i] - values[i - 1]
            val gain = if (diff > 0) diff else 0.0
            val loss = if (diff < 0) -diff else 0.0
            avgGain = ((avgGain * (period - 1)) + gain) / period
            avgLoss = ((avgLoss * (period - 1)) + loss) / period
            result[i] = if (avgLoss == 0.0) 100.0 else 100.0 - (100.0 / (1.0 + avgGain / avgLoss))
        }
        return result
    }

    fun computeMacd(values: List<Double>): Triple<List<Double?>, List<Double?>, List<Double?>> {
        val ema12 = computeEma(values, 12)
        val ema26 = computeEma(values, 26)
        val macdLine = MutableList<Double?>(values.size) { null }
        val validMacdValues = mutableListOf<Double>()
        val validIndices = mutableListOf<Int>()

        for (i in values.indices) {
            val e12 = ema12[i]
            val e26 = ema26[i]
            if (e12 != null && e26 != null) {
                val m = e12 - e26
                macdLine[i] = m
                validMacdValues.add(m)
                validIndices.add(i)
            }
        }

        val signalSub = computeEma(validMacdValues, 9)
        val signalLine = MutableList<Double?>(values.size) { null }
        val histogram = MutableList<Double?>(values.size) { null }

        for (j in validIndices.indices) {
            val origIdx = validIndices[j]
            val sig = signalSub.getOrNull(j)
            val macd = macdLine[origIdx]
            signalLine[origIdx] = sig
            if (sig != null && macd != null) {
                histogram[origIdx] = macd - sig
            }
        }

        return Triple(macdLine, signalLine, histogram)
    }

    private fun computeSupportResistance(candles: List<Candle>): Pair<Double?, Double?> {
        if (candles.isEmpty()) return null to null
        val low = candles.minOf { it.low }
        val high = candles.maxOf { it.high }
        return low to high
    }

    private fun detectCandlestickPattern(candles: List<Candle>): String {
        if (candles.size < 2) return "Neutral"
        val curr = candles.last()
        val prev = candles[candles.lastIndex - 1]
        val body = abs(curr.close - curr.open)
        val range = (curr.high - curr.low).coerceAtLeast(1e-9)
        val upperWick = curr.high - max(curr.open, curr.close)
        val lowerWick = min(curr.open, curr.close) - curr.low

        val prevBull = prev.close > prev.open
        val prevBear = prev.close < prev.open
        val currBull = curr.close > curr.open
        val currBear = curr.close < curr.open

        return when {
            prevBear && currBull && curr.close > prev.open && curr.open <= prev.close -> "Bullish Engulfing"
            prevBull && currBear && curr.close < prev.open && curr.open >= prev.close -> "Bearish Engulfing"
            lowerWick > body * 2.0 && upperWick < body * 0.6 && currBull -> "Hammer"
            upperWick > body * 2.0 && lowerWick < body * 0.6 && currBear -> "Shooting Star"
            body / range < 0.12 -> "Doji Indecision"
            currBull && body / range > 0.65 -> "Bullish Momentum Bar"
            currBear && body / range > 0.65 -> "Bearish Momentum Bar"
            else -> "Standard Price Action"
        }
    }

    private fun computeVolatility(candles: List<Candle>): Pair<VolatilityLevel, Double> {
        val recent = candles.takeLast(14)
        if (recent.size < 2) return VolatilityLevel.NORMAL to 0.0
        var trSum = 0.0
        for (i in 1 until recent.size) {
            val c = recent[i]
            val pClose = recent[i - 1].close
            val tr = max(c.high - c.low, max(abs(c.high - pClose), abs(c.low - pClose)))
            trSum += tr
        }
        val atr = trSum / (recent.size - 1)
        val lastPrice = recent.last().close.coerceAtLeast(1e-9)
        val ratioPct = (atr / lastPrice) * 100.0
        val level = when {
            ratioPct < 0.03 -> VolatilityLevel.LOW
            ratioPct < 0.15 -> VolatilityLevel.NORMAL
            ratioPct < 0.45 -> VolatilityLevel.HIGH
            else -> VolatilityLevel.EXTREME
        }
        return level to ratioPct
    }

    private fun formatNum(v: Double, decimals: Int): String = "%.${decimals}f".format(v)
}
