package com.example.data.ai

import com.example.domain.model.SignalDirection
import com.example.domain.model.TradingSignal
import com.example.i18n.AppLanguage

data class AiInsightResponse(
    val isPlaceholder: Boolean,
    val summary: String,
    val riskNote: String
)

interface AiRepository {
    suspend fun generateMarketCommentary(
        signal: TradingSignal,
        language: AppLanguage
    ): AiInsightResponse
}

/**
 * Placeholder implementation used because Firebase AI Logic setup was declined.
 * Never calls Gemini REST directly or embeds API keys.
 */
class PlaceholderAiRepository : AiRepository {
    override suspend fun generateMarketCommentary(
        signal: TradingSignal,
        language: AppLanguage
    ): AiInsightResponse {
        val snap = signal.indicators
        val rsiText = snap?.latestRsi14?.let { "%.1f".format(it) } ?: "N/A"
        val trend = snap?.trendDirection ?: "UNAVAILABLE"
        val pattern = snap?.detectedPattern ?: "N/A"

        return when (language) {
            AppLanguage.EN -> AiInsightResponse(
                isPlaceholder = true,
                summary = when (signal.direction) {
                    SignalDirection.CALL -> "[Sample AI Insight] ${signal.marketName} shows bullish alignment (${signal.confidence}% calibrated score) with $trend structure, RSI(14) at $rsiText, and $pattern price action over ${signal.duration.minutes}m."
                    SignalDirection.PUT -> "[Sample AI Insight] ${signal.marketName} reflects bearish pressure (${signal.confidence}% calibrated score) with $trend structure, RSI(14) at $rsiText, and $pattern reaction over ${signal.duration.minutes}m."
                    SignalDirection.WAIT -> "[Sample AI Insight] ${signal.marketName} currently lacks multi-indicator confluence or verified intraday bars. Standing aside until conviction clears 60%."
                },
                riskNote = "Connect Firebase AI Logic to unlock live Gemini reasoning. Technical indicators above remain 100% live and quantitative."
            )
            AppLanguage.FR -> AiInsightResponse(
                isPlaceholder = true,
                summary = when (signal.direction) {
                    SignalDirection.CALL -> "[Aperçu IA Exemple] ${signal.marketName} présente un alignement haussier (${signal.confidence}%), tendance $trend, RSI(14) à $rsiText et figure $pattern sur ${signal.duration.minutes}m."
                    SignalDirection.PUT -> "[Aperçu IA Exemple] ${signal.marketName} montre une pression baissière (${signal.confidence}%), tendance $trend, RSI(14) à $rsiText et figure $pattern sur ${signal.duration.minutes}m."
                    SignalDirection.WAIT -> "[Aperçu IA Exemple] ${signal.marketName} manque de confluence ou de données intrajournalières vérifiées. Position d'attente recommandée."
                },
                riskNote = "Activez Firebase AI Logic pour l'analyse Gemini en direct. Les indicateurs techniques ci-dessus restent réels."
            )
            AppLanguage.HT -> AiInsightResponse(
                isPlaceholder = true,
                summary = when (signal.direction) {
                    SignalDirection.CALL -> "[Egzanp Analiz IA] ${signal.marketName} montre yon aliyman ki ap monte (${signal.confidence}%), tandans $trend, RSI(14) nan $rsiText ak modèl $pattern pou ${signal.duration.minutes}m."
                    SignalDirection.PUT -> "[Egzanp Analiz IA] ${signal.marketName} montre yon presyon ki ap desann (${signal.confidence}%), tandans $trend, RSI(14) nan $rsiText ak modèl $pattern pou ${signal.duration.minutes}m."
                    SignalDirection.WAIT -> "[Egzanp Analiz IA] ${signal.marketName} pa gen ase konfiyans oswa done verifye pou kounye a. Rete an atant."
                },
                riskNote = "Konekte Firebase AI Logic pou debloke Gemini an dirèk. Endikatè teknik yo rete 100% reyèl."
            )
        }
    }
}
