package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.catalog.MarketCatalog
import com.example.domain.model.MarketCategory
import com.example.domain.model.MarketInstrument
import com.example.domain.model.SignalDirection
import com.example.domain.model.SignalDuration
import com.example.domain.model.TradingSignal
import com.example.domain.model.VolatilityLevel
import com.example.i18n.LocalizedStrings
import com.example.ui.components.CandlestickChartPanel
import com.example.ui.components.DurationSelectorRow
import com.example.ui.components.MarketSidebarPanel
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
import com.example.ui.viewmodel.TerminalUiState

// Page 2: All Markets
@Composable
fun AllMarketsScreen(
    state: TerminalUiState,
    favoriteIds: List<String>,
    strings: LocalizedStrings,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (MarketCategory) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectAndOpenDashboard: (MarketInstrument) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(strings.navAllMarkets.uppercase(), style = MaterialTheme.typography.titleLarge, color = NeonCyan)
        MarketSidebarPanel(
            selectedMarketId = state.selectedMarket.id,
            quotesMap = state.marketQuotesMap,
            favoriteIds = favoriteIds,
            searchQuery = state.searchQuery,
            selectedCategory = state.selectedCategory,
            favoritesOnly = state.favoritesOnlyFilter,
            strings = strings,
            onSearchChange = onSearchChange,
            onSelectCategory = onSelectCategory,
            onToggleFavoritesFilter = onToggleFavoritesFilter,
            onToggleFavoriteMarket = onToggleFavorite,
            onSelectMarket = onSelectAndOpenDashboard,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// Page 3: OTC Markets (10 Required Pocket Option OTC Pairs)
@Composable
fun OtcMarketsScreen(
    state: TerminalUiState,
    favoriteIds: List<String>,
    strings: LocalizedStrings,
    onSearchChange: (String) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectAndOpenDashboard: (MarketInstrument) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("POCKET OPTION OTC MARKETS (10)", style = MaterialTheme.typography.titleLarge, color = NeonCyan)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(SignalWaitYellow.copy(alpha = 0.12f))
                .border(1.dp, SignalWaitYellow.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = SignalWaitYellow, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(strings.otcSpotNotice, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
        }

        MarketSidebarPanel(
            selectedMarketId = state.selectedMarket.id,
            quotesMap = state.marketQuotesMap,
            favoriteIds = favoriteIds,
            searchQuery = state.searchQuery,
            selectedCategory = MarketCategory.OTC,
            favoritesOnly = state.favoritesOnlyFilter,
            strings = strings,
            onSearchChange = onSearchChange,
            onSelectCategory = {},
            onToggleFavoritesFilter = onToggleFavoritesFilter,
            onToggleFavoriteMarket = onToggleFavorite,
            onSelectMarket = onSelectAndOpenDashboard,
            instrumentsOverride = MarketCatalog.requiredOtcMarkets,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// Page 4: AI Scanner
@Composable
fun AiScannerScreen(
    state: TerminalUiState,
    strings: LocalizedStrings,
    onRunScan: () -> Unit,
    onSelectDuration: (SignalDuration) -> Unit,
    onSelectSignalMarket: (TradingSignal) -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = state.scannerSummary
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Radar, contentDescription = null, tint = NeonCyan)
                Spacer(Modifier.width(8.dp))
                Text(strings.scannerTitle, style = MaterialTheme.typography.titleMedium, color = NeonCyan)
            }
            Button(
                onClick = onRunScan,
                enabled = !state.isScanning,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan.copy(alpha = 0.18f), contentColor = NeonCyan),
                modifier = Modifier.height(40.dp).testTag("scan_markets_button")
            ) {
                if (state.isScanning) {
                    CircularProgressIndicator(color = NeonCyan, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(6.dp))
                Text("Scan", style = MaterialTheme.typography.labelMedium)
            }
        }

        DurationSelectorRow(
            selectedDuration = state.selectedDuration,
            multiTimeframeSignals = state.multiTimeframeSignals,
            strings = strings,
            onSelect = onSelectDuration
        )

        // Scanner Summary KPIs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScannerStatBox(strings.marketsScanned, "${summary.totalMarketsScanned}", NeonCyan, Modifier.weight(1f))
            ScannerStatBox(strings.activeAnalyses, "${summary.activeAnalyses}", TextPrimary, Modifier.weight(1f))
            ScannerStatBox(strings.callOpportunities, "${summary.callOpportunities}", SignalCallGreen, Modifier.weight(1f))
            ScannerStatBox(strings.putOpportunities, "${summary.putOpportunities}", SignalPutRed, Modifier.weight(1f))
            ScannerStatBox(strings.waitMarkets, "${summary.waitMarkets}", SignalWaitYellow, Modifier.weight(1f))
        }

        // Best Market Opportunity Card
        summary.bestOpportunity?.let { best ->
            val accent = if (best.direction == SignalDirection.CALL) SignalCallGreen else SignalPutRed
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.12f))
                    .border(1.5.dp, accent, RoundedCornerShape(14.dp))
                    .clickable { onSelectSignalMarket(best) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.bestOpportunity.uppercase(), style = MaterialTheme.typography.labelSmall, color = accent)
                    Text("${best.flags} ${best.marketName}", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text(best.rationaleBullets.firstOrNull() ?: "", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${best.direction.name} ${best.confidence}%", style = MaterialTheme.typography.titleLarge, color = accent)
                    Text("${best.duration.minutes}m", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(summary.rankedSignals, key = { "${it.marketId}_${it.duration.name}" }) { sig ->
                ScannerSignalRow(sig = sig, onClick = { onSelectSignalMarket(sig) })
            }
        }
    }
}

@Composable
private fun ScannerStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(TerminalSurface)
            .border(1.dp, SubtleBorderBlue, RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1)
    }
}

@Composable
private fun ScannerSignalRow(sig: TradingSignal, onClick: () -> Unit) {
    val color = when (sig.direction) {
        SignalDirection.CALL -> SignalCallGreen
        SignalDirection.PUT -> SignalPutRed
        SignalDirection.WAIT -> SignalWaitYellow
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TerminalSurface)
            .border(1.dp, SubtleBorderBlue, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${sig.flags} ${sig.marketName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                if (sig.isOtc) {
                    Spacer(Modifier.width(6.dp))
                    Text("OTC", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                }
            }
            Text(
                text = sig.rationaleBullets.firstOrNull() ?: sig.dataSource,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1
            )
            sig.indicators?.let { ind ->
                val volColor = when (ind.volatilityLevel) {
                    VolatilityLevel.EXTREME -> SignalPutRed
                    VolatilityLevel.HIGH -> SignalWaitYellow
                    else -> TextMuted
                }
                Text(
                    text = "Trend: ${ind.trendDirection} • RSI: ${ind.latestRsi14?.let { "%.1f".format(it) } ?: "—"} • Vol: ${ind.volatilityLevel.name}",
                    style = MaterialTheme.typography.labelSmall,
                    color = volColor
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(color.copy(alpha = 0.18f))
                    .border(1.dp, color, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("${sig.direction.name} ${sig.confidence}%", style = MaterialTheme.typography.labelMedium, color = color)
            }
        }
    }
}

// Page 5: Live Analysis
@Composable
fun LiveAnalysisScreen(
    state: TerminalUiState,
    strings: LocalizedStrings,
    onSelectDuration: (SignalDuration) -> Unit,
    onRefresh: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleChartConfig: ((ChartOverlayConfig) -> ChartOverlayConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val sig = state.activeSignal
    val ind = sig?.indicators
    val dec = state.selectedMarket.priceDecimals

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("${strings.navLiveAnalysis.uppercase()} — ${state.selectedMarket.displayName}", style = MaterialTheme.typography.titleLarge, color = NeonCyan)

        DurationSelectorRow(
            selectedDuration = state.selectedDuration,
            multiTimeframeSignals = state.multiTimeframeSignals,
            strings = strings,
            onSelect = onSelectDuration
        )

        CandlestickChartPanel(
            quote = state.activeQuote,
            indicators = ind,
            config = state.chartConfig,
            isLoading = state.isLoadingChart,
            isFullscreen = state.isFullscreenChart,
            strings = strings,
            onZoomIn = onZoomIn,
            onZoomOut = onZoomOut,
            onToggleFullscreen = onToggleFullscreen,
            onRefresh = onRefresh,
            onToggleConfig = onToggleChartConfig,
            modifier = Modifier.fillMaxWidth()
        )

        // Technical Indicator Telemetry Matrix
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(TerminalSurface)
                .border(1.dp, SubtleBorderBlue, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Speed, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("INSTITUTIONAL INDICATOR MATRIX", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
            }

            IndicatorRow("EMA 9", ind?.latestEma9?.let { "%.${dec}f".format(it) } ?: "—")
            IndicatorRow("EMA 21", ind?.latestEma21?.let { "%.${dec}f".format(it) } ?: "—")
            IndicatorRow("SMA 20", ind?.latestSma20?.let { "%.${dec}f".format(it) } ?: "—")
            IndicatorRow("RSI (14)", ind?.latestRsi14?.let { "%.2f".format(it) } ?: "—")
            IndicatorRow("MACD / Signal", if (ind?.latestMacd != null && ind.latestMacdSignal != null) "%.5f / %.5f".format(ind.latestMacd, ind.latestMacdSignal) else "—")
            IndicatorRow("Bollinger Upper / Lower", if (ind?.latestBbUpper != null && ind.latestBbLower != null) "%.${dec}f / %.${dec}f".format(ind.latestBbUpper, ind.latestBbLower) else "—")
            IndicatorRow("Support / Resistance", if (ind?.supportLevel != null && ind.resistanceLevel != null) "%.${dec}f / %.${dec}f".format(ind.supportLevel, ind.resistanceLevel) else "—")
            IndicatorRow("Candlestick Pattern", ind?.detectedPattern ?: "—")
            IndicatorRow("Trend Direction", ind?.trendDirection ?: "—")
            IndicatorRow(
                strings.volatilityDetector,
                ind?.let { "${it.volatilityLevel.name} (ATR %.3f%%)".format(it.volatilityRatioPercent) } ?: "—"
            )
        }
    }
}

@Composable
private fun IndicatorRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(ObsidianNight)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
    }
}
