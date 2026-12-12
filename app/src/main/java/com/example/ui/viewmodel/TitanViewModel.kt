package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiInsightResponse
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.LocalHistoryRepository
import com.example.data.local.SettingsRepository
import com.example.data.local.SignalHistoryEntity
import com.example.data.local.TerminalSettings
import com.example.data.local.TitanDatabase
import com.example.data.remote.MarketDataRepository
import com.example.domain.catalog.MarketCatalog
import com.example.domain.engine.TechnicalIndicatorEngine
import com.example.domain.model.AccountConnectionStatus
import com.example.domain.model.AccountMode
import com.example.domain.model.EconomicEvent
import com.example.domain.model.MarketCategory
import com.example.domain.model.MarketInstrument
import com.example.domain.model.MarketNewsItem
import com.example.domain.model.MarketQuoteState
import com.example.domain.model.ScannerSummary
import com.example.domain.model.SignalDirection
import com.example.domain.model.SignalDuration
import com.example.domain.model.SignalNotificationItem
import com.example.domain.model.SignalOutcome
import com.example.domain.model.TradingSignal
import com.example.i18n.AppLanguage
import com.example.platform.AlertFeedbackManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChartOverlayConfig(
    val showEma9: Boolean = true,
    val showEma21: Boolean = true,
    val showBollinger: Boolean = true,
    val showSupportResistance: Boolean = true,
    val showRsi: Boolean = true,
    val showMacd: Boolean = true,
    val visibleCandlesCount: Int = 45
)

data class PerformanceStats(
    val totalLogged: Int = 0,
    val verifiedWins: Int = 0,
    val verifiedLosses: Int = 0,
    val pendingCount: Int = 0,
    val accuracyPercent: Double? = null,
    val dailyAccuracy: Double? = null,
    val weeklyAccuracy: Double? = null,
    val monthlyAccuracy: Double? = null,
    val bestSignalOfDay: SignalHistoryEntity? = null
)

data class TerminalUiState(
    val selectedMarket: MarketInstrument = MarketCatalog.requiredOtcMarkets.first { it.id == "otc_eur_usd" },
    val selectedDuration: SignalDuration = SignalDuration.M1,
    val activeQuote: MarketQuoteState? = null,
    val activeSignal: TradingSignal? = null,
    val multiTimeframeSignals: Map<SignalDuration, TradingSignal> = emptyMap(),
    val aiInsight: AiInsightResponse? = null,
    val isLoadingChart: Boolean = true,
    val isScanning: Boolean = false,
    val marketQuotesMap: Map<String, MarketQuoteState> = emptyMap(),
    val scannerSummary: ScannerSummary = ScannerSummary(0, 0, 0, 0, 0, null, emptyList(), 0L),
    val searchQuery: String = "",
    val selectedCategory: MarketCategory = MarketCategory.ALL,
    val favoritesOnlyFilter: Boolean = false,
    val chartConfig: ChartOverlayConfig = ChartOverlayConfig(),
    val isFullscreenChart: Boolean = false,
    val nowMs: Long = System.currentTimeMillis(),
    val accountStatus: AccountConnectionStatus = AccountConnectionStatus.AUTHORIZATION_REQUIRED,
    val notifications: List<SignalNotificationItem> = emptyList(),
    val economicEvents: List<EconomicEvent> = emptyList(),
    val marketNews: List<MarketNewsItem> = emptyList(),
    val newsError: String? = null,
    val statusBanner: String? = null
)

class TitanViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val marketRepo = MarketDataRepository()
    private val aiRepo: AiRepository = PlaceholderAiRepository()
    private val db = TitanDatabase.getInstance(application)
    private val historyRepo = LocalHistoryRepository(db.titanDao())
    private val settingsRepo = SettingsRepository(application)
    private val alertManager = AlertFeedbackManager(application)

    val settings: StateFlow<TerminalSettings> = settingsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TerminalSettings()
    )

    val signalHistory: StateFlow<List<SignalHistoryEntity>> = historyRepo.signalHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoriteMarketIds: StateFlow<List<String>> = historyRepo.favoriteIds.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _uiState = MutableStateFlow(
        TerminalUiState(
            economicEvents = marketRepo.getMarketSessionsCalendar()
        )
    )
    val uiState: StateFlow<TerminalUiState> = _uiState.asStateFlow()

    private var lastAlertSignature: String? = null

    init {
        viewModelScope.launch {
            val initialSettings = settingsRepo.settingsFlow.first()
            _uiState.update { it.copy(selectedDuration = initialSettings.defaultDuration) }
            refreshActiveMarket()
            runFullMarketScanner()
            loadMarketNews()
        }
        startClockAndAutoRefresh()
    }

    private fun startClockAndAutoRefresh() {
        viewModelScope.launch {
            var tickCounter = 0
            while (true) {
                delay(1000L)
                tickCounter++
                val now = System.currentTimeMillis()
                _uiState.update { it.copy(nowMs = now) }

                val currentSettings = settings.value
                if (currentSettings.autoRefreshEnabled && tickCounter >= currentSettings.autoRefreshIntervalSec) {
                    tickCounter = 0
                    refreshActiveMarket(silent = true)
                    runFullMarketScanner()
                }
            }
        }
    }

    fun selectMarket(instrument: MarketInstrument) {
        _uiState.update { it.copy(selectedMarket = instrument, isLoadingChart = true) }
        refreshActiveMarket()
    }

    fun selectDuration(duration: SignalDuration) {
        _uiState.update { it.copy(selectedDuration = duration, isLoadingChart = true) }
        refreshActiveMarket()
    }

    fun refreshActiveMarket(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) {
                _uiState.update { it.copy(isLoadingChart = true) }
            }
            val market = _uiState.value.selectedMarket
            val duration = _uiState.value.selectedDuration
            try {
                val quote = marketRepo.fetchMarketQuote(market, duration)
                val signal = TechnicalIndicatorEngine.analyzeMarket(quote, duration)
                val insight = aiRepo.generateMarketCommentary(signal, settings.value.language)

                // Analyze all 4 timeframes independently for the selected market
                val mtfSignals = coroutineScope {
                    SignalDuration.entries.map { dur ->
                        async {
                            if (dur == duration) {
                                dur to signal
                            } else {
                                val q = marketRepo.fetchMarketQuote(market, dur)
                                dur to TechnicalIndicatorEngine.analyzeMarket(q, dur)
                            }
                        }
                    }.awaitAll().toMap()
                }

                _uiState.update { state ->
                    state.copy(
                        activeQuote = quote,
                        activeSignal = signal,
                        multiTimeframeSignals = mtfSignals,
                        aiInsight = insight,
                        isLoadingChart = false,
                        marketQuotesMap = state.marketQuotesMap + (market.id to quote)
                    )
                }
                maybeTriggerSignalAlerts(signal)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingChart = false,
                        statusBanner = e.localizedMessage ?: "Market feed refresh error"
                    )
                }
            }
        }
    }

    fun runFullMarketScanner() {
        viewModelScope.launch {
            if (_uiState.value.isScanning) return@launch
            _uiState.update { it.copy(isScanning = true) }
            try {
                val duration = _uiState.value.selectedDuration
                val allMarkets = MarketCatalog.allMarkets
                val quotesAndSignals = mutableListOf<Pair<MarketQuoteState, TradingSignal>>()

                // Bounded concurrency batches of 6 markets to remain fast & network-respectful
                for (batch in allMarkets.chunked(6)) {
                    val batchResults = coroutineScope {
                        batch.map { instrument ->
                            async {
                                val q = marketRepo.fetchMarketQuote(instrument, duration)
                                val s = TechnicalIndicatorEngine.analyzeMarket(q, duration)
                                q to s
                            }
                        }.awaitAll()
                    }
                    quotesAndSignals.addAll(batchResults)
                }

                val updatedMap = quotesAndSignals.associate { it.first.instrument.id to it.first }
                val signals = quotesAndSignals.map { it.second }
                val callCount = signals.count { it.direction == SignalDirection.CALL }
                val putCount = signals.count { it.direction == SignalDirection.PUT }
                val waitCount = signals.count { it.direction == SignalDirection.WAIT }
                val activeCount = signals.count { it.isActive }
                val ranked = signals.sortedWith(
                    compareByDescending<TradingSignal> { it.direction != SignalDirection.WAIT }
                        .thenByDescending { it.confidence }
                )
                val best = ranked.firstOrNull { it.direction != SignalDirection.WAIT }

                val summary = ScannerSummary(
                    totalMarketsScanned = signals.size,
                    activeAnalyses = activeCount,
                    callOpportunities = callCount,
                    putOpportunities = putCount,
                    waitMarkets = waitCount,
                    bestOpportunity = best,
                    rankedSignals = ranked,
                    lastScanAtMs = System.currentTimeMillis()
                )

                _uiState.update {
                    it.copy(
                        isScanning = false,
                        marketQuotesMap = it.marketQuotesMap + updatedMap,
                        scannerSummary = summary
                    )
                }

                if (best != null) {
                    maybeTriggerSignalAlerts(best)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isScanning = false) }
            }
        }
    }

    private fun maybeTriggerSignalAlerts(signal: TradingSignal) {
        val cfg = settings.value
        if (signal.direction == SignalDirection.WAIT || signal.confidence < cfg.confidenceThreshold) return
        val signature = "${signal.marketId}_${signal.duration.name}_${signal.direction.name}_${signal.confidence}"
        if (signature == lastAlertSignature) return
        lastAlertSignature = signature

        val notif = SignalNotificationItem(
            id = "${signal.generatedAtMs}_${signal.marketId}",
            marketName = signal.marketName,
            flags = signal.flags,
            direction = signal.direction,
            confidence = signal.confidence,
            duration = signal.duration,
            entryPrice = signal.entryPrice,
            timestampMs = signal.generatedAtMs,
            message = signal.rationaleBullets.firstOrNull() ?: "${signal.direction.name} setup detected"
        )
        _uiState.update {
            it.copy(notifications = (listOf(notif) + it.notifications).take(40))
        }
        if (cfg.soundAlertsEnabled) alertManager.playAlertTone()
        if (cfg.vibrationAlertsEnabled) alertManager.vibratePulse()
        if (cfg.voiceAnnouncementsEnabled) alertManager.announceSignal(signal, cfg.language)
    }

    fun loadMarketNews() {
        viewModelScope.launch {
            marketRepo.fetchMarketNews()
                .onSuccess { items ->
                    _uiState.update { it.copy(marketNews = items, newsError = null) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(newsError = err.localizedMessage ?: "Unable to fetch news feed") }
                }
        }
    }

    fun recordCurrentSignal() {
        val sig = _uiState.value.activeSignal ?: return
        val price = sig.entryPrice ?: return
        viewModelScope.launch {
            historyRepo.recordSignal(
                SignalHistoryEntity(
                    marketId = sig.marketId,
                    marketName = sig.marketName,
                    flags = sig.flags,
                    isOtc = sig.isOtc,
                    direction = sig.direction.name,
                    durationMinutes = sig.duration.minutes,
                    confidence = sig.confidence,
                    entryPrice = price,
                    generatedAtMs = sig.generatedAtMs,
                    expiresAtMs = sig.expiresAtMs,
                    outcome = SignalOutcome.PENDING.name,
                    dataSource = sig.dataSource
                )
            )
        }
    }

    fun verifySignalOutcome(item: SignalHistoryEntity) {
        viewModelScope.launch {
            val instrument = MarketCatalog.findById(item.marketId)
            if (instrument == null) {
                historyRepo.verifyOutcome(item.id, SignalOutcome.UNVERIFIED, null)
                return@launch
            }
            val duration = SignalDuration.entries.firstOrNull { it.minutes == item.durationMinutes } ?: SignalDuration.M1
            val latest = marketRepo.fetchMarketQuote(instrument, duration)
            val exitPrice = latest.lastPrice
            if (exitPrice == null) {
                historyRepo.verifyOutcome(item.id, SignalOutcome.UNVERIFIED, null)
                return@launch
            }
            val dir = item.directionEnum()
            val outcome = when (dir) {
                SignalDirection.CALL -> if (exitPrice > item.entryPrice) SignalOutcome.WIN else SignalOutcome.LOSS
                SignalDirection.PUT -> if (exitPrice < item.entryPrice) SignalOutcome.WIN else SignalOutcome.LOSS
                SignalDirection.WAIT -> SignalOutcome.UNVERIFIED
            }
            historyRepo.verifyOutcome(item.id, outcome, exitPrice)
        }
    }

    fun saveJournalNote(id: Long, note: String) {
        viewModelScope.launch { historyRepo.saveJournalNote(id, note) }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { historyRepo.deleteSignal(id) }
    }

    fun toggleFavorite(marketId: String) {
        val currentlyFav = favoriteMarketIds.value.contains(marketId)
        viewModelScope.launch { historyRepo.toggleFavorite(marketId, currentlyFav) }
    }

    fun updateSearchQuery(q: String) {
        _uiState.update { it.copy(searchQuery = q) }
    }

    fun selectCategory(category: MarketCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleFavoritesFilter() {
        _uiState.update { it.copy(favoritesOnlyFilter = !it.favoritesOnlyFilter) }
    }

    fun toggleOverlay(update: (ChartOverlayConfig) -> ChartOverlayConfig) {
        _uiState.update { it.copy(chartConfig = update(it.chartConfig)) }
    }

    fun zoomInChart() {
        _uiState.update {
            val next = (it.chartConfig.visibleCandlesCount - 10).coerceAtLeast(18)
            it.copy(chartConfig = it.chartConfig.copy(visibleCandlesCount = next))
        }
    }

    fun zoomOutChart() {
        _uiState.update {
            val next = (it.chartConfig.visibleCandlesCount + 10).coerceAtMost(80)
            it.copy(chartConfig = it.chartConfig.copy(visibleCandlesCount = next))
        }
    }

    fun setFullscreenChart(fullscreen: Boolean) {
        _uiState.update { it.copy(isFullscreenChart = fullscreen) }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            settingsRepo.setLanguage(lang)
            val sig = _uiState.value.activeSignal
            if (sig != null) {
                val insight = aiRepo.generateMarketCommentary(sig, lang)
                _uiState.update { it.copy(aiInsight = insight) }
            }
        }
    }

    fun setAccountMode(mode: AccountMode) {
        viewModelScope.launch { settingsRepo.setAccountMode(mode) }
    }

    fun setSoundAlerts(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setSoundAlerts(enabled) }
    }

    fun setVoiceAnnouncements(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setVoiceAnnouncements(enabled) }
    }

    fun setVibrationAlerts(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setVibrationAlerts(enabled) }
    }

    fun setAutoRefresh(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setAutoRefresh(enabled) }
    }

    fun setRefreshInterval(sec: Int) {
        viewModelScope.launch { settingsRepo.setRefreshInterval(sec) }
    }

    fun setConfidenceThreshold(threshold: Int) {
        viewModelScope.launch { settingsRepo.setConfidenceThreshold(threshold) }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isRead = true) })
        }
    }

    fun computePerformanceStats(history: List<SignalHistoryEntity>): PerformanceStats {
        val now = System.currentTimeMillis()
        val dayAgo = now - 86_400_000L
        val weekAgo = now - 7L * 86_400_000L
        val monthAgo = now - 30L * 86_400_000L

        val wins = history.count { it.outcomeEnum() == SignalOutcome.WIN }
        val losses = history.count { it.outcomeEnum() == SignalOutcome.LOSS }
        val pending = history.count { it.outcomeEnum() == SignalOutcome.PENDING }
        val verifiedTotal = wins + losses

        fun windowAccuracy(sinceMs: Long): Double? {
            val subset = history.filter { it.generatedAtMs >= sinceMs }
            val w = subset.count { it.outcomeEnum() == SignalOutcome.WIN }
            val l = subset.count { it.outcomeEnum() == SignalOutcome.LOSS }
            return if (w + l > 0) (w.toDouble() / (w + l)) * 100.0 else null
        }

        val bestToday = history
            .filter { it.generatedAtMs >= dayAgo }
            .maxByOrNull { it.confidence }

        return PerformanceStats(
            totalLogged = history.size,
            verifiedWins = wins,
            verifiedLosses = losses,
            pendingCount = pending,
            accuracyPercent = if (verifiedTotal > 0) (wins.toDouble() / verifiedTotal) * 100.0 else null,
            dailyAccuracy = windowAccuracy(dayAgo),
            weeklyAccuracy = windowAccuracy(weekAgo),
            monthlyAccuracy = windowAccuracy(monthAgo),
            bestSignalOfDay = bestToday
        )
    }

    override fun onCleared() {
        super.onCleared()
        alertManager.release()
    }
}
