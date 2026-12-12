package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SignalHistoryEntity
import com.example.domain.model.MarketCategory
import com.example.domain.model.MarketInstrument
import com.example.domain.model.SignalDirection
import com.example.domain.model.SignalDuration
import com.example.i18n.LocalizedStrings
import com.example.ui.components.AiSignalPanel
import com.example.ui.components.CandlestickChartPanel
import com.example.ui.components.DurationSelectorRow
import com.example.ui.components.MarketSidebarPanel
import com.example.ui.theme.DeepNavyBg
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: TerminalUiState,
    favoriteIds: List<String>,
    recentHistory: List<SignalHistoryEntity>,
    strings: LocalizedStrings,
    onSelectMarket: (MarketInstrument) -> Unit,
    onSelectDuration: (SignalDuration) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (MarketCategory) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onRefreshChart: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleChartConfig: ((ChartOverlayConfig) -> ChartOverlayConfig) -> Unit,
    onRecordSignal: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMarketSheet by remember { mutableStateOf(false) }

    if (state.isFullscreenChart) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(DeepNavyBg)
                .padding(12.dp)
        ) {
            CandlestickChartPanel(
                quote = state.activeQuote,
                indicators = state.activeSignal?.indicators,
                config = state.chartConfig,
                isLoading = state.isLoadingChart,
                isFullscreen = true,
                strings = strings,
                onZoomIn = onZoomIn,
                onZoomOut = onZoomOut,
                onToggleFullscreen = onToggleFullscreen,
                onRefresh = onRefreshChart,
                onToggleConfig = onToggleChartConfig,
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isDesktopOrTablet = maxWidth >= 880.dp

        if (isDesktopOrTablet) {
            // INSTITUTIONAL 3-COLUMN DESKTOP / TABLET LAYOUT + BOTTOM SCANNER STRIP
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left Sidebar: All Markets & Flags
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
                        onSelectMarket = onSelectMarket,
                        modifier = Modifier.width(280.dp).fillMaxHeight()
                    )

                    // Center: Live Candlestick Chart + 4 Duration Buttons
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DurationSelectorRow(
                            selectedDuration = state.selectedDuration,
                            multiTimeframeSignals = state.multiTimeframeSignals,
                            strings = strings,
                            onSelect = onSelectDuration
                        )
                        CandlestickChartPanel(
                            quote = state.activeQuote,
                            indicators = state.activeSignal?.indicators,
                            config = state.chartConfig,
                            isLoading = state.isLoadingChart,
                            isFullscreen = false,
                            strings = strings,
                            onZoomIn = onZoomIn,
                            onZoomOut = onZoomOut,
                            onToggleFullscreen = onToggleFullscreen,
                            onRefresh = onRefreshChart,
                            onToggleConfig = onToggleChartConfig,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Right: Glowing AI Signal Panel
                    Column(
                        modifier = Modifier
                            .width(320.dp)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        AiSignalPanel(
                            signal = state.activeSignal,
                            aiInsight = state.aiInsight,
                            nowMs = state.nowMs,
                            priceDecimals = state.selectedMarket.priceDecimals,
                            strings = strings,
                            onRecordSignal = onRecordSignal,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Bottom Institutional Strip: Top Signals, Market Scanner & History Summary
                BottomInstitutionalStrip(
                    state = state,
                    recentHistory = recentHistory,
                    strings = strings,
                    onSelectMarket = onSelectMarket,
                    onOpenScanner = onOpenScanner,
                    onOpenHistory = onOpenHistory
                )
            }
        } else {
            // ANDROID SMARTPHONE VERTICAL TERMINAL LAYOUT
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Dedicated Market Selector Trigger Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(TerminalSurfaceElevated)
                        .border(1.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .clickable { showMarketSheet = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("mobile_market_selector"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(state.selectedMarket.flags, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = state.selectedMarket.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = state.activeQuote?.dataSourceLabel ?: "Tap to switch market / OTC",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val price = state.activeQuote?.lastPrice?.let {
                            "%.${state.selectedMarket.priceDecimals}f".format(it)
                        } ?: "—"
                        Text(price, style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select market", tint = NeonCyan)
                    }
                }

                // Prominent AI Signal Card near the top on Mobile
                AiSignalPanel(
                    signal = state.activeSignal,
                    aiInsight = state.aiInsight,
                    nowMs = state.nowMs,
                    priceDecimals = state.selectedMarket.priceDecimals,
                    strings = strings,
                    onRecordSignal = onRecordSignal,
                    modifier = Modifier.fillMaxWidth()
                )

                // Four Large Duration Selection Buttons
                DurationSelectorRow(
                    selectedDuration = state.selectedDuration,
                    multiTimeframeSignals = state.multiTimeframeSignals,
                    strings = strings,
                    onSelect = onSelectDuration
                )

                // Central Live Candlestick Chart
                CandlestickChartPanel(
                    quote = state.activeQuote,
                    indicators = state.activeSignal?.indicators,
                    config = state.chartConfig,
                    isLoading = state.isLoadingChart,
                    isFullscreen = false,
                    strings = strings,
                    onZoomIn = onZoomIn,
                    onZoomOut = onZoomOut,
                    onToggleFullscreen = onToggleFullscreen,
                    onRefresh = onRefreshChart,
                    onToggleConfig = onToggleChartConfig,
                    modifier = Modifier.fillMaxWidth()
                )

                // Top Signals & Scanner Snapshot
                BottomInstitutionalStrip(
                    state = state,
                    recentHistory = recentHistory,
                    strings = strings,
                    onSelectMarket = onSelectMarket,
                    onOpenScanner = onOpenScanner,
                    onOpenHistory = onOpenHistory
                )
            }
        }
    }

    if (showMarketSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showMarketSheet = false },
            sheetState = sheetState,
            containerColor = TerminalSurface
        ) {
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
                onSelectMarket = {
                    onSelectMarket(it)
                    showMarketSheet = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(520.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun BottomInstitutionalStrip(
    state: TerminalUiState,
    recentHistory: List<SignalHistoryEntity>,
    strings: LocalizedStrings,
    onSelectMarket: (MarketInstrument) -> Unit,
    onOpenScanner: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val summary = state.scannerSummary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(TerminalSurface)
            .border(1.dp, SubtleBorderBlue, RoundedCornerShape(14.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onOpenScanner)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Radar, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.scannerTitle, style = MaterialTheme.typography.labelSmall, color = NeonCyan)
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Scanned: ${summary.totalMarketsScanned}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text("CALL: ${summary.callOpportunities}", style = MaterialTheme.typography.bodySmall, color = SignalCallGreen)
                Text("PUT: ${summary.putOpportunities}", style = MaterialTheme.typography.bodySmall, color = SignalPutRed)
                Text("WAIT: ${summary.waitMarkets}", style = MaterialTheme.typography.bodySmall, color = SignalWaitYellow)
            }
            summary.bestOpportunity?.let { best ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${strings.bestOpportunity}: ${best.flags} ${best.marketName} • ${best.direction.name} (${best.confidence}%)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    modifier = Modifier.clickable {
                        com.example.domain.catalog.MarketCatalog.findById(best.marketId)?.let(onSelectMarket)
                    }
                )
            }
        }

        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(ObsidianNight)
                .border(1.dp, SubtleBorderBlue, RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenHistory)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(strings.navHistory.uppercase(), style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text("${recentHistory.size} logged", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
        }
    }
}
