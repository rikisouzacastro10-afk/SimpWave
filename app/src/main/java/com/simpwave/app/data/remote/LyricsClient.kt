package com.simpwave.app.data.remote

import com.simpwave.app.model.LyricLine
import com.simpwave.app.model.LyricsResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Retrofit-backed LRCLIB client for synced (.lrc) and plain lyrics.
 */
class LyricsClient(private val api: LrcLibApi) {

    suspend fun fetchLyrics(
        title: String,
        artist: String,
        durationSeconds: Long
    ): Result<LyricsResult?> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanTitle = cleanTrackTitle(title)
            val cleanArtist = artist.substringBefore(",").substringBefore("•").trim()

            val directEntry = runCatching {
                api.getLyrics(
                    trackName = cleanTitle,
                    artistName = cleanArtist,
                    durationSeconds = durationSeconds.takeIf { it > 0L }
                )
            }.getOrNull()

            val chosen = directEntry ?: runCatching {
                val entries = api.searchLyrics("$cleanArtist $cleanTitle")
                entries.firstOrNull { !it.syncedLyrics.isNullOrBlank() }
                    ?: entries.firstOrNull { !it.plainLyrics.isNullOrBlank() }
            }.getOrNull()

            chosen?.toResult()
        }
    }

    private fun LrcLibEntry.toResult(): LyricsResult? {
        val synced = syncedLyrics
        if (!synced.isNullOrBlank()) {
            val parsed = parseLrc(synced)
            if (parsed.isNotEmpty()) {
                return LyricsResult(
                    trackName = trackName,
                    artistName = artistName,
                    lines = parsed,
                    isSynced = true
                )
            }
        }
        val plain = plainLyrics
        if (!plain.isNullOrBlank()) {
            val lines = plain.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { LyricLine(timestampMs = null, text = it) }
            if (lines.isNotEmpty()) {
                return LyricsResult(
                    trackName = trackName,
                    artistName = artistName,
                    lines = lines,
                    isSynced = false
                )
            }
        }
        return null
    }

    companion object {
        private val LRC_TAG_REGEX = Regex("\\[(\\d{1,2}):(\\d{2})(?:[.:](\\d{1,3}))?]")

        fun parseLrc(raw: String): List<LyricLine> {
            val result = mutableListOf<LyricLine>()
            raw.lines().forEach { line ->
                val matches = LRC_TAG_REGEX.findAll(line).toList()
                if (matches.isEmpty()) return@forEach
                val text = line.replace(LRC_TAG_REGEX, "").trim()
                if (text.isEmpty()) return@forEach

                matches.forEach { match ->
                    val minutes = match.groupValues[1].toLongOrNull() ?: 0L
                    val seconds = match.groupValues[2].toLongOrNull() ?: 0L
                    val fracRaw = match.groupValues[3]
                    val millis = when (fracRaw.length) {
                        0 -> 0L
                        1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
                        2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
                        else -> fracRaw.take(3).toLongOrNull() ?: 0L
                    }
                    val totalMs = minutes * 60_000L + seconds * 1_000L + millis
                    result.add(LyricLine(timestampMs = totalMs, text = text))
                }
            }
            return result.sortedBy { it.timestampMs ?: Long.MAX_VALUE }
        }

        private fun cleanTrackTitle(title: String): String {
            return title
                .replace(Regex("\\s*\\((Official|Lyric|Audio|Video|Visualizer).*?\\)", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\s*\\[.*?]"), "")
                .trim()
        }
    }
}
