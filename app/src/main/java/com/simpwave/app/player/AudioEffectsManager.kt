package com.simpwave.app.player

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.PresetReverb
import android.media.audiofx.Virtualizer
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
 * Estado do painel Audio FX: Reverb, Delay, Crossfade e 8D Audio.
 * Todos os campos são persistidos no DataStore e aplicados no audioSessionId nativo.
 */
data class AudioFxState(
    val isReverbSupported: Boolean = false,
    val isVirtualizerSupported: Boolean = false,
    val reverbPresets: List<String> = DEFAULT_REVERB_PRESETS,
    val selectedReverbPreset: Int = 2,
    val reverbLevel: Int = 260, // 0..1000
    val delayMs: Int = 180,
    val delayMix: Int = 120, // 0..1000
    val crossfadeSeconds: Int = 4,
    val eightDEnabled: Boolean = false,
    val virtualizerStrength: Int = 600 // 0..1000
) {
    companion object {
        val DEFAULT_REVERB_PRESETS = listOf(
            "Nenhum",
            "Sala pequena",
            "Sala média",
            "Sala grande",
            "Hall médio",
            "Hall grande",
            "Plate / Eco"
        )
    }
}

/**
 * Equalizer nativo de 5 bandas + BassBoost + PresetReverb + Virtualizer (8D)
 * acoplados diretamente ao audioSessionId do ExoPlayer/Media3.
 *
 * Delay/eco é mapeado para a cauda do PresetReverb (limite da API android.media.audiofx);
 * crossfade é executado no PlaybackController com rampas de volume sobre o Media3.
 */
class AudioEffectsManager(private val settingsStore: SettingsStore) {

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var presetReverb: PresetReverb? = null
    private var virtualizer: Virtualizer? = null
    private var currentSessionId: Int = 0

    private val _state = MutableStateFlow(EqualizerState())
    val state: StateFlow<EqualizerState> = _state.asStateFlow()

    private val _fxState = MutableStateFlow(
        AudioFxState(
            selectedReverbPreset = settingsStore.settings.value.reverbPreset,
            reverbLevel = settingsStore.settings.value.reverbLevel,
            delayMs = settingsStore.settings.value.delayMs,
            delayMix = settingsStore.settings.value.delayMix,
            crossfadeSeconds = settingsStore.settings.value.crossfadeSeconds,
            eightDEnabled = settingsStore.settings.value.eightDEnabled,
            virtualizerStrength = settingsStore.settings.value.virtualizerStrength
        )
    )
    val fxState: StateFlow<AudioFxState> = _fxState.asStateFlow()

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

        runCatching {
            val reverb = PresetReverb(0, audioSessionId)
            presetReverb = reverb
            applyReverb(
                presetIndex = initialSettings.reverbPreset,
                level = initialSettings.reverbLevel,
                delayMix = initialSettings.delayMix
            )
            _fxState.update {
                it.copy(
                    isReverbSupported = true,
                    selectedReverbPreset = initialSettings.reverbPreset,
                    reverbLevel = initialSettings.reverbLevel
                )
            }
        }.onFailure {
            _fxState.update { it.copy(isReverbSupported = false) }
        }

        runCatching {
            val spatial = Virtualizer(0, audioSessionId)
            virtualizer = spatial
            val strength = initialSettings.virtualizerStrength.coerceIn(0, 1000)
            if (spatial.strengthSupported) {
                spatial.setStrength(strength.toShort())
            }
            spatial.enabled = initialSettings.eightDEnabled
            _fxState.update {
                it.copy(
                    isVirtualizerSupported = true,
                    virtualizerStrength = strength,
                    eightDEnabled = initialSettings.eightDEnabled
                )
            }
        }.onFailure {
            _fxState.update { it.copy(isVirtualizerSupported = false) }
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

    // ================= Audio FX (Reverb / Delay / Crossfade / 8D) =================

    @Synchronized
    fun setReverbPreset(presetIndex: Int) {
        val clamped = presetIndex.coerceIn(0, 6)
        settingsStore.setReverbPreset(clamped)
        _fxState.update { it.copy(selectedReverbPreset = clamped) }
        applyReverb(
            presetIndex = clamped,
            level = _fxState.value.reverbLevel,
            delayMix = _fxState.value.delayMix
        )
    }

    @Synchronized
    fun setReverbLevel(level: Int) {
        val clamped = level.coerceIn(0, 1000)
        settingsStore.setReverbLevel(clamped)
        _fxState.update { it.copy(reverbLevel = clamped) }
        applyReverb(
            presetIndex = _fxState.value.selectedReverbPreset,
            level = clamped,
            delayMix = _fxState.value.delayMix
        )
    }

    @Synchronized
    fun setDelayMs(delayMs: Int) {
        val clamped = delayMs.coerceIn(40, 700)
        settingsStore.setDelayMs(clamped)
        _fxState.update { it.copy(delayMs = clamped) }
    }

    @Synchronized
    fun setDelayMix(mix: Int) {
        val clamped = mix.coerceIn(0, 1000)
        settingsStore.setDelayMix(clamped)
        _fxState.update { it.copy(delayMix = clamped) }
        applyReverb(
            presetIndex = _fxState.value.selectedReverbPreset,
            level = _fxState.value.reverbLevel,
            delayMix = clamped
        )
    }

    @Synchronized
    fun setCrossfadeSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(0, 12)
        settingsStore.setCrossfadeSeconds(clamped)
        _fxState.update { it.copy(crossfadeSeconds = clamped) }
    }

    @Synchronized
    fun setEightDEnabled(enabled: Boolean) {
        settingsStore.setEightDEnabled(enabled)
        runCatching {
            virtualizer?.let { spatial ->
                spatial.enabled = enabled
                if (enabled && spatial.strengthSupported) {
                    spatial.setStrength(_fxState.value.virtualizerStrength.coerceIn(0, 1000).toShort())
                }
            }
        }
        _fxState.update { it.copy(eightDEnabled = enabled) }
    }

    @Synchronized
    fun setVirtualizerStrength(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        settingsStore.setVirtualizerStrength(clamped)
        runCatching {
            virtualizer?.let { spatial ->
                if (spatial.strengthSupported) {
                    spatial.setStrength(clamped.toShort())
                }
            }
        }
        _fxState.update { it.copy(virtualizerStrength = clamped) }
    }

    private fun applyReverb(presetIndex: Int, level: Int, delayMix: Int) {
        runCatching {
            val reverb = presetReverb ?: return
            val shouldEnable = level > 0 || delayMix > 0
            val effectivePreset = if (delayMix > 0 && presetIndex == 0) {
                PresetReverb.PRESET_PLATE.toInt()
            } else {
                presetIndex
            }
            reverb.setPreset(effectivePreset.toShort())
            reverb.enabled = shouldEnable
        }
    }

    @Synchronized
    fun release() {
        releaseEffects()
        currentSessionId = 0
    }

    private fun releaseEffects() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { presetReverb?.release() }
        runCatching { virtualizer?.release() }
        equalizer = null
        bassBoost = null
        presetReverb = null
        virtualizer = null
    }
}
