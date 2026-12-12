package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.Candle
import com.example.domain.model.IndicatorSnapshot
import com.example.domain.model.MarketAvailability
import com.example.domain.model.MarketQuoteState
import com.example.i18n.LocalizedStrings
import com.example.ui.theme.GridLineSubtle
import com.example.ui.theme.IndicatorBollinger
import com.example.ui.theme.IndicatorEma21
import com.example.ui.theme.IndicatorEma9
import com.example.ui.theme.IndicatorResistance
import com.example.ui.theme.IndicatorSupport
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SignalCallGreen
import com.example.ui.theme.SignalPutRed
import com.example.ui.theme.SignalWaitYellow
import com.example.ui.theme.SubtleBorderBlue
import com.example.ui.theme.TerminalSurface
import com.example.ui.theme.TerminalSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ChartOverlayConfig
import kotlin.math.abs
import kotlin.math.max

@Composable
fun CandlestickChartPanel(
    quote: MarketQuoteState?,
    indicators: IndicatorSnapshot?,
    config: ChartOverlayConfig,
    isLoading: Boolean,
    isFullscreen: Boolean,
    strings: LocalizedStrings,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onRefresh: () -> Unit,
    onToggleConfig: ((ChartOverlayConfig) -> ChartOverlayConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val candles = quote?.candles.orEmpty()
    val sliceCount = config.visibleCandlesCount.coerceAtMost(candles.size).coerceAtLeast(1)
    val visibleCandles = if (candles.isNotEmpty()) candles.takeLast(sliceCount) else emptyList()
    val startIdx = (candles.size - visibleCandles.size).coerceAtLeast(0)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(TerminalSurface)
            .border(1.dp, SubtleBorderBlue, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        // Header Bar: Instrument, Live Price, Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${quote?.instrument?.flags ?: ""} ${quote?.instrument?.displayName ?: "Select Market"}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    if (quote?.instrument?.isOtc == true) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(NeonCyan.copy(alpha = 0.14f))
                                .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("OTC", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val decimals = quote?.instrument?.priceDecimals ?: 5
                    val priceText = quote?.lastPrice?.let { "%.${decimals}f".format(it) } ?: "—"
                    Text(
                        text = priceText,
                        style = MaterialTheme.typography.titleLarge,
                        color = NeonCyan
                    )
                    Spacer(Modifier.width(8.dp))
                    val pct = quote?.changePercent24h
                    if (pct != null) {
                        val isUp = pct >= 0
                        Text(
                            text = "${if (isUp) "+" else ""}%.2f%%".format(pct),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isUp) SignalCallGreen else SignalPutRed
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = quote?.dataSourceLabel ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        maxLines = 1
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onZoomIn,
                    modifier = Modifier.size(40.dp).testTag("chart_zoom_in")
                ) {
                    Icon(Icons.Default.ZoomIn, contentDescription = "Zoom in", tint = TextSecondary)
                }
                IconButton(
                    onClick = onZoomOut,
                    modifier = Modifier.size(40.dp).testTag("chart_zoom_out")
                ) {
                    Icon(Icons.Default.ZoomOut, contentDescription = "Zoom out", tint = TextSecondary)
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.size(40.dp).testTag("chart_refresh")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = strings.refreshNow, tint = NeonCyan)
                }
                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier.size(40.dp).testTag("chart_fullscreen")
                ) {
                    Icon(
                        if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        contentDescription = if (isFullscreen) strings.exitFullscreen else strings.fullscreenChart,
                        tint = NeonCyan
                    )
                }
            }
        }

        // Indicator Toggle Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OverlayChip("EMA 9", config.showEma9, IndicatorEma9) {
                onToggleConfig { it.copy(showEma9 = !it.showEma9) }
            }
            OverlayChip("EMA 21", config.showEma21, IndicatorEma21) {
                onToggleConfig { it.copy(showEma21 = !it.showEma21) }
            }
            OverlayChip("BB(20)", config.showBollinger, IndicatorBollinger) {
                onToggleConfig { it.copy(showBollinger = !it.showBollinger) }
            }
            OverlayChip("S/R", config.showSupportResistance, IndicatorSupport) {
                onToggleConfig { it.copy(showSupportResistance = !it.showSupportResistance) }
            }
            OverlayChip("RSI 14", config.showRsi, NeonCyan) {
                onToggleConfig { it.copy(showRsi = !it.showRsi) }
            }
            OverlayChip("MACD", config.showMacd, SignalCallGreen) {
                onToggleConfig { it.copy(showMacd = !it.showMacd) }
            }
        }

        // Main Candlestick Canvas Area
        val mainChartHeight = if (isFullscreen) 320.dp else 210.dp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(mainChartHeight)
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianNight)
                .border(1.dp, GridLineSubtle, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading && visibleCandles.isEmpty() -> {
                    CircularProgressIndicator(color = NeonCyan, modifier = Modifier.size(32.dp))
                }
                visibleCandles.isEmpty() -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = strings.statusInsufficient,
                            style = MaterialTheme.typography.titleMedium,
                            color = SignalWaitYellow
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = quote?.errorMessage ?: strings.insufficientDataMsg,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                else -> {
                    CandlestickCanvas(
                        visibleCandles = visibleCandles,
                        startIndex = startIdx,
                        indicators = indicators,
                        config = config,
                        decimals = quote?.instrument?.priceDecimals ?: 5,
                        modifier = Modifier.fillMaxSize().padding(8.dp)
                    )
                }
            }
        }

        // RSI 14 Oscillator Sub-Pane
        if (config.showRsi && indicators != null && visibleCandles.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            RsiSubChart(
                rsiSeries = indicators.rsi14Series.drop(startIdx),
                latestRsi = indicators.latestRsi14,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianNight)
                    .border(1.dp, GridLineSubtle, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // MACD Histogram Sub-Pane
        if (config.showMacd && indicators != null && visibleCandles.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            MacdSubChart(
                macdLine = indicators.macdLineSeries.drop(startIdx),
                signalLine = indicators.macdSignalSeries.drop(startIdx),
                histogram = indicators.macdHistogramSeries.drop(startIdx),
                latestHist = indicators.latestMacdHist,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianNight)
                    .border(1.dp, GridLineSubtle, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun OverlayChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = accent.copy(alpha = 0.16f),
            selectedLabelColor = accent,
            containerColor = TerminalSurfaceElevated,
            labelColor = TextMuted
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = DividerOrSubtle(selected, accent),
            selectedBorderColor = accent.copy(alpha = 0.7f)
        ),
        modifier = Modifier.height(30.dp)
    )
}

private fun DividerOrSubtle(selected: Boolean, accent: Color): Color =
    if (selected) accent else SubtleBorderBlue

@Composable
private fun CandlestickCanvas(
    visibleCandles: List<Candle>,
    startIndex: Int,
    indicators: IndicatorSnapshot?,
    config: ChartOverlayConfig,
    decimals: Int,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (visibleCandles.isEmpty()) return@Canvas

            val highs = visibleCandles.map { it.high }.toMutableList()
            val lows = visibleCandles.map { it.low }.toMutableList()

            if (config.showBollinger && indicators != null) {
                indicators.bollingerUpper.drop(startIndex).filterNotNull().forEach { highs.add(it) }
                indicators.bollingerLower.drop(startIndex).filterNotNull().forEach { lows.add(it) }
            }
            if (config.showSupportResistance && indicators != null) {
                indicators.resistanceLevel?.let { highs.add(it) }
                indicators.supportLevel?.let { lows.add(it) }
            }

            val maxPrice = highs.maxOrNull() ?: 1.0
            val minPrice = lows.minOrNull() ?: 0.0
            val priceRange = (maxPrice - minPrice).coerceAtLeast(1e-8)

            fun yFor(price: Double): Float {
                val norm = ((price - minPrice) / priceRange).toFloat()
                return size.height - (norm * size.height * 0.90f) - (size.height * 0.05f)
            }

            // Horizontal Grid Lines
            for (g in 0..4) {
                val y = size.height * (g / 4f)
                drawLine(
                    color = GridLineSubtle,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
            }

            // Support & Resistance Dashed Lines
            if (config.showSupportResistance && indicators != null) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                indicators.supportLevel?.let { sup ->
                    val y = yFor(sup)
                    drawLine(
                        color = IndicatorSupport.copy(alpha = 0.65f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.6f,
                        pathEffect = dash
                    )
                }
                indicators.resistanceLevel?.let { res ->
                    val y = yFor(res)
                    drawLine(
                        color = IndicatorResistance.copy(alpha = 0.65f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.6f,
                        pathEffect = dash
                    )
                }
            }

            val count = visibleCandles.size
            val slotW = size.width / count.toFloat()
            val bodyW = (slotW * 0.62f).coerceIn(3f, 22f)

            // Candlesticks
            visibleCandles.forEachIndexed { i, candle ->
                val cx = i * slotW + slotW / 2f
                val isBull = candle.close >= candle.open
                val color = if (isBull) SignalCallGreen else SignalPutRed

                val highY = yFor(candle.high)
                val lowY = yFor(candle.low)
                val openY = yFor(candle.open)
                val closeY = yFor(candle.close)

                // Wick
                drawLine(
                    color = color,
                    start = Offset(cx, highY),
                    end = Offset(cx, lowY),
                    strokeWidth = max(1.5f, bodyW * 0.16f)
                )

                // Body
                val top = minOf(openY, closeY)
                val bottom = maxOf(openY, closeY)
                val bodyHeight = (bottom - top).coerceAtLeast(2f)
                drawRect(
                    color = color,
                    topLeft = Offset(cx - bodyW / 2f, top),
                    size = Size(bodyW, bodyHeight)
                )
            }

            // Line Overlays helper
            fun drawSeries(series: List<Double?>, color: Color, width: Float = 2.2f) {
                val path = Path()
                var started = false
                series.take(count).forEachIndexed { i, value ->
                    if (value != null) {
                        val x = i * slotW + slotW / 2f
                        val y = yFor(value)
                        if (!started) {
                            path.moveTo(x, y)
                            started = true
                        } else {
                            path.lineTo(x, y)
                        }
                    }
                }
                if (started) {
                    drawPath(path = path, color = color, style = Stroke(width = width))
                }
            }

            if (config.showBollinger && indicators != null) {
                drawSeries(indicators.bollingerUpper.drop(startIndex), IndicatorBollinger.copy(alpha = 0.7f), 1.6f)
                drawSeries(indicators.bollingerLower.drop(startIndex), IndicatorBollinger.copy(alpha = 0.7f), 1.6f)
            }
            if (config.showEma9 && indicators != null) {
                drawSeries(indicators.ema9.drop(startIndex), IndicatorEma9, 2.4f)
            }
            if (config.showEma21 && indicators != null) {
                drawSeries(indicators.ema21.drop(startIndex), IndicatorEma21, 2.4f)
            }

            // Latest price horizontal guide
            val lastCloseY = yFor(visibleCandles.last().close)
            drawLine(
                color = NeonCyan.copy(alpha = 0.5f),
                start = Offset(0f, lastCloseY),
                end = Offset(size.width, lastCloseY),
                strokeWidth = 1.2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            )
        }

        // Price Axis High/Low Badges
        val maxP = visibleCandles.maxOf { it.high }
        val minP = visibleCandles.minOf { it.low }
        Text(
            text = "%.${decimals}f".format(maxP),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier.align(Alignment.TopEnd).padding(2.dp)
        )
        Text(
            text = "%.${decimals}f".format(minP),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier.align(Alignment.BottomEnd).padding(2.dp)
        )
    }
}

@Composable
private fun RsiSubChart(
    rsiSeries: List<Double?>,
    latestRsi: Double?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val y70 = size.height * (1f - 0.70f)
            val y30 = size.height * (1f - 0.30f)
            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            drawLine(SignalPutRed.copy(alpha = 0.35f), Offset(0f, y70), Offset(size.width, y70), strokeWidth = 1f, pathEffect = dash)
            drawLine(SignalCallGreen.copy(alpha = 0.35f), Offset(0f, y30), Offset(size.width, y30), strokeWidth = 1f, pathEffect = dash)

            val slotW = size.width / rsiSeries.size.coerceAtLeast(1).toFloat()
            val path = Path()
            var started = false
            rsiSeries.forEachIndexed { i, v ->
                if (v != null) {
                    val x = i * slotW + slotW / 2f
                    val y = size.height * (1f - (v.toFloat() / 100f).coerceIn(0f, 1f))
                    if (!started) {
                        path.moveTo(x, y)
                        started = true
                    } else {
                        path.lineTo(x, y)
                    }
                }
            }
            if (started) drawPath(path, NeonCyan, style = Stroke(width = 2f))
        }
        Text(
            text = "RSI(14): ${latestRsi?.let { "%.1f".format(it) } ?: "—"}",
            style = MaterialTheme.typography.labelSmall,
            color = NeonCyan,
            modifier = Modifier.align(Alignment.TopStart)
        )
    }
}

@Composable
private fun MacdSubChart(
    macdLine: List<Double?>,
    signalLine: List<Double?>,
    histogram: List<Double?>,
    latestHist: Double?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val allVals = (macdLine + signalLine + histogram).filterNotNull()
            val maxAbs = (allVals.maxOfOrNull { abs(it) } ?: 1.0).coerceAtLeast(1e-7)
            val midY = size.height / 2f
            drawLine(GridLineSubtle, Offset(0f, midY), Offset(size.width, midY), 1f)

            val count = histogram.size.coerceAtLeast(1)
            val slotW = size.width / count.toFloat()
            val barW = (slotW * 0.55f).coerceAtLeast(2f)

            histogram.forEachIndexed { i, h ->
                if (h != null) {
                    val cx = i * slotW + slotW / 2f
                    val barH = ((abs(h) / maxAbs).toFloat() * (size.height * 0.45f)).coerceAtLeast(1f)
                    val top = if (h >= 0) midY - barH else midY
                    drawRect(
                        color = if (h >= 0) SignalCallGreen.copy(alpha = 0.7f) else SignalPutRed.copy(alpha = 0.7f),
                        topLeft = Offset(cx - barW / 2f, top),
                        size = Size(barW, barH)
                    )
                }
            }
        }
        val histText = latestHist?.let { "%.5f".format(it) } ?: "—"
        Text(
            text = "MACD Hist: $histText",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            modifier = Modifier.align(Alignment.TopStart)
        )
    }
}
