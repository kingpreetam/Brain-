package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "brain_battle_settings")

data class AppSettings(
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val darkModeEnabled: Boolean = true,
    val languageCode: String = "en",
    val privacyAccepted: Boolean = false
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val SOUND = booleanPreferencesKey("sound_enabled")
        val MUSIC = booleanPreferencesKey("music_enabled")
        val VIBRATION = booleanPreferencesKey("vibration_enabled")
        val DARK_MODE = booleanPreferencesKey("dark_mode_enabled")
        val LANGUAGE = stringPreferencesKey("language_code")
        val PRIVACY_ACCEPTED = booleanPreferencesKey("privacy_accepted")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            soundEnabled = prefs[Keys.SOUND] ?: true,
            musicEnabled = prefs[Keys.MUSIC] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION] ?: true,
            darkModeEnabled = prefs[Keys.DARK_MODE] ?: true,
            languageCode = prefs[Keys.LANGUAGE] ?: "en",
            privacyAccepted = prefs[Keys.PRIVACY_ACCEPTED] ?: false
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.MUSIC] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.VIBRATION] = enabled }
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setLanguageCode(code: String) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setPrivacyAccepted(accepted: Boolean) {
        context.settingsDataStore.edit { it[Keys.PRIVACY_ACCEPTED] = accepted }
    }
}
