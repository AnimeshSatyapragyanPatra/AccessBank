package com.accessbank.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.accessbank.model.AccessibilityState
import com.accessbank.model.TextSize
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "accessibility_prefs")

@Singleton
class AccessibilityRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val TEXT_SIZE = stringPreferencesKey("text_size")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val ONE_TAP_CONFIRM = booleanPreferencesKey("one_tap_confirm")
        val LARGE_TAP_TARGETS = booleanPreferencesKey("large_tap_targets")
        val SCREEN_READER = booleanPreferencesKey("screen_reader")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val LANGUAGE = stringPreferencesKey("language")
    }

    val accessibilityState: Flow<AccessibilityState> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            AccessibilityState(
                highContrast = prefs[Keys.HIGH_CONTRAST] ?: true,
                textSize = TextSize.valueOf(prefs[Keys.TEXT_SIZE] ?: TextSize.MEDIUM.name),
                reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
                oneTapConfirm = prefs[Keys.ONE_TAP_CONFIRM] ?: true,
                largeTapTargets = prefs[Keys.LARGE_TAP_TARGETS] ?: true,
                screenReader = prefs[Keys.SCREEN_READER] ?: false,
                voiceAssistantEnabled = prefs[Keys.VOICE_ENABLED] ?: true,
                preferredLanguage = prefs[Keys.LANGUAGE] ?: "en"
            )
        }

    suspend fun updateHighContrast(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun updateTextSize(size: TextSize) {
        context.dataStore.edit { it[Keys.TEXT_SIZE] = size.name }
    }

    suspend fun updateReduceMotion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCE_MOTION] = enabled }
    }

    suspend fun updateOneTapConfirm(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ONE_TAP_CONFIRM] = enabled }
    }

    suspend fun updateLargeTapTargets(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LARGE_TAP_TARGETS] = enabled }
    }

    suspend fun updateScreenReader(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SCREEN_READER] = enabled }
    }

    suspend fun updateVoiceEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOICE_ENABLED] = enabled }
    }

    suspend fun updateLanguage(language: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language }
    }
}
