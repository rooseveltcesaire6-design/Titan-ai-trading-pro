package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AccountMode
import com.example.domain.model.SignalDuration
import com.example.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "titan_settings")

data class TerminalSettings(
    val language: AppLanguage = AppLanguage.EN,
    val accountMode: AccountMode = AccountMode.DEMO,
    val soundAlertsEnabled: Boolean = true,
    val voiceAnnouncementsEnabled: Boolean = false,
    val vibrationAlertsEnabled: Boolean = true,
    val autoRefreshEnabled: Boolean = true,
    val autoRefreshIntervalSec: Int = 30,
    val confidenceThreshold: Int = 70,
    val defaultDuration: SignalDuration = SignalDuration.M1
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val ACCOUNT_MODE = stringPreferencesKey("account_mode")
        val SOUND_ALERTS = booleanPreferencesKey("sound_alerts")
        val VOICE_ALERTS = booleanPreferencesKey("voice_alerts")
        val VIBRATION_ALERTS = booleanPreferencesKey("vibration_alerts")
        val AUTO_REFRESH = booleanPreferencesKey("auto_refresh")
        val REFRESH_INTERVAL = intPreferencesKey("refresh_interval")
        val CONFIDENCE_THRESHOLD = intPreferencesKey("confidence_threshold")
        val DEFAULT_DURATION = stringPreferencesKey("default_duration")
    }

    val settingsFlow: Flow<TerminalSettings> = context.dataStore.data.map { prefs ->
        TerminalSettings(
            language = AppLanguage.entries.firstOrNull { it.code == prefs[Keys.LANGUAGE] } ?: AppLanguage.EN,
            accountMode = AccountMode.entries.firstOrNull { it.name == prefs[Keys.ACCOUNT_MODE] } ?: AccountMode.DEMO,
            soundAlertsEnabled = prefs[Keys.SOUND_ALERTS] ?: true,
            voiceAnnouncementsEnabled = prefs[Keys.VOICE_ALERTS] ?: false,
            vibrationAlertsEnabled = prefs[Keys.VIBRATION_ALERTS] ?: true,
            autoRefreshEnabled = prefs[Keys.AUTO_REFRESH] ?: true,
            autoRefreshIntervalSec = prefs[Keys.REFRESH_INTERVAL] ?: 30,
            confidenceThreshold = prefs[Keys.CONFIDENCE_THRESHOLD] ?: 70,
            defaultDuration = SignalDuration.entries.firstOrNull { it.name == prefs[Keys.DEFAULT_DURATION] } ?: SignalDuration.M1
        )
    }

    suspend fun setLanguage(lang: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = lang.code }
    }

    suspend fun setAccountMode(mode: AccountMode) {
        context.dataStore.edit { it[Keys.ACCOUNT_MODE] = mode.name }
    }

    suspend fun setSoundAlerts(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ALERTS] = enabled }
    }

    suspend fun setVoiceAnnouncements(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOICE_ALERTS] = enabled }
    }

    suspend fun setVibrationAlerts(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATION_ALERTS] = enabled }
    }

    suspend fun setAutoRefresh(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_REFRESH] = enabled }
    }

    suspend fun setRefreshInterval(seconds: Int) {
        context.dataStore.edit { it[Keys.REFRESH_INTERVAL] = seconds }
    }

    suspend fun setConfidenceThreshold(threshold: Int) {
        context.dataStore.edit { it[Keys.CONFIDENCE_THRESHOLD] = threshold.coerceIn(55, 95) }
    }

    suspend fun setDefaultDuration(duration: SignalDuration) {
        context.dataStore.edit { it[Keys.DEFAULT_DURATION] = duration.name }
    }
}
