package com.example.domain.model

enum class MarketCategory(val label: String) {
    ALL("All"),
    OTC("OTC"),
    FOREX("Forex"),
    CRYPTO("Crypto"),
    COMMODITIES("Commodities"),
    GOLD("Gold"),
    SILVER("Silver"),
    STOCKS("Stocks"),
    INDICES("Indices")
}

enum class SignalDirection {
    CALL,
    PUT,
    WAIT
}

enum class SignalDuration(val minutes: Int, val yahooInterval: String, val yahooRange: String, val coinbaseGranularitySec: Int) {
    M1(1, "1m", "1d", 60),
    M2(2, "2m", "1d", 60),
    M3(3, "5m", "1d", 300),
    M5(5, "5m", "5d", 300)
}

enum class MarketAvailability {
    VERIFIED_LIVE,
    VERIFIED_SPOT_REF_FOR_OTC,
    OTC_FEED_UNAVAILABLE,
    INSUFFICIENT_DATA,
    ERROR
}

enum class ConfidenceTier {
    WAIT,
    WEAK,
    MODERATE,
    STRONG,
    VERY_STRONG;

    companion object {
        fun fromScore(score: Int): ConfidenceTier = when {
            score < 60 -> WAIT
            score < 70 -> WEAK
            score < 80 -> MODERATE
            score < 90 -> STRONG
            else -> VERY_STRONG
        }
    }
}

enum class VolatilityLevel {
    LOW,
    NORMAL,
    HIGH,
    EXTREME
}

enum class AccountMode {
    DEMO,
    REAL
}

enum class AccountConnectionStatus {
    NOT_CONNECTED,
    AUTHORIZATION_REQUIRED
}

enum class SignalOutcome {
    PENDING,
    WIN,
    LOSS,
    UNVERIFIED
}

data class Candle(
    val timestampMs: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Double = 0.0
)

data class MarketInstrument(
    val id: String,
    val displayName: String,
    val symbolCode: String,
    val category: MarketCategory,
    val flags: String,
    val isOtc: Boolean,
    val yahooSymbol: String?,
    val coinbaseProduct: String? = null,
    val frankfurterBase: String? = null,
    val frankfurterQuote: String? = null,
    val priceDecimals: Int = 5
)

data class MarketQuoteState(
    val instrument: MarketInstrument,
    val lastPrice: Double? = null,
    val changePercent24h: Double? = null,
    val availability: MarketAvailability = MarketAvailability.INSUFFICIENT_DATA,
    val dataSourceLabel: String = "Pending",
    val candles: List<Candle> = emptyList(),
    val updatedAtMs: Long = 0L,
    val errorMessage: String? = null
)

data class IndicatorSnapshot(
    val ema9: List<Double?>,
    val ema21: List<Double?>,
    val sma20: List<Double?>,
    val bollingerUpper: List<Double?>,
    val bollingerMiddle: List<Double?>,
    val bollingerLower: List<Double?>,
    val rsi14Series: List<Double?>,
    val macdLineSeries: List<Double?>,
    val macdSignalSeries: List<Double?>,
    val macdHistogramSeries: List<Double?>,
    val latestEma9: Double?,
    val latestEma21: Double?,
    val latestSma20: Double?,
    val latestRsi14: Double?,
    val latestMacd: Double?,
    val latestMacdSignal: Double?,
    val latestMacdHist: Double?,
    val latestBbUpper: Double?,
    val latestBbLower: Double?,
    val supportLevel: Double?,
    val resistanceLevel: Double?,
    val detectedPattern: String,
    val trendDirection: String,
    val volatilityLevel: VolatilityLevel,
    val volatilityRatioPercent: Double
)

data class TradingSignal(
    val marketId: String,
    val marketName: String,
    val flags: String,
    val isOtc: Boolean,
    val duration: SignalDuration,
    val direction: SignalDirection,
    val confidence: Int,
    val confidenceTier: ConfidenceTier,
    val entryPrice: Double?,
    val generatedAtMs: Long,
    val expiresAtMs: Long,
    val isActive: Boolean,
    val availability: MarketAvailability,
    val dataSource: String,
    val rationaleBullets: List<String>,
    val indicators: IndicatorSnapshot?
)

data class ScannerSummary(
    val totalMarketsScanned: Int,
    val activeAnalyses: Int,
    val callOpportunities: Int,
    val putOpportunities: Int,
    val waitMarkets: Int,
    val bestOpportunity: TradingSignal?,
    val rankedSignals: List<TradingSignal>,
    val lastScanAtMs: Long
)

data class EconomicEvent(
    val id: String,
    val timeUtc: String,
    val currency: String,
    val flag: String,
    val title: String,
    val impact: String,
    val note: String
)

data class MarketNewsItem(
    val id: String,
    val title: String,
    val source: String,
    val publishedAt: String,
    val category: String
)

data class SignalNotificationItem(
    val id: String,
    val marketName: String,
    val flags: String,
    val direction: SignalDirection,
    val confidence: Int,
    val duration: SignalDuration,
    val entryPrice: Double?,
    val timestampMs: Long,
    val message: String,
    val isRead: Boolean = false
)
