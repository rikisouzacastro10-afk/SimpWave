package com.simpwave.app.data.repository

import com.simpwave.app.data.local.LibraryDao
import com.simpwave.app.data.local.PlaylistEntity
import com.simpwave.app.data.local.PlaylistTrackCrossRef
import com.simpwave.app.data.local.RecentlyPlayedEntity
import com.simpwave.app.data.local.SearchHistoryEntity
import com.simpwave.app.data.local.SettingsStore
import com.simpwave.app.data.local.TrackEntity
import com.simpwave.app.data.remote.DemoCatalog
import com.simpwave.app.data.remote.GeminiPlaylistService
import com.simpwave.app.data.remote.GeneratedAiPlaylist
import com.simpwave.app.data.remote.InnerTubeClient
import com.simpwave.app.data.remote.LyricsClient
import com.simpwave.app.data.remote.ResolvedStream
import com.simpwave.app.data.remote.StreamAndSearchClient
import com.simpwave.app.model.HomeSection
import com.simpwave.app.model.LyricsResult
import com.simpwave.app.model.Playlist
import com.simpwave.app.model.SearchFilter
import com.simpwave.app.model.SearchResults
import com.simpwave.app.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Single source of truth coordinating InnerTube/Piped/Invidious/YouTube,
 * LRCLIB lyrics, Gemini AI playlists, offline downloads, and Room persistence.
 */
class MusicRepository(
    private val dao: LibraryDao,
    private val innerTube: InnerTubeClient,
    private val streamAndSearch: StreamAndSearchClient,
    private val lyricsClient: LyricsClient,
    private val geminiPlaylistService: GeminiPlaylistService,
    private val downloadManager: OfflineDownloadManager,
    private val settingsStore: SettingsStore
) {
    private data class CachedStream(val stream: ResolvedStream, val expiresAtMs: Long)

    private val streamCache = ConcurrentHashMap<String, CachedStream>()

    val downloadProgress: StateFlow<Map<String, Float>> = downloadManager.progress

    fun observeLikedTracks(): Flow<List<Track>> =
        dao.observeLikedTracks().map { entities -> entities.map { it.toDomain() } }

    fun observeLikedTrackIds(): Flow<Set<String>> =
        dao.observeLikedTrackIds().map { it.toSet() }

    fun observeDownloadedTracks(): Flow<List<Track>> =
        dao.observeDownloadedTracks().map { entities ->
            entities.map { it.toDomain() }.filter { track ->
                track.localFilePath?.let(::File)?.exists() == true
            }
        }

    fun observeRecentlyPlayed(): Flow<List<Track>> =
        dao.observeRecentlyPlayed().map { entities -> entities.map { it.toDomain() } }

    fun observePlaylists(): Flow<List<Playlist>> =
        dao.observePlaylistsWithTracks().map { rows ->
            rows.map { row ->
                val domainTracks = row.tracks.map { it.toDomain() }
                Playlist(
                    id = row.playlist.id,
                    name = row.playlist.name,
                    description = row.playlist.description,
                    thumbnailUrl = row.playlist.thumbnailUrl ?: domainTracks.firstOrNull()?.thumbnailUrl,
                    tracks = domainTracks,
                    trackCount = domainTracks.size,
                    createdAt = row.playlist.createdAt
                )
            }
        }

    fun observePlaylist(playlistId: String): Flow<Playlist?> =
        dao.observePlaylistWithTracks(playlistId).map { row ->
            row?.let {
                val domainTracks = it.tracks.map { entity -> entity.toDomain() }
                Playlist(
                    id = it.playlist.id,
                    name = it.playlist.name,
                    description = it.playlist.description,
                    thumbnailUrl = it.playlist.thumbnailUrl ?: domainTracks.firstOrNull()?.thumbnailUrl,
                    tracks = domainTracks,
                    trackCount = domainTracks.size,
                    createdAt = it.playlist.createdAt
                )
            }
        }

    fun observeSearchHistory(): Flow<List<String>> =
        dao.observeSearchHistory().map { list -> list.map { it.query } }

    suspend fun getDownloadedFilePath(trackId: String): String? {
        val entity = dao.getTrackById(trackId) ?: return null
        val path = entity.localFilePath ?: return null
        return path.takeIf { File(it).exists() }
    }

    suspend fun loadHomeFeed(): HomeFeedResult {
        val remote = innerTube.fetchHomeSections()
        val sections = remote.getOrNull().orEmpty()
        return if (sections.isNotEmpty()) {
            HomeFeedResult(sections = sections, isFallback = false)
        } else {
            HomeFeedResult(
                sections = DemoCatalog.homeSections(),
                isFallback = true,
                errorMessage = remote.exceptionOrNull()?.message
            )
        }
    }

    suspend fun search(query: String, filter: SearchFilter): SearchResults {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            dao.upsertSearchQuery(SearchHistoryEntity(query = trimmed))
        }
        return streamAndSearch.search(trimmed, filter)
    }

    suspend fun fetchUpNext(videoId: String): List<Track> {
        if (videoId.startsWith("demo_")) {
            return DemoCatalog.tracks.filterNot { it.id == videoId }
        }
        return innerTube.fetchUpNext(videoId).getOrDefault(emptyList())
    }

    suspend fun resolvePlayableStream(track: Track): Result<ResolvedStream> {
        track.streamUrl?.takeIf { it.isNotBlank() }?.let {
            return Result.success(
                ResolvedStream(
                    url = it,
                    userAgent = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/132.0.0.0 Mobile Safari/537.36"
                )
            )
        }

        val now = System.currentTimeMillis()
        streamCache[track.id]?.let { cached ->
            if (cached.expiresAtMs > now) {
                return Result.success(cached.stream)
            }
        }

        val quality = settingsStore.settings.value.audioQuality
        val resolved = streamAndSearch.resolveAudioStream(track.id, quality)
        resolved.onSuccess { stream ->
            streamCache[track.id] = CachedStream(
                stream = stream,
                expiresAtMs = now + STREAM_CACHE_TTL_MS
            )
        }
        return resolved
    }

    /** Remove a URL expirada/403 para forçar uma nova cascata de clientes InnerTube. */
    fun invalidateStreamCache(trackId: String) {
        streamCache.remove(trackId)
    }

    suspend fun downloadTrackForOffline(track: Track): Result<String> {
        val stream = resolvePlayableStream(track).getOrElse { return Result.failure(it) }
        return downloadManager.downloadTrack(track, stream.url)
    }

    suspend fun removeOfflineDownload(trackId: String) {
        downloadManager.removeDownload(trackId)
    }

    suspend fun fetchLyrics(track: Track): Result<LyricsResult?> {
        return lyricsClient.fetchLyrics(
            title = track.title,
            artist = track.artist,
            durationSeconds = track.durationSeconds
        )
    }

    suspend fun generateAiPlaylist(prompt: String): Result<GeneratedAiPlaylist> {
        return geminiPlaylistService.generatePlaylist(prompt)
    }

    suspend fun saveGeneratedPlaylist(generated: GeneratedAiPlaylist): String {
        val playlistId = createPlaylist(generated.name, generated.description)
        generated.tracks.forEach { track ->
            addTrackToPlaylist(playlistId, track)
        }
        return playlistId
    }

    suspend fun recordPlayed(track: Track) {
        val existing = dao.getTrackById(track.id)
        dao.upsertTrack(
            TrackEntity.fromDomain(
                track = track,
                isLiked = existing?.isLiked ?: track.isLiked,
                localFilePath = existing?.localFilePath ?: track.localFilePath,
                downloadedAt = existing?.downloadedAt
            )
        )
        dao.upsertRecentlyPlayed(RecentlyPlayedEntity(trackId = track.id))
    }

    suspend fun toggleLike(track: Track): Boolean {
        val existing = dao.getTrackById(track.id)
        val nextLiked = !(existing?.isLiked ?: track.isLiked)
        if (existing == null) {
            dao.upsertTrack(TrackEntity.fromDomain(track, isLiked = nextLiked))
        } else {
            dao.setLiked(track.id, nextLiked)
        }
        return nextLiked
    }

    suspend fun createPlaylist(name: String, description: String = ""): String {
        val id = "pl_${UUID.randomUUID()}"
        dao.upsertPlaylist(
            PlaylistEntity(
                id = id,
                name = name.trim(),
                description = description.trim()
            )
        )
        return id
    }

    suspend fun renamePlaylist(playlistId: String, newName: String) {
        if (newName.isNotBlank()) {
            dao.renamePlaylist(playlistId, newName.trim())
        }
    }

    suspend fun deletePlaylist(playlistId: String) {
        dao.deletePlaylist(playlistId)
    }

    suspend fun addTrackToPlaylist(playlistId: String, track: Track) {
        val existing = dao.getTrackById(track.id)
        dao.upsertTrack(
            TrackEntity.fromDomain(
                track = track,
                isLiked = existing?.isLiked ?: track.isLiked,
                localFilePath = existing?.localFilePath ?: track.localFilePath,
                downloadedAt = existing?.downloadedAt
            )
        )
        val pos = dao.countTracksInPlaylist(playlistId)
        dao.insertPlaylistTrack(
            PlaylistTrackCrossRef(
                playlistId = playlistId,
                trackId = track.id,
                position = pos
            )
        )
    }

    suspend fun removeTrackFromPlaylist(playlistId: String, trackId: String) {
        dao.removeTrackFromPlaylist(playlistId, trackId)
    }

    suspend fun deleteSearchHistoryItem(query: String) {
        dao.deleteSearchQuery(query)
    }

    suspend fun clearSearchHistory() {
        dao.clearSearchHistory()
    }

    data class HomeFeedResult(
        val sections: List<HomeSection>,
        val isFallback: Boolean,
        val errorMessage: String? = null
    )

    private companion object {
        const val STREAM_CACHE_TTL_MS = 45 * 60 * 1000L
    }
}
