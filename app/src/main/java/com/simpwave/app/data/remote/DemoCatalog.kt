package com.simpwave.app.data.remote

import com.simpwave.app.model.HomeSection
import com.simpwave.app.model.Track

/**
 * Curated Creative Commons / open-stream demo tracks used as a resilient fallback
 * when offline or if remote InnerTube discovery is unavailable.
 */
object DemoCatalog {

    val tracks: List<Track> = listOf(
        Track(
            id = "demo_soundhelix_1",
            title = "Midnight Synthwave",
            artist = "SoundHelix Collective",
            album = "Neon Horizons",
            durationSeconds = 372L,
            thumbnailUrl = "https://picsum.photos/seed/simpwave1/544/544",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            isDemo = true
        ),
        Track(
            id = "demo_soundhelix_2",
            title = "Orbital Drift",
            artist = "SoundHelix Collective",
            album = "Neon Horizons",
            durationSeconds = 425L,
            thumbnailUrl = "https://picsum.photos/seed/simpwave2/544/544",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            isDemo = true
        ),
        Track(
            id = "demo_soundhelix_3",
            title = "Glass Rain",
            artist = "Aurora Signal",
            album = "Nocturne Echoes",
            durationSeconds = 344L,
            thumbnailUrl = "https://picsum.photos/seed/simpwave3/544/544",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            isDemo = true
        ),
        Track(
            id = "demo_soundhelix_4",
            title = "Cybernetic Pulse",
            artist = "Vektor Wave",
            album = "Analog Dreams",
            durationSeconds = 302L,
            thumbnailUrl = "https://picsum.photos/seed/simpwave4/544/544",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            isDemo = true
        ),
        Track(
            id = "demo_soundhelix_5",
            title = "Velvet Frequency",
            artist = "Aurora Signal",
            album = "Nocturne Echoes",
            durationSeconds = 354L,
            thumbnailUrl = "https://picsum.photos/seed/simpwave5/544/544",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
            isDemo = true
        )
    )

    fun homeSections(): List<HomeSection> = listOf(
        HomeSection(
            id = "demo_quick_picks",
            title = "Seleção Rápida (Modo Demonstração)",
            subtitle = "Faixas abertas prontas para testar o motor Media3",
            tracks = tracks
        )
    )

    fun search(query: String): List<Track> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return tracks
        return tracks.filter {
            it.title.lowercase().contains(q) ||
                it.artist.lowercase().contains(q) ||
                (it.album?.lowercase()?.contains(q) == true)
        }
    }
}
