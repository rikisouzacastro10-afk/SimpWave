package com.simpwave.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.simpwave.app.model.AppUiTheme
import com.simpwave.app.model.AudioQuality
import com.simpwave.app.ui.theme.LiquidGlassLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "simpwave_prefs")

data class UserSettings(
    val amoledBlack: Boolean = true,
    val dynamicColor: Boolean = false,
    val audioQuality: AudioQuality = AudioQuality.HIGH,
    val skipSilence: Boolean = false,
    val showLyricsByDefault: Boolean = false,
    val youtubeApiKey: String = "",
    val geminiApiKey: String = "",
    val googleCookie: String = "",
    val googleVisitorData: String = "",
    val googleAccountName: String = "",
    val selectedUiTheme: AppUiTheme = AppUiTheme.SIMPMUSIC_FLOW,
    val lyricsOffsetMs: Long = 0L,
    val equalizerEnabled: Boolean = false,
    val bassBoostStrength: Int = 0,
    val liquidGlassLevel: LiquidGlassLevel = LiquidGlassLevel.MEDIUM,
    val reverbPreset: Int = 2,
    val reverbLevel: Int = 260,
    val delayMs: Int = 180,
    val delayMix: Int = 120,
    val crossfadeSeconds: Int = 4,
    val eightDEnabled: Boolean = false,
    val virtualizerStrength: Int = 600
) {
    val isGoogleLoggedIn: Boolean
        get() = googleCookie.isNotBlank()
}

/**
 * Jetpack DataStore Preferences repository persisting WebView Google cookies, visitorData,
 * optional API keys, selected UI theme (23 UIs), audio quality, lyrics offset, and EQ state.
 */
class SettingsStore(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val settings: StateFlow<UserSettings> = context.dataStore.data
        .map { prefs ->
            val quality = prefs[KEY_AUDIO_QUALITY]?.let { name ->
                runCatching { AudioQuality.valueOf(name) }.getOrNull()
            } ?: AudioQuality.HIGH

            val uiTheme = prefs[KEY_UI_THEME]?.let { id ->
                AppUiTheme.entries.firstOrNull { it.id == id }
            } ?: AppUiTheme.SIMPMUSIC_FLOW

            val glassLevel = prefs[KEY_LIQUID_GLASS]?.let { name ->
                // Aceita tanto o nome novo (OFF/SUBTLE/...) quanto o ordinal "0".."4".
                runCatching { LiquidGlassLevel.valueOf(name) }.getOrNull()
                    ?: name.toIntOrNull()?.let { idx ->
                        LiquidGlassLevel.entries.getOrNull(idx)
                    }
            } ?: LiquidGlassLevel.MEDIUM

            UserSettings(
                amoledBlack = prefs[KEY_AMOLED_BLACK] ?: true,
                dynamicColor = prefs[KEY_DYNAMIC_COLOR] ?: false,
                audioQuality = quality,
                skipSilence = prefs[KEY_SKIP_SILENCE] ?: false,
                showLyricsByDefault = prefs[KEY_SHOW_LYRICS] ?: false,
                youtubeApiKey = prefs[KEY_YOUTUBE_API_KEY] ?: "",
                geminiApiKey = prefs[KEY_GEMINI_API_KEY] ?: "",
                googleCookie = prefs[KEY_GOOGLE_COOKIE] ?: "",
                googleVisitorData = prefs[KEY_GOOGLE_VISITOR_DATA] ?: "",
                googleAccountName = prefs[KEY_GOOGLE_ACCOUNT_NAME] ?: "",
                selectedUiTheme = uiTheme,
                lyricsOffsetMs = prefs[KEY_LYRICS_OFFSET_MS] ?: 0L,
                equalizerEnabled = prefs[KEY_EQ_ENABLED] ?: false,
                bassBoostStrength = prefs[KEY_BASS_BOOST] ?: 0,
                liquidGlassLevel = glassLevel,
                reverbPreset = prefs[KEY_REVERB_PRESET] ?: 2,
                reverbLevel = prefs[KEY_REVERB_LEVEL] ?: 260,
                delayMs = prefs[KEY_DELAY_MS] ?: 180,
                delayMix = prefs[KEY_DELAY_MIX] ?: 120,
                crossfadeSeconds = prefs[KEY_CROSSFADE_SECONDS] ?: 4,
                eightDEnabled = prefs[KEY_EIGHT_D] ?: false,
                virtualizerStrength = prefs[KEY_VIRTUALIZER] ?: 600
            )
        }
        .stateIn(scope, SharingStarted.Eagerly, UserSettings())

    fun setAmoledBlack(enabled: Boolean) = updatePref(KEY_AMOLED_BLACK, enabled)
    fun setDynamicColor(enabled: Boolean) = updatePref(KEY_DYNAMIC_COLOR, enabled)
    fun setAudioQuality(quality: AudioQuality) = updatePref(KEY_AUDIO_QUALITY, quality.name)
    fun setSkipSilence(enabled: Boolean) = updatePref(KEY_SKIP_SILENCE, enabled)
    fun setShowLyricsByDefault(enabled: Boolean) = updatePref(KEY_SHOW_LYRICS, enabled)
    fun setYoutubeApiKey(key: String) = updatePref(KEY_YOUTUBE_API_KEY, key.trim())
    fun setGeminiApiKey(key: String) = updatePref(KEY_GEMINI_API_KEY, key.trim())
    fun setSelectedUiTheme(theme: AppUiTheme) = updatePref(KEY_UI_THEME, theme.id)
    fun setLyricsOffsetMs(offsetMs: Long) = updatePref(KEY_LYRICS_OFFSET_MS, offsetMs)
    fun setEqualizerEnabled(enabled: Boolean) = updatePref(KEY_EQ_ENABLED, enabled)
    fun setBassBoostStrength(strength: Int) = updatePref(KEY_BASS_BOOST, strength)
    fun setLiquidGlassLevel(level: LiquidGlassLevel) = updatePref(KEY_LIQUID_GLASS, level.name)
    fun setReverbPreset(preset: Int) = updatePref(KEY_REVERB_PRESET, preset)
    fun setReverbLevel(level: Int) = updatePref(KEY_REVERB_LEVEL, level)
    fun setDelayMs(ms: Int) = updatePref(KEY_DELAY_MS, ms)
    fun setDelayMix(mix: Int) = updatePref(KEY_DELAY_MIX, mix)
    fun setCrossfadeSeconds(seconds: Int) = updatePref(KEY_CROSSFADE_SECONDS, seconds)
    fun setEightDEnabled(enabled: Boolean) = updatePref(KEY_EIGHT_D, enabled)
    fun setVirtualizerStrength(strength: Int) = updatePref(KEY_VIRTUALIZER, strength)

    fun saveGoogleWebSession(
        cookie: String,
        visitorData: String,
        accountLabel: String = "Conta Google Conectada"
    ) {
        scope.launch {
            context.dataStore.edit { prefs ->
                prefs[KEY_GOOGLE_COOKIE] = cookie.trim()
                if (visitorData.isNotBlank()) prefs[KEY_GOOGLE_VISITOR_DATA] = visitorData.trim()
                prefs[KEY_GOOGLE_ACCOUNT_NAME] = accountLabel
            }
        }
    }

    fun saveVisitorData(visitorData: String) {
        if (visitorData.isBlank()) return
        updatePref(KEY_GOOGLE_VISITOR_DATA, visitorData.trim())
    }

    fun clearGoogleSession() {
        scope.launch {
            context.dataStore.edit { prefs ->
                prefs.remove(KEY_GOOGLE_COOKIE)
                prefs.remove(KEY_GOOGLE_ACCOUNT_NAME)
            }
        }
    }

    private fun <T> updatePref(key: Preferences.Key<T>, value: T) {
        scope.launch {
            context.dataStore.edit { prefs ->
                prefs[key] = value
            }
        }
    }

    private companion object {
        val KEY_AMOLED_BLACK = booleanPreferencesKey("amoled_black")
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val KEY_AUDIO_QUALITY = stringPreferencesKey("audio_quality")
        val KEY_SKIP_SILENCE = booleanPreferencesKey("skip_silence")
        val KEY_SHOW_LYRICS = booleanPreferencesKey("show_lyrics_default")
        val KEY_YOUTUBE_API_KEY = stringPreferencesKey("youtube_api_key")
        val KEY_GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
        val KEY_GOOGLE_COOKIE = stringPreferencesKey("google_cookie")
        val KEY_GOOGLE_VISITOR_DATA = stringPreferencesKey("google_visitor_data")
        val KEY_GOOGLE_ACCOUNT_NAME = stringPreferencesKey("google_account_name")
        val KEY_UI_THEME = stringPreferencesKey("selected_ui_theme")
        val KEY_LYRICS_OFFSET_MS = longPreferencesKey("lyrics_offset_ms")
        val KEY_EQ_ENABLED = booleanPreferencesKey("equalizer_enabled")
        val KEY_BASS_BOOST = intPreferencesKey("bass_boost_strength")
        val KEY_LIQUID_GLASS = stringPreferencesKey("liquid_glass_level")
        val KEY_REVERB_PRESET = intPreferencesKey("reverb_preset")
        val KEY_REVERB_LEVEL = intPreferencesKey("reverb_level")
        val KEY_DELAY_MS = intPreferencesKey("delay_ms")
        val KEY_DELAY_MIX = intPreferencesKey("delay_mix")
        val KEY_CROSSFADE_SECONDS = intPreferencesKey("crossfade_seconds")
        val KEY_EIGHT_D = booleanPreferencesKey("eight_d_enabled")
        val KEY_VIRTUALIZER = intPreferencesKey("virtualizer_strength")
    }
}
