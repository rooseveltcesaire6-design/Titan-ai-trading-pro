package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.domain.catalog.MarketCatalog
import com.example.domain.model.AccountMode
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.LocalizedStrings
import com.example.ui.screens.AccountConnectionScreen
import com.example.ui.screens.AiScannerScreen
import com.example.ui.screens.AllMarketsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LiveAnalysisScreen
import com.example.ui.screens.NotificationsAndNewsScreen
import com.example.ui.screens.OtcMarketsScreen
import com.example.ui.screens.PerformanceScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SignalHistoryScreen
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SignalCallGreen
import com.example.ui.theme.SubtleBorderBlue
import com.example.ui.theme.TerminalSurface
import com.example.ui.theme.TerminalSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TitanViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class TitanRoute(val route: String, val icon: ImageVector) {
    DASHBOARD("dashboard", Icons.Default.Dashboard),
    ALL_MARKETS("all_markets", Icons.Default.CurrencyExchange),
    OTC_MARKETS("otc_markets", Icons.Default.CandlestickChart),
    AI_SCANNER("ai_scanner", Icons.Default.Radar),
    LIVE_ANALYSIS("live_analysis", Icons.Default.Analytics),
    SIGNAL_HISTORY("signal_history", Icons.Default.History),
    PERFORMANCE("performance", Icons.Default.Assessment),
    ACCOUNT("account", Icons.Default.AccountBalanceWallet),
    NOTIFICATIONS("notifications", Icons.Default.Notifications),
    SETTINGS("settings", Icons.Default.Settings);

    fun label(strings: LocalizedStrings): String = when (this) {
        DASHBOARD -> strings.navDashboard
        ALL_MARKETS -> strings.navAllMarkets
        OTC_MARKETS -> strings.navOtcMarkets
        AI_SCANNER -> strings.navAiScanner
        LIVE_ANALYSIS -> strings.navLiveAnalysis
        SIGNAL_HISTORY -> strings.navHistory
        PERFORMANCE -> strings.navPerformance
        ACCOUNT -> strings.navAccount
        NOTIFICATIONS -> strings.navNotifications
        SETTINGS -> strings.navSettings
    }
}

@Composable
fun TitanTerminalApp(
    viewModel: TitanViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val history by viewModel.signalHistory.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteMarketIds.collectAsStateWithLifecycle()

    val strings = AppStrings.forLanguage(settings.language)
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: TitanRoute.DASHBOARD.route

    fun navigateTo(route: TitanRoute) {
        navController.navigate(route.route) {
            popUpTo(TitanRoute.DASHBOARD.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val unreadCount = state.notifications.count { !it.isRead }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavyBg)
    ) {
        val isWide = maxWidth >= 880.dp

        Scaffold(
            containerColor = DeepNavyBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (!state.isFullscreenChart) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ObsidianNight)
                    ) {
                        InstitutionalTopBar(
                            nowMs = state.nowMs,
                            accountMode = settings.accountMode,
                            language = settings.language,
                            unreadAlerts = unreadCount,
                            strings = strings,
                            onLogoClick = { navigateTo(TitanRoute.DASHBOARD) },
                            onAccountClick = { navigateTo(TitanRoute.ACCOUNT) },
                            onCycleLanguage = {
                                val next = when (settings.language) {
                                    AppLanguage.EN -> AppLanguage.FR
                                    AppLanguage.FR -> AppLanguage.HT
                                    AppLanguage.HT -> AppLanguage.EN
                                }
                                viewModel.setLanguage(next)
                            },
                            onAlertsClick = { navigateTo(TitanRoute.NOTIFICATIONS) },
                            onSettingsClick = { navigateTo(TitanRoute.SETTINGS) }
                        )

                        // Quick 10-Page Institutional Navigation Strip
                        val stripRoutes = if (isWide) {
                            TitanRoute.entries
                        } else {
                            listOf(
                                TitanRoute.ALL_MARKETS,
                                TitanRoute.PERFORMANCE,
                                TitanRoute.ACCOUNT,
                                TitanRoute.NOTIFICATIONS,
                                TitanRoute.SETTINGS
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(TerminalSurface)
                                .border(0.5.dp, SubtleBorderBlue)
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            stripRoutes.forEach { dest ->
                                val selected = currentRoute == dest.route
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) NeonCyan.copy(alpha = 0.18f) else ObsidianNight)
                                        .border(
                                            1.dp,
                                            if (selected) NeonCyan else SubtleBorderBlue,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { navigateTo(dest) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("nav_chip_${dest.route}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        dest.icon,
                                        contentDescription = dest.label(strings),
                                        tint = if (selected) NeonCyan else TextSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = dest.label(strings),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) NeonCyan else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (!isWide && !state.isFullscreenChart) {
                    val primaryMobileTabs = listOf(
                        TitanRoute.DASHBOARD,
                        TitanRoute.OTC_MARKETS,
                        TitanRoute.AI_SCANNER,
                        TitanRoute.LIVE_ANALYSIS,
                        TitanRoute.SIGNAL_HISTORY
                    )
                    NavigationBar(
                        containerColor = ObsidianNight,
                        contentColor = NeonCyan,
                        modifier = Modifier
                            .border(0.5.dp, SubtleBorderBlue)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        primaryMobileTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(tab) },
                                icon = {
                                    Icon(tab.icon, contentDescription = tab.label(strings))
                                },
                                label = {
                                    Text(
                                        text = tab.label(strings),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonCyan,
                                    selectedTextColor = NeonCyan,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                    indicatorColor = NeonCyan.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier.testTag("bottom_nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = TitanRoute.DASHBOARD.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(TitanRoute.DASHBOARD.route) {
                    DashboardScreen(
                        state = state,
                        favoriteIds = favoriteIds,
                        recentHistory = history,
                        strings = strings,
                        onSelectMarket = { viewModel.selectMarket(it) },
                        onSelectDuration = { viewModel.selectDuration(it) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onSearchChange = { viewModel.updateSearchQuery(it) },
                        onSelectCategory = { viewModel.selectCategory(it) },
                        onToggleFavoritesFilter = { viewModel.toggleFavoritesFilter() },
                        onRefreshChart = { viewModel.refreshActiveMarket() },
                        onZoomIn = { viewModel.zoomInChart() },
                        onZoomOut = { viewModel.zoomOutChart() },
                        onToggleFullscreen = { viewModel.setFullscreenChart(!state.isFullscreenChart) },
                        onToggleChartConfig = { viewModel.toggleOverlay(it) },
                        onRecordSignal = { viewModel.recordCurrentSignal() },
                        onOpenScanner = { navigateTo(TitanRoute.AI_SCANNER) },
                        onOpenHistory = { navigateTo(TitanRoute.SIGNAL_HISTORY) }
                    )
                }

                composable(TitanRoute.ALL_MARKETS.route) {
                    AllMarketsScreen(
                        state = state,
                        favoriteIds = favoriteIds,
                        strings = strings,
                        onSearchChange = { viewModel.updateSearchQuery(it) },
                        onSelectCategory = { viewModel.selectCategory(it) },
                        onToggleFavoritesFilter = { viewModel.toggleFavoritesFilter() },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onSelectAndOpenDashboard = {
                            viewModel.selectMarket(it)
                            navigateTo(TitanRoute.DASHBOARD)
                        }
                    )
                }

                composable(TitanRoute.OTC_MARKETS.route) {
                    OtcMarketsScreen(
                        state = state,
                        favoriteIds = favoriteIds,
                        strings = strings,
                        onSearchChange = { viewModel.updateSearchQuery(it) },
                        onToggleFavoritesFilter = { viewModel.toggleFavoritesFilter() },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onSelectAndOpenDashboard = {
                            viewModel.selectMarket(it)
                            navigateTo(TitanRoute.DASHBOARD)
                        }
                    )
                }

                composable(TitanRoute.AI_SCANNER.route) {
                    AiScannerScreen(
                        state = state,
                        strings = strings,
                        onRunScan = { viewModel.runFullMarketScanner() },
                        onSelectDuration = {
                            viewModel.selectDuration(it)
                            viewModel.runFullMarketScanner()
                        },
                        onSelectSignalMarket = { sig ->
                            MarketCatalog.findById(sig.marketId)?.let { inst ->
                                viewModel.selectMarket(inst)
                                navigateTo(TitanRoute.DASHBOARD)
                            }
                        }
                    )
                }

                composable(TitanRoute.LIVE_ANALYSIS.route) {
                    LiveAnalysisScreen(
                        state = state,
                        strings = strings,
                        onSelectDuration = { viewModel.selectDuration(it) },
                        onRefresh = { viewModel.refreshActiveMarket() },
                        onZoomIn = { viewModel.zoomInChart() },
                        onZoomOut = { viewModel.zoomOutChart() },
                        onToggleFullscreen = { viewModel.setFullscreenChart(!state.isFullscreenChart) },
                        onToggleChartConfig = { viewModel.toggleOverlay(it) }
                    )
                }

                composable(TitanRoute.SIGNAL_HISTORY.route) {
                    SignalHistoryScreen(
                        history = history,
                        nowMs = state.nowMs,
                        strings = strings,
                        onVerifyOutcome = { viewModel.verifySignalOutcome(it) },
                        onSaveJournalNote = { id, note -> viewModel.saveJournalNote(id, note) },
                        onDelete = { viewModel.deleteHistoryItem(it) }
                    )
                }

                composable(TitanRoute.PERFORMANCE.route) {
                    val stats = viewModel.computePerformanceStats(history)
                    PerformanceScreen(stats = stats, strings = strings)
                }

                composable(TitanRoute.ACCOUNT.route) {
                    AccountConnectionScreen(
                        settings = settings,
                        state = state,
                        strings = strings,
                        onSelectAccountMode = { viewModel.setAccountMode(it) }
                    )
                }

                composable(TitanRoute.NOTIFICATIONS.route) {
                    NotificationsAndNewsScreen(
                        state = state,
                        strings = strings,
                        onMarkAllRead = { viewModel.markAllNotificationsRead() },
                        onRefreshNews = { viewModel.loadMarketNews() }
                    )
                }

                composable(TitanRoute.SETTINGS.route) {
                    SettingsScreen(
                        settings = settings,
                        strings = strings,
                        onSetLanguage = { viewModel.setLanguage(it) },
                        onSetSoundAlerts = { viewModel.setSoundAlerts(it) },
                        onSetVoiceAlerts = { viewModel.setVoiceAnnouncements(it) },
                        onSetVibrationAlerts = { viewModel.setVibrationAlerts(it) },
                        onSetAutoRefresh = { viewModel.setAutoRefresh(it) },
                        onSetConfidenceThreshold = { viewModel.setConfidenceThreshold(it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun InstitutionalTopBar(
    nowMs: Long,
    accountMode: AccountMode,
    language: AppLanguage,
    unreadAlerts: Int,
    strings: LocalizedStrings,
    onLogoClick: () -> Unit,
    onAccountClick: () -> Unit,
    onCycleLanguage: () -> Unit,
    onAlertsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val clockFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(60.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_terminal_hero_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().alpha(0.32f)
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onLogoClick).weight(1f)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_titan_launcher_fg),
                    contentDescription = strings.appTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, NeonCyan, RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = "${strings.appSubtitle} • ${clockFmt.format(Date(nowMs))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                        maxLines = 1
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Account Mode Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(TerminalSurfaceElevated)
                        .border(1.dp, if (accountMode == AccountMode.REAL) SignalCallGreen else NeonCyan, RoundedCornerShape(6.dp))
                        .clickable(onClick = onAccountClick)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("top_account_pill")
                ) {
                    Text(
                        text = accountMode.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (accountMode == AccountMode.REAL) SignalCallGreen else NeonCyan
                    )
                }

                // Language Toggle Pill (EN / FR / HT)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(TerminalSurfaceElevated)
                        .border(1.dp, SubtleBorderBlue, RoundedCornerShape(6.dp))
                        .clickable(onClick = onCycleLanguage)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("top_language_pill")
                ) {
                    Text(
                        text = "${language.nativeFlag} ${language.code.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }

                IconButton(onClick = onAlertsClick, modifier = Modifier.size(36.dp).testTag("top_alerts_btn")) {
                    BadgedBox(
                        badge = {
                            if (unreadAlerts > 0) {
                                Badge(containerColor = SignalCallGreen, contentColor = ObsidianNight) {
                                    Text("$unreadAlerts", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = strings.navNotifications, tint = NeonCyan, modifier = Modifier.size(20.dp))
                    }
                }

                IconButton(onClick = onSettingsClick, modifier = Modifier.size(36.dp).testTag("top_settings_btn")) {
                    Icon(Icons.Default.Settings, contentDescription = strings.navSettings, tint = TextSecondary, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
