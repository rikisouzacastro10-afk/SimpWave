package com.simpwave.app.model

import kotlinx.serialization.Serializable

/**
 * Core audio track representation across YouTube/Piped/Invidious/InnerTube results,
 * local Room persistence, offline downloads, and the Media3 playback queue.
 */
@Serializable
data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val artistId: String? = null,
    val album: String? = null,
    val albumId: String? = null,
    val durationSeconds: Long = 0L,
    val thumbnailUrl: String? = null,
    val streamUrl: String? = null,
    val localFilePath: String? = null,
    val isLiked: Boolean = false,
    val isDemo: Boolean = false
) {
    val isDownloaded: Boolean
        get() = !localFilePath.isNullOrBlank()

    val formattedDuration: String
        get() {
            if (durationSeconds <= 0L) return "--:--"
            val mins = durationSeconds / 60
            val secs = durationSeconds % 60
            return "%d:%02d".format(mins, secs)
        }
}
