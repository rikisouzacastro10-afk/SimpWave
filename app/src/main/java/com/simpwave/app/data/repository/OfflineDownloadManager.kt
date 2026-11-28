package com.simpwave.app.data.repository

import android.content.Context
import com.simpwave.app.data.local.LibraryDao
import com.simpwave.app.data.local.TrackEntity
import com.simpwave.app.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

/**
 * Downloads audio files directly into the app's internal storage (`filesDir/downloads`)
 * so saved tracks play 100% offline.
 */
class OfflineDownloadManager(
    private val context: Context,
    private val okHttpClient: OkHttpClient,
    private val dao: LibraryDao
) {
    private val _progress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val progress: StateFlow<Map<String, Float>> = _progress.asStateFlow()

    private val downloadsDir: File by lazy {
        File(context.filesDir, "downloads").apply { mkdirs() }
    }

    suspend fun downloadTrack(track: Track, streamUrl: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val safeId = track.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val targetFile = File(downloadsDir, "$safeId.m4a")
            val tempFile = File(downloadsDir, "$safeId.tmp")

            _progress.update { it + (track.id to 0.01f) }

            val request = Request.Builder()
                .url(streamUrl)
                .header("User-Agent", "SimpWave/1.0.0 (Android Offline Downloader)")
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Falha no download HTTP ${response.code}")
                }
                val body = response.body ?: error("Corpo de resposta vazio")
                val totalBytes = body.contentLength()

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var copied = 0L
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            copied += read
                            if (totalBytes > 0L) {
                                val pct = (copied.toFloat() / totalBytes.toFloat()).coerceIn(0.01f, 0.99f)
                                _progress.update { it + (track.id to pct) }
                            }
                        }
                        output.flush()
                    }
                }
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            val existing = dao.getTrackById(track.id)
            dao.upsertTrack(
                TrackEntity.fromDomain(
                    track = track,
                    isLiked = existing?.isLiked ?: track.isLiked,
                    localFilePath = targetFile.absolutePath,
                    downloadedAt = System.currentTimeMillis()
                )
            )
            dao.markDownloaded(track.id, targetFile.absolutePath)

            _progress.update { it - track.id }
            targetFile.absolutePath
        }.onFailure {
            _progress.update { it - track.id }
        }
    }

    suspend fun removeDownload(trackId: String) = withContext(Dispatchers.IO) {
        val existing = dao.getTrackById(trackId)
        existing?.localFilePath?.let { path ->
            runCatching { File(path).delete() }
        }
        dao.clearDownload(trackId)
    }
}
