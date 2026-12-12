package com.example.platform

import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import com.example.domain.model.SignalDirection
import com.example.domain.model.TradingSignal
import com.example.i18n.AppLanguage
import java.util.Locale

class AlertFeedbackManager(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        tts = TextToSpeech(appContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
    }

    fun playAlertTone() {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) ?: return
            val ringtone = RingtoneManager.getRingtone(appContext, uri) ?: return
            if (!ringtone.isPlaying) {
                ringtone.play()
            }
        } catch (_: Exception) {
        }
    }

    fun vibratePulse() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(140L, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(140L)
                }
            }
        } catch (_: Exception) {
        }
    }

    fun announceSignal(signal: TradingSignal, language: AppLanguage) {
        if (!ttsReady || signal.direction == SignalDirection.WAIT) return
        try {
            val locale = when (language) {
                AppLanguage.EN -> Locale.US
                AppLanguage.FR -> Locale.FRENCH
                AppLanguage.HT -> Locale("ht", "HT")
            }
            val result = tts?.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.language = if (language == AppLanguage.HT) Locale.FRENCH else Locale.US
            }
            val dirText = when (language) {
                AppLanguage.EN -> if (signal.direction == SignalDirection.CALL) "Buy Call" else "Sell Put"
                AppLanguage.FR -> if (signal.direction == SignalDirection.CALL) "Achat Call" else "Vente Put"
                AppLanguage.HT -> if (signal.direction == SignalDirection.CALL) "Achte Call" else "Vann Put"
            }
            val spoken = when (language) {
                AppLanguage.EN -> "Titan AI Signal. ${signal.marketName}. $dirText. ${signal.duration.minutes} minutes. Confidence ${signal.confidence} percent."
                AppLanguage.FR -> "Signal Titan IA. ${signal.marketName}. $dirText. ${signal.duration.minutes} minutes. Confiance ${signal.confidence} pour cent."
                AppLanguage.HT -> "Siyal Titan IA. ${signal.marketName}. $dirText. ${signal.duration.minutes} minit. Konfyans ${signal.confidence} pousan."
            }
            tts?.speak(spoken, TextToSpeech.QUEUE_FLUSH, null, "signal_${signal.marketId}")
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
    }
}
