package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ultron_settings")

data class UltronSettings(
  val geminiApiKey: String,
  val voicePitch: Float,
  val voiceRate: Float,
  val languageCode: String,
  val autoSpeak: Boolean,
  val hapticFeedback: Boolean,
  val deepMaleVoice: Boolean
)

class SettingsRepository(private val context: Context) {

  private object Keys {
    val API_KEY = stringPreferencesKey("gemini_api_key")
    val VOICE_PITCH = floatPreferencesKey("voice_pitch")
    val VOICE_RATE = floatPreferencesKey("voice_rate")
    val LANGUAGE_CODE = stringPreferencesKey("language_code")
    val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
    val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
    val DEEP_MALE = booleanPreferencesKey("deep_male_voice")
  }

  // Check BuildConfig first for default key if available
  private val buildConfigKey: String = try {
    val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
    (field.get(null) as? String) ?: ""
  } catch (_: Exception) {
    ""
  }

  val settingsFlow: Flow<UltronSettings> = context.dataStore.data.map { prefs ->
    val storedKey = prefs[Keys.API_KEY] ?: ""
    val effectiveKey = if (storedKey.isNotBlank()) storedKey else buildConfigKey
    UltronSettings(
      geminiApiKey = effectiveKey,
      voicePitch = prefs[Keys.VOICE_PITCH] ?: 0.70f, // Deep male pitch default
      voiceRate = prefs[Keys.VOICE_RATE] ?: 0.95f,
      languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en-US",
      autoSpeak = prefs[Keys.AUTO_SPEAK] ?: true,
      hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
      deepMaleVoice = prefs[Keys.DEEP_MALE] ?: true
    )
  }

  suspend fun updateApiKey(key: String) {
    context.dataStore.edit { it[Keys.API_KEY] = key.trim() }
  }

  suspend fun updateVoicePitch(pitch: Float) {
    context.dataStore.edit { it[Keys.VOICE_PITCH] = pitch }
  }

  suspend fun updateVoiceRate(rate: Float) {
    context.dataStore.edit { it[Keys.VOICE_RATE] = rate }
  }

  suspend fun updateLanguage(lang: String) {
    context.dataStore.edit { it[Keys.LANGUAGE_CODE] = lang }
  }

  suspend fun updateAutoSpeak(enabled: Boolean) {
    context.dataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
  }

  suspend fun updateHapticFeedback(enabled: Boolean) {
    context.dataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
  }

  suspend fun updateDeepMaleVoice(enabled: Boolean) {
    context.dataStore.edit { 
      it[Keys.DEEP_MALE] = enabled
      if (enabled) {
        it[Keys.VOICE_PITCH] = 0.70f
      } else {
        it[Keys.VOICE_PITCH] = 1.0f
      }
    }
  }
}
