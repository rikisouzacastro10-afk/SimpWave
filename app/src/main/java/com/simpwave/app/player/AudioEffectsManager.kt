package com.simpwave.app.player

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import com.simpwave.app.data.local.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class EqualizerBand(
    val index: Int,
    val centerFreqHz: Int,
    val levelMb: Int
) {
    val label: String
        get() = if (centerFreqHz >= 1000) {
            "${centerFreqHz / 1000} kHz"
        } else {
            "$centerFreqHz Hz"
        }
}

data class EqualizerState(
    val isSupported: Boolean = false,
    val isEnabled: Boolean = false,
    val minLevelMb: Int = -1500,
    val maxLevelMb: Int = 1500,
    val bands: List<EqualizerBand> = emptyList(),
    val presets: List<String> = emptyList(),
    val selectedPresetIndex: Int? = null,
    val bassBoostStrength: Int = 0 // 0..1000
)

/**
 * Native 5-band Equalizer and BassBoost coupled directly to ExoPlayer's audioSessionId.
 */
class AudioEffectsManager(private val settingsStore: SettingsStore) {

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var currentSessionId: Int = 0

    private val _state = MutableStateFlow(EqualizerState())
    val state: StateFlow<EqualizerState> = _state.asStateFlow()

    @Synchronized
    fun attachToAudioSession(audioSessionId: Int) {
        if (audioSessionId <= 0 || audioSessionId == currentSessionId) return
        releaseEffects()
        currentSessionId = audioSessionId

        val initialSettings = settingsStore.settings.value

        runCatching {
            val eq = Equalizer(0, audioSessionId).apply {
                enabled = initialSettings.equalizerEnabled
            }
            val boost = BassBoost(0, audioSessionId).apply {
                enabled = initialSettings.equalizerEnabled && initialSettings.bassBoostStrength > 0
                if (strengthSupported) {
                    setStrength(initialSettings.bassBoostStrength.coerceIn(0, 1000).toShort())
                }
            }
            equalizer = eq
            bassBoost = boost

            val numBands = eq.numberOfBands.toInt().coerceAtMost(5)
            val range = eq.bandLevelRange
            val minMb = range.getOrNull(0)?.toInt() ?: -1500
            val maxMb = range.getOrNull(1)?.toInt() ?: 1500

            val bands = (0 until numBands).map { idx ->
                val band = idx.toShort()
                EqualizerBand(
                    index = idx,
                    centerFreqHz = (eq.getCenterFreq(band) / 1000),
                    levelMb = eq.getBandLevel(band).toInt()
                )
            }

            val presets = (0 until eq.numberOfPresets.toInt()).map { idx ->
                eq.getPresetName(idx.toShort())
            }

            _state.value = EqualizerState(
                isSupported = true,
                isEnabled = initialSettings.equalizerEnabled,
                minLevelMb = minMb,
                maxLevelMb = maxMb,
                bands = bands,
                presets = presets,
                selectedPresetIndex = null,
                bassBoostStrength = initialSettings.bassBoostStrength
            )
        }.onFailure {
            _state.value = EqualizerState(isSupported = false)
        }
    }

    @Synchronized
    fun setEnabled(enabled: Boolean) {
        settingsStore.setEqualizerEnabled(enabled)
        runCatching {
            equalizer?.enabled = enabled
            bassBoost?.enabled = enabled && _state.value.bassBoostStrength > 0
        }
        _state.update { it.copy(isEnabled = enabled) }
    }

    @Synchronized
    fun setBandLevel(bandIndex: Int, levelMb: Int) {
        val eq = equalizer ?: return
        val clamped = levelMb.coerceIn(_state.value.minLevelMb, _state.value.maxLevelMb)
        runCatching {
            eq.setBandLevel(bandIndex.toShort(), clamped.toShort())
        }
        _state.update { prev ->
            prev.copy(
                selectedPresetIndex = null,
                bands = prev.bands.map { band ->
                    if (band.index == bandIndex) band.copy(levelMb = clamped) else band
                }
            )
        }
    }

    @Synchronized
    fun applyPreset(presetIndex: Int) {
        val eq = equalizer ?: return
        runCatching {
            eq.usePreset(presetIndex.toShort())
            val updatedBands = _state.value.bands.map { band ->
                band.copy(levelMb = eq.getBandLevel(band.index.toShort()).toInt())
            }
            _state.update {
                it.copy(
                    bands = updatedBands,
                    selectedPresetIndex = presetIndex
                )
            }
        }
    }

    @Synchronized
    fun setBassBoostStrength(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        settingsStore.setBassBoostStrength(clamped)
        runCatching {
            bassBoost?.let { boost ->
                boost.enabled = _state.value.isEnabled && clamped > 0
                if (boost.strengthSupported) {
                    boost.setStrength(clamped.toShort())
                }
            }
        }
        _state.update { it.copy(bassBoostStrength = clamped) }
    }

    @Synchronized
    fun release() {
        releaseEffects()
        currentSessionId = 0
    }

    private fun releaseEffects() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        equalizer = null
        bassBoost = null
    }
}
