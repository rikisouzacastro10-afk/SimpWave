package com.simpwave.app.data.remote

import com.simpwave.app.model.AudioQuality
import com.simpwave.app.model.HomeSection
import com.simpwave.app.model.Playlist
import com.simpwave.app.model.SearchResults
import com.simpwave.app.model.Track
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

/**
 * Pure Kotlin JSON parser for YouTube Music InnerTube responses.
 * Uses defensive traversal so partial or evolving YouTube schemas never crash the app.
 */
object InnerTubeParser {

    fun parseHomeSections(root: JsonObject): List<HomeSection> {
        val sectionContents = root
            .obj("contents")
            ?.obj("singleColumnBrowseResultsRenderer")
            ?.arr("tabs")
            ?.firstOrNull()
            ?.asObj()
            ?.obj("tabRenderer")
            ?.obj("content")
            ?.obj("sectionListRenderer")
            ?.arr("contents")
            ?: return emptyList()

        return sectionContents.mapIndexedNotNull { index, item ->
            val obj = item.asObj() ?: return@mapIndexedNotNull null
            val carousel = obj.obj("musicCarouselShelfRenderer")
            if (carousel != null) {
                parseCarouselSection(index, carousel)
            } else {
                val shelf = obj.obj("musicShelfRenderer")
                shelf?.let { parseMusicShelfSection(index, it) }
            }
        }.filter { it.tracks.isNotEmpty() || it.playlists.isNotEmpty() }
    }

    private fun parseCarouselSection(index: Int, carousel: JsonObject): HomeSection? {
        val header = carousel.obj("header")?.obj("musicCarouselShelfBasicHeaderRenderer")
        val title = header?.obj("title")?.runsText() ?: return null
        val subtitle = header.obj("strapline")?.runsText()

        val tracks = mutableListOf<Track>()
        val playlists = mutableListOf<Playlist>()

        carousel.arr("contents")?.forEach { entry ->
            val entryObj = entry.asObj() ?: return@forEach
            entryObj.obj("musicResponsiveListItemRenderer")?.let { listItem ->
                parseResponsiveListItemTrack(listItem)?.let(tracks::add)
            }
            entryObj.obj("musicTwoRowItemRenderer")?.let { twoRow ->
                val parsedTrack = parseTwoRowAsTrack(twoRow)
                if (parsedTrack != null) {
                    tracks.add(parsedTrack)
                } else {
                    parseTwoRowAsPlaylist(twoRow)?.let(playlists::add)
                }
            }
        }

        return HomeSection(
            id = "home_carousel_$index",
            title = title,
            subtitle = subtitle,
            tracks = tracks,
            playlists = playlists
        )
    }

    private fun parseMusicShelfSection(index: Int, shelf: JsonObject): HomeSection? {
        val title = shelf.obj("title")?.runsText() ?: "Recomendações"
        val tracks = shelf.arr("contents")
            ?.mapNotNull { it.asObj()?.obj("musicResponsiveListItemRenderer") }
            ?.mapNotNull(::parseResponsiveListItemTrack)
            .orEmpty()

        return if (tracks.isEmpty()) null else HomeSection(
            id = "home_shelf_$index",
            title = title,
            tracks = tracks
        )
    }

    fun parseSearchResults(root: JsonObject): SearchResults {
        val contentsRoot = root.obj("contents")
        val sectionList = contentsRoot
            ?.obj("tabbedSearchResultsRenderer")
            ?.arr("tabs")
            ?.firstOrNull()
            ?.asObj()
            ?.obj("tabRenderer")
            ?.obj("content")
            ?.obj("sectionListRenderer")
            ?: contentsRoot?.obj("sectionListRenderer")
            ?: return SearchResults()

        val tracks = mutableListOf<Track>()
        val playlists = mutableListOf<Playlist>()

        sectionList.arr("contents")?.forEach { section ->
            val sectionObj = section.asObj() ?: return@forEach

            sectionObj.obj("musicCardShelfRenderer")?.let { card ->
                val videoId = card.obj("onTap")
                    ?.obj("watchEndpoint")
                    ?.str("videoId")
                    ?: card.obj("title")
                        ?.arr("runs")
                        ?.firstOrNull()
                        ?.asObj()
                        ?.obj("navigationEndpoint")
                        ?.obj("watchEndpoint")
                        ?.str("videoId")

                val title = card.obj("title")?.runsText()
                val subtitle = card.obj("subtitle")?.runsText()
                val thumb = card.obj("thumbnail")?.obj("musicThumbnailRenderer")?.bestThumbnailUrl()
                if (!videoId.isNullOrBlank() && !title.isNullOrBlank()) {
                    tracks.add(
                        Track(
                            id = videoId,
                            title = title,
                            artist = subtitle?.substringBefore("•")?.trim().orEmpty()
                                .ifBlank { "Artista desconhecido" },
                            thumbnailUrl = thumb
                        )
                    )
                }
            }

            sectionObj.obj("musicShelfRenderer")?.arr("contents")?.forEach { item ->
                val listItem = item.asObj()?.obj("musicResponsiveListItemRenderer") ?: return@forEach
                val track = parseResponsiveListItemTrack(listItem)
                if (track != null) {
                    tracks.add(track)
                } else {
                    parseResponsiveListItemPlaylist(listItem)?.let(playlists::add)
                }
            }
        }

        return SearchResults(
            tracks = tracks.distinctBy { it.id },
            playlists = playlists.distinctBy { it.id }
        )
    }

    fun parseUpNextTracks(root: JsonObject): List<Track> {
        val tabs = root.obj("contents")
            ?.obj("singleColumnMusicWatchNextResultsRenderer")
            ?.obj("tabbedRenderer")
            ?.obj("watchNextTabbedResultsRenderer")
            ?.arr("tabs")
            ?: return emptyList()

        val panelContents = tabs.firstOrNull()
            ?.asObj()
            ?.obj("tabRenderer")
            ?.obj("content")
            ?.obj("musicQueueRenderer")
            ?.obj("content")
            ?.obj("playlistPanelRenderer")
            ?.arr("contents")
            ?: return emptyList()

        return panelContents.mapNotNull { entry ->
            val renderer = entry.asObj()?.obj("playlistPanelVideoRenderer") ?: return@mapNotNull null
            val videoId = renderer.str("videoId") ?: return@mapNotNull null
            val title = renderer.obj("title")?.runsText() ?: return@mapNotNull null
            val longByline = renderer.obj("longBylineText")?.runsText()
                ?: renderer.obj("shortBylineText")?.runsText()
                ?: "Artista"
            val artist = longByline.split("•").firstOrNull()?.trim().orEmpty().ifBlank { "Artista" }
            val duration = parseDurationSeconds(renderer.obj("lengthText")?.runsText())
            val thumb = renderer.obj("thumbnail")?.bestThumbnailUrlFromList()

            Track(
                id = videoId,
                title = title,
                artist = artist,
                durationSeconds = duration,
                thumbnailUrl = thumb
            )
        }
    }

    /**
     * Metadados do melhor stream de áudio escolhido (usado no diagnóstico do player).
     */
    data class AudioStreamCandidate(
        val url: String,
        val mimeType: String,
        val bitrate: Long,
        val itag: Int?
    ) {
        val codecLabel: String
            get() = when {
                mimeType.startsWith("audio/mp4", ignoreCase = true) -> "m4a"
                mimeType.startsWith("audio/webm", ignoreCase = true) -> "opus"
                else -> mimeType.substringAfter('/', "audio").substringBefore(';').trim()
            }
    }

    /**
     * Seleciona o stream `audio/mp4` (m4a) ou `audio/webm` (opus) de MAIOR bitrate que
     * possua `url` direta. Formatos com `signatureCipher`/`cipher` são descartados: exigiriam
     * descrambling e são a causa de streams presos em "Carregando áudio...".
     */
    fun selectBestAudioCandidate(playerRoot: JsonObject): AudioStreamCandidate? =
        audioCandidates(playerRoot).maxWithOrNull(AUDIO_BITRATE_ORDER)

    /**
     * Compatibilidade com o seletor antigo: respeita o teto de bitrate do usuário
     * (menor que o teto quando possível, maior disponível caso contrário).
     */
    fun selectBestAudioStream(playerRoot: JsonObject, quality: AudioQuality): String? {
        val all = audioCandidates(playerRoot)
        if (all.isEmpty()) return null
        val cap = quality.maxBitrateKbps * 1000L
        val underCap = all.filter { it.bitrate in 1..cap }
        val pool = if (underCap.isNotEmpty()) underCap else all
        return pool.maxWithOrNull(AUDIO_BITRATE_ORDER)?.url
    }

    private fun audioCandidates(playerRoot: JsonObject): List<AudioStreamCandidate> {
        val streamingData = playerRoot.obj("streamingData") ?: return emptyList()
        val adaptive = streamingData.arr("adaptiveFormats")
            ?.mapNotNull { it.asObj() }
            .orEmpty()
        val muxed = streamingData.arr("formats")
            ?.mapNotNull { it.asObj() }
            .orEmpty()

        return (adaptive + muxed).mapNotNull { fmt ->
            val mime = fmt.str("mimeType").orEmpty()
            val lower = mime.lowercase()
            val isSupported = lower.startsWith("audio/mp4") || lower.startsWith("audio/webm")
            if (!isSupported) return@mapNotNull null
            // Somente URL direta: cipher/signatureCipher não toca sem descrambling.
            if (fmt.str("signatureCipher") != null || fmt.str("cipher") != null) return@mapNotNull null
            val url = fmt.str("url")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            AudioStreamCandidate(
                url = unescapeUrl(url),
                mimeType = mime,
                bitrate = fmt.lng("bitrate") ?: 0L,
                itag = fmt["itag"]?.jsonPrimitive?.intOrNull
            )
        }
    }

    private val AUDIO_BITRATE_ORDER = compareBy<AudioStreamCandidate> { it.bitrate }
        .thenBy { if (it.mimeType.startsWith("audio/mp4", ignoreCase = true)) 1 else 0 }

    private fun unescapeUrl(url: String): String =
        url.replace("&amp;", "&").replace("\\u0026", "&")

    private fun parseResponsiveListItemTrack(item: JsonObject): Track? {
        val videoId = item.obj("playlistItemData")?.str("videoId")
            ?: item.obj("overlay")
                ?.obj("musicItemThumbnailOverlayRenderer")
                ?.obj("content")
                ?.obj("musicPlayButtonRenderer")
                ?.obj("playNavigationEndpoint")
                ?.obj("watchEndpoint")
                ?.str("videoId")
            ?: item.obj("navigationEndpoint")?.obj("watchEndpoint")?.str("videoId")
            ?: return null

        val flexColumns = item.arr("flexColumns").orEmpty()
        val title = flexColumns.getOrNull(0)?.asObj()
            ?.obj("musicResponsiveListItemFlexColumnRenderer")
            ?.obj("text")
            ?.runsText()
            ?: return null

        val secondaryRuns = flexColumns.getOrNull(1)?.asObj()
            ?.obj("musicResponsiveListItemFlexColumnRenderer")
            ?.obj("text")
            ?.arr("runs")
            .orEmpty()

        val parts = secondaryRuns
            .mapNotNull { it.asObj()?.str("text")?.trim() }
            .filter { it.isNotEmpty() && it != "•" && it != "·" }

        val cleanedMeta = parts.filterNot {
            it.equals("Música", ignoreCase = true) ||
                it.equals("Song", ignoreCase = true) ||
                it.equals("Vídeo", ignoreCase = true) ||
                it.equals("Video", ignoreCase = true)
        }

        val durationPart = cleanedMeta.lastOrNull { isDurationText(it) }
        val durationSeconds = parseDurationSeconds(durationPart)
        val nonDurationMeta = cleanedMeta.filterNot { isDurationText(it) || looksLikeViewCount(it) }

        val artist = nonDurationMeta.firstOrNull().orEmpty().ifBlank { "Artista desconhecido" }
        val album = nonDurationMeta.getOrNull(1)
        val thumb = item.obj("thumbnail")?.obj("musicThumbnailRenderer")?.bestThumbnailUrl()

        return Track(
            id = videoId,
            title = title,
            artist = artist,
            album = album,
            durationSeconds = durationSeconds,
            thumbnailUrl = thumb
        )
    }

    private fun parseResponsiveListItemPlaylist(item: JsonObject): Playlist? {
        val browseId = item.obj("navigationEndpoint")
            ?.obj("browseEndpoint")
            ?.str("browseId")
            ?: return null
        if (!browseId.startsWith("VL") && !browseId.startsWith("MPRE")) return null

        val flexColumns = item.arr("flexColumns").orEmpty()
        val name = flexColumns.getOrNull(0)?.asObj()
            ?.obj("musicResponsiveListItemFlexColumnRenderer")
            ?.obj("text")
            ?.runsText()
            ?: return null

        val description = flexColumns.getOrNull(1)?.asObj()
            ?.obj("musicResponsiveListItemFlexColumnRenderer")
            ?.obj("text")
            ?.runsText()
            .orEmpty()

        val thumb = item.obj("thumbnail")?.obj("musicThumbnailRenderer")?.bestThumbnailUrl()

        return Playlist(
            id = browseId,
            name = name,
            description = description,
            thumbnailUrl = thumb,
            isRemote = true
        )
    }

    private fun parseTwoRowAsTrack(item: JsonObject): Track? {
        val videoId = item.obj("navigationEndpoint")
            ?.obj("watchEndpoint")
            ?.str("videoId")
            ?: return null

        val title = item.obj("title")?.runsText() ?: return null
        val subtitle = item.obj("subtitle")?.runsText().orEmpty()
        val artist = subtitle.split("•").firstOrNull()?.trim().orEmpty().ifBlank { "Artista" }
        val thumb = item.obj("thumbnailRenderer")
            ?.obj("musicThumbnailRenderer")
            ?.bestThumbnailUrl()

        return Track(
            id = videoId,
            title = title,
            artist = artist,
            thumbnailUrl = thumb
        )
    }

    private fun parseTwoRowAsPlaylist(item: JsonObject): Playlist? {
        val browseId = item.obj("navigationEndpoint")
            ?.obj("browseEndpoint")
            ?.str("browseId")
            ?: return null

        val title = item.obj("title")?.runsText() ?: return null
        val subtitle = item.obj("subtitle")?.runsText().orEmpty()
        val thumb = item.obj("thumbnailRenderer")
            ?.obj("musicThumbnailRenderer")
            ?.bestThumbnailUrl()

        return Playlist(
            id = browseId,
            name = title,
            description = subtitle,
            thumbnailUrl = thumb,
            isRemote = true
        )
    }

    fun parseDurationSeconds(raw: String?): Long {
        if (raw.isNullOrBlank()) return 0L
        val parts = raw.trim().split(":").mapNotNull { it.toLongOrNull() }
        return when (parts.size) {
            2 -> parts[0] * 60L + parts[1]
            3 -> parts[0] * 3600L + parts[1] * 60L + parts[2]
            else -> 0L
        }
    }

    private fun isDurationText(text: String): Boolean {
        return Regex("^\\d{1,2}:\\d{2}(:\\d{2})?$").matches(text.trim())
    }

    private fun looksLikeViewCount(text: String): Boolean {
        val lower = text.lowercase()
        return lower.contains("visualiza") ||
            lower.contains("plays") ||
            lower.contains("views") ||
            lower.contains("reproduções")
    }

    // --- Safe JsonElement extensions ---
    private fun JsonElement.asObj(): JsonObject? = this as? JsonObject
    private fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject
    private fun JsonObject.arr(key: String): JsonArray? = this[key] as? JsonArray
    private fun JsonObject.str(key: String): String? =
        (this[key] as? kotlinx.serialization.json.JsonPrimitive)?.takeIf { it.isString }?.content

    private fun JsonObject.lng(key: String): Long? =
        this[key]?.jsonPrimitive?.longOrNull

    private fun JsonObject.runsText(): String? {
        val runs = this["runs"]?.jsonArray ?: return str("simpleText")
        val text = runs.mapNotNull { it.asObj()?.str("text") }.joinToString("")
        return text.ifBlank { null }
    }

    private fun JsonObject.bestThumbnailUrl(): String? {
        val list = obj("thumbnail")?.arr("thumbnails") ?: return null
        return list.mapNotNull { it.asObj() }
            .maxByOrNull { it["width"]?.jsonPrimitive?.intOrNull ?: 0 }
            ?.str("url")
            ?.let(::upgradeThumbnailResolution)
    }

    private fun JsonObject.bestThumbnailUrlFromList(): String? {
        val list = arr("thumbnails") ?: return null
        return list.mapNotNull { it.asObj() }
            .maxByOrNull { it["width"]?.jsonPrimitive?.intOrNull ?: 0 }
            ?.str("url")
            ?.let(::upgradeThumbnailResolution)
    }

    private fun upgradeThumbnailResolution(url: String): String {
        return url.replace(Regex("=w\\d+-h\\d+"), "=w544-h544")
    }
}
