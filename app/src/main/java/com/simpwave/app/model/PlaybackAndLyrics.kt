package com.simpwave.app.model

/**
 * A single line of lyrics, optionally carrying a start timestamp in milliseconds for synced display.
 */
data class LyricLine(
    val timestampMs: Long?,
    val text: String
)

/**
 * Complete lyrics response for a track.
 */
data class LyricsResult(
    val trackName: String,
    val artistName: String,
    val lines: List<LyricLine>,
    val isSynced: Boolean,
    val source: String = "LRCLIB"
)

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

enum class AudioQuality(val label: String, val maxBitrateKbps: Int) {
    LOW("Econômica (64 kbps)", 80),
    MEDIUM("Normal (128 kbps)", 160),
    HIGH("Alta (256+ kbps)", 512)
}

/**
 * Reactive UI state representing the active Media3 playback session.
 */
data class PlaybackState(
    val currentTrack: Track? = null,
    val queue: List<Track> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isResolvingStream: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val sleepTimerRemainingMs: Long? = null,
    val requiresGoogleLogin: Boolean = false,
    /** Cliente InnerTube que gerou a URL em uso (ANDROID_VR, IOS, PIPED...). */
    val streamClientLabel: String? = null,
    val streamBitrateKbps: Int = 0,
    val streamMimeLabel: String = "",
    val errorMessage: String? = null,
    /** Último erro detalhado (HTTP/ExoPlayer) que permanece visível no selo do player. */
    val lastErrorDetail: String? = null
)
