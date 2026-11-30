package com.simpwave.app.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.simpwave.app.data.remote.LoginRequiredException
import com.simpwave.app.data.repository.MusicRepository
import com.simpwave.app.model.PlaybackState
import com.simpwave.app.model.RepeatMode
import com.simpwave.app.model.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

/**
 * Connects the UI & ThemeEngine to SimpWavePlaybackService via Media3 MediaController.
 */
class PlaybackController(
    private val context: Context,
    private val repository: MusicRepository,
    private val audioEffectsManager: AudioEffectsManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private var controller: MediaController? = null
    private var positionTickerJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var volumeFadeJob: Job? = null
    private var loadWatchdogJob: Job? = null

    private val trackLookup: MutableMap<String, Track> = mutableMapOf()

    init {
        connectController()
        observeActiveStream()
    }

    /** Mantém o selo de diagnóstico sincronizado com o stream realmente aberto pelo player. */
    private fun observeActiveStream() {
        scope.launch {
            repository.activeStream.collect { info ->
                if (info == null) return@collect
                val currentId = _state.value.currentTrack?.id
                if (currentId == null || currentId == info.trackId) {
                    _state.update {
                        it.copy(
                            streamClientLabel = info.clientName,
                            streamBitrateKbps = info.bitrateKbps,
                            streamMimeLabel = info.codecLabel
                        )
                    }
                }
            }
        }
    }

    private fun connectController() {
        scope.launch {
            val sessionToken = SessionToken(
                context,
                ComponentName(context, SimpWavePlaybackService::class.java)
            )
            val built = runCatching {
                MediaController.Builder(context, sessionToken).buildAsync().await()
            }.getOrNull() ?: return@launch

            controller = built
            built.addListener(playerListener)
            syncStateFromPlayer(built)
            startPositionTicker()
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            syncStateFromPlayer(player)
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val trackId = mediaItem?.mediaId ?: return
            val track = trackLookup[trackId] ?: mediaItem.toTrackFallback()
            scope.launch {
                repository.recordPlayed(track)
            }
            if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                repository.resetStreamCursor(trackId)
                fadeVolume(from = 0f, to = 1f, durationMs = crossfadeMs())
                armLoadWatchdog(trackId)
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            loadWatchdogJob?.cancel()
            val rootCauseMsg = generateSequence<Throwable>(error) { it.cause }
                .mapNotNull { it.message }
                .joinToString(" | ")
                .ifBlank { error.errorCodeName }
            val needsLogin = generateSequence<Throwable>(error) { it.cause }
                .any { it is LoginRequiredIOException } ||
                rootCauseMsg.contains("LOGIN_REQUIRED", ignoreCase = true) ||
                rootCauseMsg.contains("Sign in", ignoreCase = true) ||
                rootCauseMsg.contains("solicitou login", ignoreCase = true)

            val failedTrack = _state.value.currentTrack

            // Fallback automático: ANDROID_VR falhou (403/fonte) -> tenta o IOS em cache
            // com o User-Agent do iOS antes de exibir qualquer erro ao usuário.
            if (!needsLogin && failedTrack != null) {
                val fallback = repository.advanceStreamCandidate(failedTrack.id)
                if (fallback != null) {
                    _state.update {
                        it.copy(
                            isBuffering = true,
                            isResolvingStream = true,
                            errorMessage = null,
                            lastErrorDetail = null,
                            streamClientLabel = fallback.clientName.ifBlank { "IOS" },
                            streamBitrateKbps = fallback.bitrateKbps,
                            streamMimeLabel = fallback.codecLabel
                        )
                    }
                    scope.launch {
                        delay(250L)
                        controller?.let { player ->
                            // Reabre o simpwave://resolve/<id>: o ResolvingDataSource pega
                            // o próximo candidato (IOS) e aplica o UA do iOS.
                            player.prepare()
                            player.playWhenReady = true
                            player.play()
                        }
                        armLoadWatchdog(failedTrack.id)
                    }
                    return
                }
            }

            _state.update {
                val detail = if (needsLogin) {
                    "YouTube solicitou login na conta Google para liberar este áudio."
                } else {
                    "Falha na reprodução (${error.errorCodeName}): $rootCauseMsg"
                }
                it.copy(
                    isBuffering = false,
                    isResolvingStream = false,
                    requiresGoogleLogin = needsLogin,
                    errorMessage = detail,
                    lastErrorDetail = detail
                )
            }
        }
    }

    private fun syncStateFromPlayer(player: Player) {
        val mediaItems = (0 until player.mediaItemCount).map { idx ->
            val item = player.getMediaItemAt(idx)
            trackLookup[item.mediaId] ?: item.toTrackFallback()
        }
        val currentIdx = player.currentMediaItemIndex.takeIf { it in mediaItems.indices } ?: -1
        val currentTrack = mediaItems.getOrNull(currentIdx)

        val mappedRepeat = when (player.repeatMode) {
            Player.REPEAT_MODE_ALL -> RepeatMode.ALL
            Player.REPEAT_MODE_ONE -> RepeatMode.ONE
            else -> RepeatMode.OFF
        }

        if (player.isPlaying) {
            loadWatchdogJob?.cancel()
        }

        _state.update { prev ->
            prev.copy(
                currentTrack = currentTrack,
                queue = mediaItems,
                currentIndex = currentIdx,
                isPlaying = player.isPlaying,
                isBuffering = player.playbackState == Player.STATE_BUFFERING,
                // Só limpa "Resolvendo stream..." quando o áudio realmente começa;
                // o finally de playTrack e o watchdog garantem que nunca fica preso.
                isResolvingStream = if (player.isPlaying) false else prev.isResolvingStream,
                positionMs = player.currentPosition.coerceAtLeast(0L),
                durationMs = player.duration.takeIf { it > 0 }
                    ?: ((currentTrack?.durationSeconds ?: 0L) * 1000L),
                shuffleEnabled = player.shuffleModeEnabled,
                repeatMode = mappedRepeat,
                requiresGoogleLogin = if (player.isPlaying) false else prev.requiresGoogleLogin,
                // Áudio voltou a tocar: limpa o selo de erro antigo.
                errorMessage = if (player.isPlaying) null else prev.errorMessage,
                lastErrorDetail = if (player.isPlaying) null else prev.lastErrorDetail
            )
        }
    }

    private fun crossfadeMs(): Long =
        audioEffectsManager.fxState.value.crossfadeSeconds * 1_000L

    /**
     * Crossfade nativo sobre o Media3: rampa de volume antes/depois da troca de faixa.
     */
    private fun fadeVolume(from: Float, to: Float, durationMs: Long) {
        if (durationMs <= 0L) {
            controller?.volume = to
            return
        }
        volumeFadeJob?.cancel()
        volumeFadeJob = scope.launch {
            val player = controller ?: return@launch
            val steps = (durationMs / 40L).coerceIn(2L, 80L)
            player.volume = from
            for (i in 1..steps) {
                player.volume = from + (to - from) * (i.toFloat() / steps.toFloat())
                delay(40L)
            }
            player.volume = to
        }
    }

    private fun transitionWithCrossfade(action: () -> Unit) {
        val player = controller
        val halfFade = crossfadeMs() / 2L
        if (player == null || halfFade < 100L) {
            action()
            return
        }
        volumeFadeJob?.cancel()
        volumeFadeJob = scope.launch {
            val startVolume = player.volume
            val steps = (halfFade / 40L).coerceIn(2L, 60L)
            for (i in 1..steps) {
                player.volume = startVolume * (1f - i.toFloat() / steps.toFloat())
                delay(40L)
            }
            player.volume = 0f
            action()
            for (i in 1..steps) {
                player.volume = i.toFloat() / steps.toFloat()
                delay(40L)
            }
            player.volume = 1f
        }
    }

    /**
     * Watchdog: nunca deixa o player preso em "Carregando áudio..." para sempre.
     */
    private fun armLoadWatchdog(trackId: String) {
        loadWatchdogJob?.cancel()
        loadWatchdogJob = scope.launch {
            delay(25_000L)
            val pb = _state.value
            if (pb.currentTrack?.id == trackId && !pb.isPlaying &&
                (pb.isResolvingStream || pb.isBuffering)
            ) {
                _state.update {
                    val message =
                        "Tempo esgotado ao carregar o áudio. Verifique a conexão e tente novamente."
                    it.copy(
                        isResolvingStream = false,
                        isBuffering = false,
                        errorMessage = message,
                        lastErrorDetail = message
                    )
                }
                runCatching { controller?.pause() }
            }
        }
    }

    private fun startPositionTicker() {
        positionTickerJob?.cancel()
        positionTickerJob = scope.launch {
            while (isActive) {
                controller?.let { player ->
                    if (player.isPlaying) {
                        _state.update {
                            it.copy(
                                positionMs = player.currentPosition.coerceAtLeast(0L),
                                durationMs = player.duration.takeIf { d -> d > 0 } ?: it.durationMs
                            )
                        }
                    }
                }
                delay(200L)
            }
        }
    }

    fun playTrack(track: Track, queue: List<Track> = listOf(track)) {
        val targetQueue = if (queue.any { it.id == track.id }) queue else listOf(track) + queue
        val startIndex = targetQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)

        targetQueue.forEach { trackLookup[it.id] = it }
        // Nova reprodução do usuário: sempre começa pelo ANDROID_VR.
        repository.resetStreamCursor(track.id)
        _state.update {
            it.copy(
                currentTrack = track,
                queue = targetQueue,
                currentIndex = startIndex,
                isPlaying = false,
                isBuffering = false,
                isResolvingStream = true,
                positionMs = 0L,
                durationMs = track.durationSeconds * 1000L,
                requiresGoogleLogin = false,
                streamClientLabel = null,
                streamBitrateKbps = 0,
                streamMimeLabel = "",
                errorMessage = null,
                lastErrorDetail = null
            )
        }
        armLoadWatchdog(track.id)

        // scope usa Dispatchers.Main.immediate: resolução suspende em IO, mas
        // setMediaItem/prepare/playWhenReady/play sempre executam na Main thread.
        scope.launch {
            try {
                // Faixas baixadas tocam direto do arquivo local; não há stream a resolver.
                val localFile = track.localFilePath?.let(::File)?.takeIf { it.exists() }
                if (localFile == null) {
                    val stream = repository.prepareStreamCandidates(track).getOrElse { err ->
                        loadWatchdogJob?.cancel()
                        val needsLogin = err is LoginRequiredException
                        val message = err.message
                            ?: "Não foi possível resolver o áudio desta faixa."
                        _state.update {
                            it.copy(
                                isResolvingStream = false,
                                isBuffering = false,
                                requiresGoogleLogin = needsLogin,
                                errorMessage = message,
                                lastErrorDetail = message
                            )
                        }
                        return@launch
                    }

                    _state.update {
                        it.copy(
                            streamClientLabel = stream.clientName.ifBlank { "STREAM" },
                            streamBitrateKbps = stream.bitrateKbps,
                            streamMimeLabel = stream.codecLabel
                        )
                    }
                } else {
                    _state.update {
                        it.copy(
                            streamClientLabel = "OFFLINE",
                            streamBitrateKbps = 0,
                            streamMimeLabel = "arquivo local"
                        )
                    }
                }

                val player = ensureController() ?: run {
                    loadWatchdogJob?.cancel()
                    _state.update {
                        it.copy(
                            isResolvingStream = false,
                            errorMessage = "Serviço de reprodução indisponível.",
                            lastErrorDetail = "Serviço de reprodução indisponível."
                        )
                    }
                    return@launch
                }

                val items = targetQueue.map { it.toMediaItem() }
                // O MediaItem carrega simpwave://resolve/<id>; o User-Agent exato do
                // cliente que gerou a URL é aplicado por item no ResolvingDataSource.
                player.setMediaItems(items, startIndex, 0L)
                player.volume = 1f
                player.prepare()
                player.playWhenReady = true
                player.play()
                armLoadWatchdog(track.id)
                repository.recordPlayed(track)

                if (targetQueue.size == 1) {
                    val upNext = repository.fetchUpNext(track.id)
                    if (upNext.isNotEmpty() && player.currentMediaItem?.mediaId == track.id) {
                        upNext.forEach { trackLookup[it.id] = it }
                        player.addMediaItems(upNext.map { it.toMediaItem() })
                    }
                }
            } finally {
                // Nunca deixa o estado "Carregando áudio..." preso, mesmo em falha.
                _state.update { it.copy(isResolvingStream = false) }
            }
        }
    }

    fun retryCurrentTrack() {
        val current = _state.value.currentTrack ?: return
        val queue = _state.value.queue.ifEmpty { listOf(current) }
        repository.invalidateStreamCache(current.id)
        playTrack(current, queue)
    }

    fun playNextInQueue(track: Track) {
        trackLookup[track.id] = track
        scope.launch {
            val player = ensureController() ?: return@launch
            if (player.mediaItemCount == 0) {
                playTrack(track)
            } else {
                val insertAt = (player.currentMediaItemIndex + 1).coerceAtMost(player.mediaItemCount)
                player.addMediaItem(insertAt, track.toMediaItem())
            }
        }
    }

    fun addToQueue(track: Track) {
        trackLookup[track.id] = track
        scope.launch {
            val player = ensureController() ?: return@launch
            if (player.mediaItemCount == 0) {
                playTrack(track)
            } else {
                player.addMediaItem(track.toMediaItem())
            }
        }
    }

    fun skipToQueueIndex(index: Int) {
        val player = controller ?: return
        if (index in 0 until player.mediaItemCount) {
            val targetId = player.getMediaItemAt(index).mediaId
            repository.resetStreamCursor(targetId)
            transitionWithCrossfade {
                player.seekToDefaultPosition(index)
                player.play()
            }
            armLoadWatchdog(targetId)
        }
    }

    fun removeFromQueue(index: Int) {
        controller?.let { player ->
            if (index in 0 until player.mediaItemCount && index != player.currentMediaItemIndex) {
                player.removeMediaItem(index)
            }
        }
    }

    fun togglePlayPause() {
        controller?.let { player ->
            if (player.isPlaying) {
                player.pause()
            } else {
                if (player.playbackState == Player.STATE_IDLE && player.mediaItemCount > 0) {
                    player.prepare()
                }
                player.play()
            }
        }
    }

    fun skipToNext() {
        val player = controller ?: return
        if (player.hasNextMediaItem()) {
            val targetIndex = player.nextMediaItemIndex
            val targetId = if (targetIndex in 0 until player.mediaItemCount) {
                player.getMediaItemAt(targetIndex).mediaId
            } else {
                null
            }
            targetId?.let { repository.resetStreamCursor(it) }
            transitionWithCrossfade {
                player.seekToNextMediaItem()
                player.play()
            }
            targetId?.let { armLoadWatchdog(it) }
        }
    }

    fun skipToPrevious() {
        val player = controller ?: return
        if (player.currentPosition > 3_500L || !player.hasPreviousMediaItem()) {
            player.seekTo(0L)
        } else {
            val targetIndex = player.previousMediaItemIndex
            val targetId = if (targetIndex in 0 until player.mediaItemCount) {
                player.getMediaItemAt(targetIndex).mediaId
            } else {
                null
            }
            targetId?.let { repository.resetStreamCursor(it) }
            transitionWithCrossfade {
                player.seekToPreviousMediaItem()
                player.play()
            }
            targetId?.let { armLoadWatchdog(it) }
        }
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs.coerceAtLeast(0L))
        _state.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    /** Volume linear 0..1 usado pela Click Wheel dos iPods e sliders de hardware. */
    fun setVolume(volume: Float) {
        controller?.volume = volume.coerceIn(0f, 1f)
    }

    fun toggleShuffle() {
        controller?.let { player ->
            player.shuffleModeEnabled = !player.shuffleModeEnabled
        }
    }

    fun cycleRepeatMode() {
        controller?.let { player ->
            player.repeatMode = when (player.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    fun setSleepTimer(minutes: Int?) {
        sleepTimerJob?.cancel()
        if (minutes == null || minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingMs = null) }
            return
        }
        val totalMs = minutes * 60_000L
        _state.update { it.copy(sleepTimerRemainingMs = totalMs) }
        sleepTimerJob = scope.launch {
            var remaining = totalMs
            while (remaining > 0L && isActive) {
                delay(1_000L)
                remaining -= 1_000L
                _state.update { it.copy(sleepTimerRemainingMs = remaining.coerceAtLeast(0L)) }
            }
            if (isActive) {
                controller?.pause()
                _state.update { it.copy(sleepTimerRemainingMs = null) }
            }
        }
    }

    fun dismissError() {
        _state.update { it.copy(errorMessage = null) }
    }

    private suspend fun ensureController(): MediaController? {
        controller?.let { return it }
        val sessionToken = SessionToken(
            context,
            ComponentName(context, SimpWavePlaybackService::class.java)
        )
        return runCatching {
            MediaController.Builder(context, sessionToken).buildAsync().await().also { built ->
                controller = built
                built.addListener(playerListener)
                startPositionTicker()
            }
        }.getOrNull()
    }

    private fun Track.toMediaItem(): MediaItem {
        val localFile = localFilePath?.let(::File)?.takeIf { it.exists() }
        val uri = when {
            localFile != null -> Uri.fromFile(localFile)
            !streamUrl.isNullOrBlank() -> Uri.parse(streamUrl)
            else -> Uri.parse("${SimpWavePlaybackService.RESOLVE_SCHEME_PREFIX}$id")
        }

        val extras = Bundle().apply {
            putLong(EXTRA_DURATION_SEC, durationSeconds)
            putBoolean(EXTRA_IS_DEMO, isDemo)
            localFilePath?.let { putString(EXTRA_LOCAL_PATH, it) }
        }

        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setArtworkUri(thumbnailUrl?.let(Uri::parse))
            .setExtras(extras)
            .build()

        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(uri)
            .setMediaMetadata(metadata)
            .build()
    }

    private fun MediaItem.toTrackFallback(): Track {
        val extras = mediaMetadata.extras
        return Track(
            id = mediaId,
            title = mediaMetadata.title?.toString().orEmpty().ifBlank { "Faixa" },
            artist = mediaMetadata.artist?.toString().orEmpty().ifBlank { "Artista" },
            album = mediaMetadata.albumTitle?.toString(),
            durationSeconds = extras?.getLong(EXTRA_DURATION_SEC, 0L) ?: 0L,
            thumbnailUrl = mediaMetadata.artworkUri?.toString(),
            localFilePath = extras?.getString(EXTRA_LOCAL_PATH),
            isDemo = extras?.getBoolean(EXTRA_IS_DEMO, false) ?: false
        )
    }

    private companion object {
        const val EXTRA_DURATION_SEC = "extra_duration_sec"
        const val EXTRA_IS_DEMO = "extra_is_demo"
        const val EXTRA_LOCAL_PATH = "extra_local_path"
    }
}
