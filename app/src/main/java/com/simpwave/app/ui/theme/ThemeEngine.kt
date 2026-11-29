package com.simpwave.app.ui.theme

import com.simpwave.app.data.local.SettingsStore
import com.simpwave.app.data.remote.PaletteExtractor
import com.simpwave.app.data.repository.MusicRepository
import com.simpwave.app.model.AppUiTheme
import com.simpwave.app.model.ArtworkPalette
import com.simpwave.app.model.LyricsResult
import com.simpwave.app.model.PlaybackState
import com.simpwave.app.model.Track
import com.simpwave.app.player.AudioEffectsManager
import com.simpwave.app.player.AudioFxState
import com.simpwave.app.player.EqualizerState
import com.simpwave.app.player.PlaybackController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LyricsState(
    val trackId: String? = null,
    val lyrics: LyricsResult? = null,
    val isLoading: Boolean = false,
    val notFound: Boolean = false
)

/**
 * Complete reactive snapshot consumed by all 23 UI themes simultaneously.
 * Switching themes updates [selectedTheme] without interrupting Media3 playback.
 */
data class ThemeEngineState(
    val playback: PlaybackState = PlaybackState(),
    val lyricsState: LyricsState = LyricsState(),
    val lyricsOffsetMs: Long = 0L,
    val artworkPalette: ArtworkPalette = ArtworkPalette(),
    val selectedTheme: AppUiTheme = AppUiTheme.SIMPMUSIC_FLOW,
    val equalizer: EqualizerState = EqualizerState(),
    val audioFx: AudioFxState = AudioFxState(),
    val liquidGlassLevel: LiquidGlassLevel = LiquidGlassLevel.MEDIUM,
    val likedTrackIds: Set<String> = emptySet(),
    val downloadProgress: Map<String, Float> = emptyMap()
)

/**
 * Centralized ThemeEngine managing player state, synced lyrics + offset, dynamic Palette colors,
 * equalizer state, and instant 23-UI theme switching.
 */
class ThemeEngine(
    private val playbackController: PlaybackController,
    private val repository: MusicRepository,
    private val settingsStore: SettingsStore,
    private val paletteExtractor: PaletteExtractor,
    private val audioEffectsManager: AudioEffectsManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _lyricsState = MutableStateFlow(LyricsState())
    private val _artworkPalette = MutableStateFlow(ArtworkPalette())

    private var lyricsJob: Job? = null
    private var paletteJob: Job? = null

    val state: StateFlow<ThemeEngineState> = combine(
        playbackController.state,
        _lyricsState,
        _artworkPalette,
        settingsStore.settings,
        audioEffectsManager.state,
        repository.observeLikedTrackIds(),
        repository.downloadProgress,
        audioEffectsManager.fxState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val playback = values[0] as PlaybackState
        val lyrics = values[1] as LyricsState
        val palette = values[2] as ArtworkPalette
        val settings = values[3] as com.simpwave.app.data.local.UserSettings
        val eq = values[4] as EqualizerState
        val likedIds = values[5] as Set<String>
        val downloads = values[6] as Map<String, Float>
        val fx = values[7] as AudioFxState

        ThemeEngineState(
            playback = playback,
            lyricsState = lyrics,
            lyricsOffsetMs = settings.lyricsOffsetMs,
            artworkPalette = palette,
            selectedTheme = settings.selectedUiTheme,
            equalizer = eq,
            audioFx = fx,
            liquidGlassLevel = settings.liquidGlassLevel,
            likedTrackIds = likedIds,
            downloadProgress = downloads
        )
    }.stateIn(scope, SharingStarted.Eagerly, ThemeEngineState())

    init {
        observeCurrentTrackChanges()
    }

    private fun observeCurrentTrackChanges() {
        scope.launch {
            playbackController.state
                .distinctUntilChangedBy { it.currentTrack?.id }
                .collect { pb ->
                    val track = pb.currentTrack
                    if (track == null) {
                        _lyricsState.value = LyricsState()
                        _artworkPalette.value = ArtworkPalette()
                    } else {
                        loadLyrics(track)
                        loadPalette(track.thumbnailUrl)
                    }
                }
        }
    }

    private fun loadLyrics(track: Track) {
        lyricsJob?.cancel()
        lyricsJob = scope.launch {
            _lyricsState.value = LyricsState(trackId = track.id, isLoading = true)
            val result = repository.fetchLyrics(track).getOrNull()
            _lyricsState.value = LyricsState(
                trackId = track.id,
                lyrics = result,
                isLoading = false,
                notFound = result == null
            )
        }
    }

    private fun loadPalette(thumbnailUrl: String?) {
        paletteJob?.cancel()
        paletteJob = scope.launch {
            _artworkPalette.value = paletteExtractor.extractPalette(thumbnailUrl)
        }
    }

    // --- Unified Player & Theme Actions ---
    fun playTrack(track: Track, queue: List<Track> = listOf(track)) =
        playbackController.playTrack(track, queue)

    fun playNextInQueue(track: Track) = playbackController.playNextInQueue(track)
    fun addToQueue(track: Track) = playbackController.addToQueue(track)
    fun skipToQueueIndex(index: Int) = playbackController.skipToQueueIndex(index)
    fun removeFromQueue(index: Int) = playbackController.removeFromQueue(index)
    fun togglePlayPause() = playbackController.togglePlayPause()
    fun skipToNext() = playbackController.skipToNext()
    fun skipToPrevious() = playbackController.skipToPrevious()
    fun seekTo(positionMs: Long) = playbackController.seekTo(positionMs)
    fun setVolume(volume: Float) = playbackController.setVolume(volume)
    fun toggleShuffle() = playbackController.toggleShuffle()
    fun cycleRepeatMode() = playbackController.cycleRepeatMode()
    fun setSleepTimer(minutes: Int?) = playbackController.setSleepTimer(minutes)
    fun dismissError() = playbackController.dismissError()

    fun toggleLike(track: Track) {
        scope.launch { repository.toggleLike(track) }
    }

    fun selectUiTheme(theme: AppUiTheme) {
        settingsStore.setSelectedUiTheme(theme)
    }

    fun selectLiquidGlassLevel(level: LiquidGlassLevel) {
        settingsStore.setLiquidGlassLevel(level)
    }

    // --- Audio FX (PresetReverb / Delay / Crossfade / 8D Virtualizer) ---
    fun setReverbPreset(index: Int) = audioEffectsManager.setReverbPreset(index)
    fun setReverbLevel(level: Int) = audioEffectsManager.setReverbLevel(level)
    fun setDelayMs(delayMs: Int) = audioEffectsManager.setDelayMs(delayMs)
    fun setDelayMix(mix: Int) = audioEffectsManager.setDelayMix(mix)
    fun setCrossfadeSeconds(seconds: Int) = audioEffectsManager.setCrossfadeSeconds(seconds)
    fun setEightDEnabled(enabled: Boolean) = audioEffectsManager.setEightDEnabled(enabled)
    fun setVirtualizerStrength(strength: Int) = audioEffectsManager.setVirtualizerStrength(strength)

    fun adjustLyricsOffset(deltaMs: Long) {
        val current = settingsStore.settings.value.lyricsOffsetMs
        val next = (current + deltaMs).coerceIn(-10_000L, 10_000L)
        settingsStore.setLyricsOffsetMs(next)
    }

    fun resetLyricsOffset() {
        settingsStore.setLyricsOffsetMs(0L)
    }
}
