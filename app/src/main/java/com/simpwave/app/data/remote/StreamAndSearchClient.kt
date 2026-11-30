package com.simpwave.app.data.remote

import com.simpwave.app.data.local.SettingsStore
import com.simpwave.app.model.AudioQuality
import com.simpwave.app.model.SearchFilter
import com.simpwave.app.model.SearchResults
import com.simpwave.app.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl

/**
 * Multi-provider search & audio stream resolver that works WITHOUT requiring any API Key:
 * - Search: InnerTube WEB_REMIX -> YouTube Data API v3 (optional) -> Piped -> Invidious -> DemoCatalog.
 * - Stream URL: InnerTube (VR/iOS/AndroidMusic/Embedded + Google Session) -> Piped -> Invidious.
 */
class StreamAndSearchClient(
    private val youTubeApi: YouTubeDataApi,
    private val pipedApi: PipedApi,
    private val invidiousApi: InvidiousApi,
    private val innerTubeClient: InnerTubeClient,
    private val settingsStore: SettingsStore
) {

    suspend fun search(query: String, filter: SearchFilter): SearchResults = withContext(Dispatchers.IO) {
        val ytKey = settingsStore.settings.value.youtubeApiKey

        // 1. Optional YouTube Data API v3 (only if user configured a key)
        if (ytKey.isNotBlank()) {
            val ytResults = runCatching { searchViaYouTubeDataApi(query, ytKey) }.getOrNull()
            if (!ytResults.isNullOrEmpty()) {
                return@withContext SearchResults(tracks = ytResults)
            }
        }

        // 2. Native InnerTube WEB_REMIX (zero API key required, supports Google login)
        val innerTubeResults = innerTubeClient.search(query, filter).getOrNull()
        if (innerTubeResults != null && innerTubeResults.tracks.isNotEmpty()) {
            return@withContext innerTubeResults
        }

        // 3. Piped public instances fallback
        val pipedFilter = when (filter) {
            SearchFilter.SONGS -> "music_songs"
            SearchFilter.VIDEOS -> "music_videos"
            SearchFilter.ALBUMS -> "music_albums"
            SearchFilter.PLAYLISTS -> "music_playlists"
            SearchFilter.ALL -> "music_songs"
        }
        for (instance in PIPED_INSTANCES) {
            val pipedTracks = runCatching {
                val url = "$instance/search".toHttpUrl().newBuilder()
                    .addQueryParameter("q", query)
                    .addQueryParameter("filter", pipedFilter)
                    .build()
                    .toString()
                pipedApi.search(url).items.mapNotNull { item ->
                    val videoId = item.url.substringAfter("v=").substringBefore("&")
                        .takeIf { it.isNotBlank() && !item.url.contains("/channel/") }
                        ?: return@mapNotNull null
                    Track(
                        id = videoId,
                        title = item.title,
                        artist = item.uploaderName.ifBlank { "Artista" },
                        durationSeconds = item.duration,
                        thumbnailUrl = item.thumbnail
                    )
                }
            }.getOrNull()
            if (!pipedTracks.isNullOrEmpty()) {
                return@withContext SearchResults(tracks = pipedTracks)
            }
        }

        // 4. Invidious public instances fallback
        for (instance in INVIDIOUS_INSTANCES) {
            val invTracks = runCatching {
                val url = "$instance/api/v1/search".toHttpUrl().newBuilder()
                    .addQueryParameter("q", query)
                    .addQueryParameter("type", "video")
                    .build()
                    .toString()
                invidiousApi.search(url).mapNotNull { item ->
                    val vid = item.videoId ?: return@mapNotNull null
                    val thumb = item.videoThumbnails.maxByOrNull { it.width }?.url
                    Track(
                        id = vid,
                        title = item.title,
                        artist = item.author.ifBlank { "Artista" },
                        durationSeconds = item.lengthSeconds,
                        thumbnailUrl = thumb
                    )
                }
            }.getOrNull()
            if (!invTracks.isNullOrEmpty()) {
                return@withContext SearchResults(tracks = invTracks)
            }
        }

        // 5. Offline/Demo fallback
        SearchResults(
            tracks = DemoCatalog.search(query),
            isFromFallback = true
        )
    }

    /**
     * Retorna uma lista ORDENADA de candidatos tocáveis:
     * ANDROID_VR -> IOS (InnerTube, sem Cookie/Auth) e, se ambos falharem, Piped/Invidious.
     * O primeiro item deve ser tocado e os demais servem de fallback automático.
     */
    suspend fun resolveAudioStreamCandidates(
        videoId: String,
        quality: AudioQuality
    ): Result<List<ResolvedStream>> = withContext(Dispatchers.IO) {
        // 1. Direct InnerTube player (fastest, no web session, correct per-client User-Agent)
        val directInnerTube = innerTubeClient.resolveStreamCandidates(videoId, quality)
        val innerTubeCandidates = directInnerTube.getOrNull().orEmpty()
        if (innerTubeCandidates.isNotEmpty()) {
            return@withContext Result.success(innerTubeCandidates)
        }

        val fallbackCandidates = mutableListOf<ResolvedStream>()

        // 2. Piped instances fallback
        for (instance in PIPED_INSTANCES) {
            val resolved = runCatching {
                val response = pipedApi.getStreams("$instance/streams/$videoId")
                selectPipedAudioStream(response.audioStreams, quality)
            }.getOrNull()
            if (!resolved.isNullOrBlank()) {
                fallbackCandidates += ResolvedStream(
                    url = resolved,
                    userAgent = DEFAULT_MOBILE_UA,
                    clientName = "PIPED",
                    codecLabel = "stream"
                )
                break
            }
        }

        // 3. Invidious instances fallback
        if (fallbackCandidates.isEmpty()) {
            for (instance in INVIDIOUS_INSTANCES) {
                val resolved = runCatching {
                    val response = invidiousApi.getVideo("$instance/api/v1/videos/$videoId")
                    selectInvidiousAudioStream(response.adaptiveFormats, quality)
                }.getOrNull()
                if (!resolved.isNullOrBlank()) {
                    fallbackCandidates += ResolvedStream(
                        url = resolved,
                        userAgent = DEFAULT_MOBILE_UA,
                        clientName = "INVIDIOUS",
                        codecLabel = "stream"
                    )
                    break
                }
            }
        }

        if (fallbackCandidates.isNotEmpty()) {
            Result.success(fallbackCandidates)
        } else {
            // Preserva a mensagem exata do InnerTube (HTTP/status) para o diagnóstico.
            directInnerTube
        }
    }

    /** Compatibilidade: primeiro candidato da lista ordenada. */
    suspend fun resolveAudioStream(videoId: String, quality: AudioQuality): Result<ResolvedStream> =
        resolveAudioStreamCandidates(videoId, quality).mapCatching { candidates ->
            candidates.firstOrNull() ?: error("Nenhum stream de áudio disponível para $videoId.")
        }

    private suspend fun searchViaYouTubeDataApi(query: String, apiKey: String): List<Track> {
        val searchResponse = youTubeApi.searchVideos(query = query, apiKey = apiKey)
        val ids = searchResponse.items.mapNotNull { it.id.videoId }.distinct()
        if (ids.isEmpty()) return emptyList()

        val details = runCatching {
            youTubeApi.getVideoDetails(ids = ids.joinToString(","), apiKey = apiKey).items
                .associateBy { it.id }
        }.getOrDefault(emptyMap())

        return searchResponse.items.mapNotNull { item ->
            val vid = item.id.videoId ?: return@mapNotNull null
            val detail = details[vid]
            val snippet = detail?.snippet ?: item.snippet
            val durationSec = detail?.contentDetails?.duration
                ?.let(::parseIso8601DurationSeconds) ?: 0L
            val thumb = snippet.thumbnails.high?.url
                ?: snippet.thumbnails.medium?.url
                ?: snippet.thumbnails.default?.url

            Track(
                id = vid,
                title = decodeHtmlEntities(snippet.title),
                artist = decodeHtmlEntities(snippet.channelTitle.removeSuffix(" - Topic")),
                durationSeconds = durationSec,
                thumbnailUrl = thumb
            )
        }
    }

    private fun selectPipedAudioStream(streams: List<PipedAudioStream>, quality: AudioQuality): String? {
        val valid = streams.filter { it.url.isNotBlank() && it.mimeType.startsWith("audio/", ignoreCase = true) }
        if (valid.isEmpty()) return null
        val maxBps = quality.maxBitrateKbps * 1000
        val underCap = valid.filter { it.bitrate <= maxBps }
        val chosen = if (underCap.isNotEmpty()) {
            underCap.maxByOrNull { it.bitrate }
        } else {
            valid.minByOrNull { it.bitrate }
        }
        return chosen?.url
    }

    private fun selectInvidiousAudioStream(formats: List<InvidiousAdaptiveFormat>, quality: AudioQuality): String? {
        val valid = formats.filter { it.url.isNotBlank() && it.type.startsWith("audio/", ignoreCase = true) }
        if (valid.isEmpty()) return null
        val maxBps = quality.maxBitrateKbps * 1000L
        val withBitrate = valid.map { it to (it.bitrate.toLongOrNull() ?: 0L) }
        val underCap = withBitrate.filter { it.second <= maxBps }
        val chosen = if (underCap.isNotEmpty()) {
            underCap.maxByOrNull { it.second }?.first
        } else {
            withBitrate.minByOrNull { it.second }?.first
        }
        return chosen?.url
    }

    companion object {
        private const val DEFAULT_MOBILE_UA =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Mobile Safari/537.36"

        val PIPED_INSTANCES = listOf(
            "https://pipedapi.kavin.rocks",
            "https://pipedapi.adminforge.de",
            "https://api.piped.private.coffee",
            "https://pipedapi.leptons.xyz"
        )

        val INVIDIOUS_INSTANCES = listOf(
            "https://inv.nadeko.net",
            "https://invidious.nerdvpn.de",
            "https://yt.artemislena.eu",
            "https://invidious.privacyredirect.com"
        )

        fun parseIso8601DurationSeconds(iso: String): Long {
            val match = Regex("PT(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+)S)?").matchEntire(iso.trim())
                ?: return 0L
            val h = match.groupValues[1].toLongOrNull() ?: 0L
            val m = match.groupValues[2].toLongOrNull() ?: 0L
            val s = match.groupValues[3].toLongOrNull() ?: 0L
            return h * 3600L + m * 60L + s
        }

        private fun decodeHtmlEntities(text: String): String {
            return text
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
        }
    }
}
