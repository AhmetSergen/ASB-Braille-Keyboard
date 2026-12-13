package com.asb.asbkeyboard.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/** One store per process, shared by the keyboard service and the settings screen. */
private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Persists [KeyboardSettings], so they survive the keyboard service being restarted. */
class SettingsRepository(context: Context) {
    private val store = context.applicationContext.settingsStore

    val settings: Flow<KeyboardSettings> = store.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { it.toSettings() }

    suspend fun update(transform: (KeyboardSettings) -> KeyboardSettings) {
        store.edit { preferences ->
            val updated = transform(preferences.toSettings())
            preferences[SPEECH] = updated.speech
            preferences[VIBRATION] = updated.vibration
            preferences[SPEECH_RATE] = SpeechRate.clamp(updated.speechRate)
            preferences[TYPING_DELAY] = TypingDelay.clamp(updated.typingDelay)
            preferences[ERROR_TOLERANCE] = updated.errorTolerance
            preferences[MIC_BUTTON] = updated.micButton
            preferences[MIC_POSITION] = updated.micPosition.name
            preferences[FULL_SCREEN] = updated.fullScreen
            preferences[TURKISH_LETTERS] = updated.turkishLetters
        }
    }

    private fun Preferences.toSettings(): KeyboardSettings {
        val defaults = KeyboardSettings()
        return KeyboardSettings(
            speech = this[SPEECH] ?: defaults.speech,
            vibration = this[VIBRATION] ?: defaults.vibration,
            speechRate = SpeechRate.clamp(this[SPEECH_RATE] ?: defaults.speechRate),
            typingDelay = TypingDelay.clamp(this[TYPING_DELAY] ?: defaults.typingDelay),
            errorTolerance = this[ERROR_TOLERANCE] ?: defaults.errorTolerance,
            micButton = this[MIC_BUTTON] ?: defaults.micButton,
            micPosition = MicPosition.entries.firstOrNull { it.name == this[MIC_POSITION] } ?: defaults.micPosition,
            fullScreen = this[FULL_SCREEN] ?: defaults.fullScreen,
            turkishLetters = this[TURKISH_LETTERS] ?: defaults.turkishLetters,
        )
    }

    private companion object {
        val SPEECH = booleanPreferencesKey("speech")
        val VIBRATION = booleanPreferencesKey("vibration")
        val SPEECH_RATE = intPreferencesKey("speech_rate")
        val TYPING_DELAY = intPreferencesKey("typing_delay")
        val ERROR_TOLERANCE = booleanPreferencesKey("error_tolerance")
        val MIC_BUTTON = booleanPreferencesKey("mic_button")
        val MIC_POSITION = stringPreferencesKey("mic_position")
        val FULL_SCREEN = booleanPreferencesKey("full_screen")
        val TURKISH_LETTERS = booleanPreferencesKey("turkish_letters")
    }
}
