package com.simpwave.app.model

/**
 * User-created or remote music playlist.
 */
data class Playlist(
    val id: String,
    val name: String,
    val description: String = "",
    val thumbnailUrl: String? = null,
    val tracks: List<Track> = emptyList(),
    val trackCount: Int = tracks.size,
    val isRemote: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * A horizontal or vertical section displayed on the Home screen.
 */
data class HomeSection(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val tracks: List<Track> = emptyList(),
    val playlists: List<Playlist> = emptyList()
)

/**
 * Search filter chips inspired by SimpMusic / YouTube Music.
 */
enum class SearchFilter(val label: String, val innerTubeParams: String?) {
    ALL("Tudo", null),
    SONGS("Músicas", "EgWKAQIIAWoKEAkQBRAKEAMQBA%3D%3D"),
    VIDEOS("Vídeos", "EgWKAQIQAWoKEAkQChAFEAMQBA%3D%3D"),
    ALBUMS("Álbuns", "EgWKAQIYAWoKEAkQChAFEAMQBA%3D%3D"),
    PLAYLISTS("Playlists", "EgWKAQIoAWoKEAkQChAFEAMQBA%3D%3D")
}

/**
 * Search response containing mixed track & playlist results.
 */
data class SearchResults(
    val tracks: List<Track> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val isFromFallback: Boolean = false
)
