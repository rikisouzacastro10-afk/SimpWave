package com.simpwave.app.player

import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.simpwave.app.MainActivity
import com.simpwave.app.R
import com.simpwave.app.SimpWaveApplication
import com.simpwave.app.data.remote.LoginRequiredException
import com.simpwave.app.model.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.File
import java.io.IOException

class LoginRequiredIOException(message: String, cause: Throwable? = null) : IOException(message, cause)

/**
 * Background Media3 MediaSessionService.
 *
 * - Publica notificação de mídia em primeiro plano (MediaSessionService + mediaPlayback)
 *   com metadados/controles da tela de bloqueio herdados do MediaItem (título, artista, capa).
 * - `setWakeMode(C.WAKE_MODE_NETWORK)` mantém WakeLock + WifiLock enquanto o áudio toca,
 *   evitando cortes quando a tela é apagada/bloqueada.
 * - DefaultHttpDataSource com allowCrossProtocolRedirects e User-Agent por item para não
 *   tomar HTTP 403 em googlevideo.com.
 */
@OptIn(UnstableApi::class)
class SimpWavePlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private lateinit var player: ExoPlayer
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()

        val appContainer = (application as SimpWaveApplication).container
        val repository = appContainer.musicRepository
        val settingsStore = appContainer.settingsStore
        val audioEffectsManager = appContainer.audioEffectsManager

        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(30_000)
            // ORDEM DE FALLBACK: ANDROID_VR (1º) -> IOS (2º). O User-Agent exato
            // da tentativa vem em stream.userAgent (ResolvingDataSource) e SEMPRE
            // sobrescreve este default, pois googlevideo.com valida a assinatura.
            .setUserAgent(
                "com.google.android.apps.youtube.vr.oculus/1.60.19 " +
                    "(Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip"
            )

        val upstreamFactory = DefaultDataSource.Factory(this, httpDataSourceFactory)

        val resolvingFactory = ResolvingDataSource.Factory(upstreamFactory) { dataSpec: DataSpec ->
            val uriString = dataSpec.uri.toString()
            if (uriString.startsWith(RESOLVE_SCHEME_PREFIX)) {
                val trackId = dataSpec.uri.lastPathSegment
                    ?: throw IOException("ID de faixa ausente para resolução de stream.")

                runBlocking(Dispatchers.IO) {
                    val localPath = repository.getDownloadedFilePath(trackId)
                    if (localPath != null && File(localPath).exists()) {
                        dataSpec.buildUpon()
                            .setUri(Uri.fromFile(File(localPath)))
                            .build()
                    } else {
                        val stream = repository.resolvePlayableStream(
                            Track(id = trackId, title = "", artist = "")
                        ).getOrElse { err ->
                            if (err is LoginRequiredException) {
                                throw LoginRequiredIOException(err.message ?: "Login Google necessário", err)
                            }
                            throw IOException("Não foi possível resolver áudio: ${err.message}", err)
                        }

                        val mergedHeaders = HashMap<String, String>(dataSpec.httpRequestHeaders).apply {
                            putAll(stream.headers)
                            put("User-Agent", stream.userAgent)
                        }
                        dataSpec.buildUpon()
                            .setUri(Uri.parse(stream.url))
                            .setHttpRequestHeaders(mergedHeaders)
                            .build()
                    }
                }
            } else {
                dataSpec
            }
        }

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(resolvingFactory))
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            // WAKE_MODE_NETWORK = WakeLock de CPU + WifiLock durante a reprodução.
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                if (audioSessionId != C.AUDIO_SESSION_ID_UNSET) {
                    audioEffectsManager.attachToAudioSession(audioSessionId)
                }
            }
        })

        if (player.audioSessionId != C.AUDIO_SESSION_ID_UNSET) {
            audioEffectsManager.attachToAudioSession(player.audioSessionId)
        }

        serviceScope.launch {
            settingsStore.settings.collectLatest { settings ->
                player.skipSilenceEnabled = settings.skipSilence
            }
        }

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val sessionActivityPendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivityPendingIntent)
            .build()

        setMediaNotificationProvider(
            DefaultMediaNotificationProvider.Builder(this)
                .setNotificationId(NOTIFICATION_ID)
                .setChannelId(CHANNEL_ID)
                .setChannelName(R.string.playback_notification_channel_name)
                .build()
                .apply {
                    setSmallIcon(R.drawable.ic_music_wave)
                }
        )
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val currentPlayer = mediaSession?.player
        if (currentPlayer == null || !currentPlayer.playWhenReady || currentPlayer.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        (application as SimpWaveApplication).container.audioEffectsManager.release()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }

    companion object {
        const val RESOLVE_SCHEME_PREFIX = "simpwave://resolve/"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "simpwave_playback_channel"
    }
}
