package com.simpwave.app.ui.screens.players

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpwave.app.model.AudioQuality
import com.simpwave.app.model.RepeatMode
import com.simpwave.app.ui.components.ArtworkThumbnail
import com.simpwave.app.ui.components.GoogleLoginRequiredBanner
import com.simpwave.app.ui.components.PlayerCallbacks
import com.simpwave.app.ui.components.SpectrumVisualizer
import com.simpwave.app.ui.components.SyncedLyricsPanel
import com.simpwave.app.ui.components.Tactile3DButton
import com.simpwave.app.ui.components.formatMillis
import com.simpwave.app.ui.components.rememberAudioMotion
import com.simpwave.app.ui.theme.ThemeEngineState
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * MODERN UI 1: SimpMusic Liquid AMOLED
 * Fullscreen #000000 with animated 60 FPS dual liquid sine waves, layered glassmorphism,
 * pulsating Palette halo around the cover, and tactile 3D controls.
 */
@Composable
fun SimpMusicAmoledPlayer(
    engineState: ThemeEngineState,
    audioQuality: AudioQuality,
    callbacks: PlayerCallbacks
) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val palette = engineState.artworkPalette
    val motion = rememberAudioMotion(pb.isPlaying)

    var showLyrics by remember(track.id) { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    var dragVal by remember { mutableFloatStateOf(0f) }

    val durationMs = pb.durationMs.coerceAtLeast(1L)
    val sliderVal = if (dragging) dragVal else (pb.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Animated 60 FPS Liquid Waves Canvas behind glass layers
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val baseWaveY = h * 0.72f
            val amp = 26f + motion.beatPulse * 34f

            val path1 = Path().apply {
                moveTo(0f, h)
                lineTo(0f, baseWaveY)
                var x = 0f
                while (x <= w) {
                    val y = baseWaveY + sin((x / w) * 4f + motion.phaseRad) * amp
                    lineTo(x, y)
                    x += 12f
                }
                lineTo(w, h)
                close()
            }
            drawPath(
                path = path1,
                brush = Brush.verticalGradient(
                    listOf(palette.vibrant.copy(alpha = 0.28f), palette.darkVibrant.copy(alpha = 0.10f), Color.Black)
                )
            )

            val path2 = Path().apply {
                moveTo(0f, h)
                lineTo(0f, baseWaveY + 42f)
                var x = 0f
                while (x <= w) {
                    val y = baseWaveY + 42f + sin((x / w) * 5.2f - motion.phaseRad * 1.3f) * (amp * 0.8f)
                    lineTo(x, y)
                    x += 12f
                }
                lineTo(w, h)
                close()
            }
            drawPath(
                path = path2,
                brush = Brush.verticalGradient(
                    listOf(palette.dominant.copy(alpha = 0.22f), Color.Transparent)
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            ModernTopHeader(
                label = "LIQUID AMOLED • ${audioQuality.name}",
                accent = palette.vibrant,
                callbacks = callbacks
            )

            if (pb.requiresGoogleLogin) {
                GoogleLoginRequiredBanner(onConnectGoogle = callbacks.onOpenGoogleLogin)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(targetState = showLyrics, label = "amoledLyrics") { lyricsMode ->
                    if (!lyricsMode) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(contentAlignment = Alignment.Center) {
                                // Pulsating Palette Aura Ring
                                Box(
                                    modifier = Modifier
                                        .size((258 + motion.beatPulse * 24).dp)
                                        .clip(RoundedCornerShape(36.dp))
                                        .background(
                                            Brush.radialGradient(
                                                listOf(palette.vibrant.copy(alpha = 0.42f), Color.Transparent)
                                            )
                                        )
                                )
                                ArtworkThumbnail(
                                    url = track.thumbnailUrl,
                                    contentDescription = track.title,
                                    modifier = Modifier.size(240.dp),
                                    cornerRadius = 28
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            SpectrumVisualizer(
                                barCount = 24,
                                isPlaying = pb.isPlaying,
                                primaryColor = palette.vibrant,
                                secondaryColor = palette.dominant,
                                modifier = Modifier
                                    .fillMaxWidth(0.76f)
                                    .height(34.dp)
                            )
                        }
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(1.dp, palette.vibrant.copy(alpha = 0.3f))
                        ) {
                            SyncedLyricsPanel(
                                lyricsState = engineState.lyricsState,
                                positionMs = pb.positionMs,
                                lyricsOffsetMs = engineState.lyricsOffsetMs,
                                accentColor = palette.vibrant,
                                onSeekTo = callbacks.onSeekTo,
                                onAdjustOffset = callbacks.onAdjustLyricsOffset,
                                onResetOffset = callbacks.onResetLyricsOffset,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            // Layered Glassmorphic Control Dock
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = Color.White.copy(alpha = 0.07f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = track.artist,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { callbacks.onToggleLike(track) }) {
                            val liked = engineState.likedTrackIds.contains(track.id)
                            Icon(
                                imageVector = if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Curtir",
                                tint = if (liked) Color(0xFFFF5C8A) else Color.White
                            )
                        }
                        IconButton(onClick = { callbacks.onAddToPlaylist(track) }) {
                            Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = "Playlist")
                        }
                    }

                    Slider(
                        value = sliderVal,
                        onValueChange = { dragging = true; dragVal = it },
                        onValueChangeFinished = {
                            callbacks.onSeekTo((dragVal * durationMs).toLong())
                            dragging = false
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = palette.vibrant,
                            activeTrackColor = palette.vibrant
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatMillis(if (dragging) (dragVal * durationMs).toLong() else pb.positionMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        Text(
                            text = formatMillis(durationMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = callbacks.onToggleShuffle) {
                            Icon(
                                Icons.Rounded.Shuffle,
                                contentDescription = "Shuffle",
                                tint = if (pb.shuffleEnabled) palette.vibrant else Color.White.copy(alpha = 0.65f)
                            )
                        }
                        Tactile3DButton(
                            onClick = callbacks.onPrevious,
                            containerColor = Color.White.copy(alpha = 0.1f),
                            shape = CircleShape
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior")
                        }
                        Tactile3DButton(
                            onClick = callbacks.onTogglePlayPause,
                            containerColor = palette.vibrant,
                            shape = CircleShape,
                            elevationDp = 8.dp
                        ) {
                            if (pb.isResolvingStream || pb.isBuffering) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp),
                                    color = Color.White,
                                    strokeWidth = 3.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Tactile3DButton(
                            onClick = callbacks.onNext,
                            containerColor = Color.White.copy(alpha = 0.1f),
                            shape = CircleShape
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima")
                        }
                        IconButton(onClick = callbacks.onCycleRepeat) {
                            Icon(
                                imageVector = if (pb.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                contentDescription = "Repeat",
                                tint = if (pb.repeatMode != RepeatMode.OFF) palette.vibrant else Color.White.copy(alpha = 0.65f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { showLyrics = !showLyrics }) {
                            Icon(Icons.Rounded.Lyrics, contentDescription = null, tint = palette.vibrant)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (showLyrics) "Capa & Ondas" else "Letras LRC", color = Color.White)
                        }
                        TextButton(onClick = callbacks.onOpenQueue) {
                            Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Fila (${pb.queue.size})", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

/**
 * MODERN UI 2: Editorial Spectrum Studio (Spotify Adaptive Studio redesigned)
 * Asymmetric magazine layout with oversized left-aligned typography, shifted artwork,
 * giant 30-bar audio spectrum visualizer, and integrated synced lyrics card below.
 */
@Composable
fun SpotifyAdaptivePlayer(
    engineState: ThemeEngineState,
    callbacks: PlayerCallbacks
) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val palette = engineState.artworkPalette
    val accent = Color(0xFF1DB954)

    var dragging by remember { mutableStateOf(false) }
    var dragVal by remember { mutableFloatStateOf(0f) }
    val durationMs = pb.durationMs.coerceAtLeast(1L)
    val sliderVal = if (dragging) dragVal else (pb.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(palette.darkVibrant, Color(0xFF101311), Color(0xFF0A0B0A))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        ModernTopHeader(
            label = "EDITORIAL SPECTRUM",
            accent = accent,
            callbacks = callbacks
        )

        if (pb.requiresGoogleLogin) {
            GoogleLoginRequiredBanner(onConnectGoogle = callbacks.onOpenGoogleLogin)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Asymmetric Editorial Hero Block
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1.1f)) {
                Text(
                    text = "NOW PLAYING",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = track.title,
                    fontSize = 26.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = track.artist.uppercase(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            ArtworkThumbnail(
                url = track.thumbnailUrl,
                contentDescription = track.title,
                modifier = Modifier
                    .weight(0.95f)
                    .aspectRatio(1f)
                    .graphicsLayer { rotationZ = -2.5f },
                cornerRadius = 16
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Giant Editorial Spectrum
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color.Black.copy(alpha = 0.35f)
        ) {
            SpectrumVisualizer(
                barCount = 30,
                isPlaying = pb.isPlaying,
                primaryColor = accent,
                secondaryColor = palette.vibrant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Slider(
            value = sliderVal,
            onValueChange = { dragging = true; dragVal = it },
            onValueChangeFinished = {
                callbacks.onSeekTo((dragVal * durationMs).toLong())
                dragging = false
            },
            colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatMillis(if (dragging) (dragVal * durationMs).toLong() else pb.positionMs), style = MaterialTheme.typography.labelMedium)
            Text(formatMillis(durationMs), style = MaterialTheme.typography.labelMedium)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { callbacks.onToggleLike(track) }) {
                val liked = engineState.likedTrackIds.contains(track.id)
                Icon(
                    if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Curtir",
                    tint = if (liked) accent else Color.White
                )
            }
            Tactile3DButton(onClick = callbacks.onPrevious, containerColor = Color(0xFF1F2421), shape = CircleShape) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior")
            }
            Tactile3DButton(onClick = callbacks.onTogglePlayPause, containerColor = accent, shape = CircleShape, elevationDp = 8.dp) {
                Icon(
                    if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = Color.Black,
                    modifier = Modifier.size(34.dp)
                )
            }
            Tactile3DButton(onClick = callbacks.onNext, containerColor = Color(0xFF1F2421), shape = CircleShape) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima")
            }
            IconButton(onClick = callbacks.onOpenQueue) {
                Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Fila")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Integrated Synced Lyrics Card directly below controls
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp),
            shape = RoundedCornerShape(22.dp),
            color = palette.muted.copy(alpha = 0.88f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Letra sincronizada", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { callbacks.onAddToPlaylist(track) }) {
                        Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = "Playlist", tint = Color.White)
                    }
                }
                SyncedLyricsPanel(
                    lyricsState = engineState.lyricsState,
                    positionMs = pb.positionMs,
                    lyricsOffsetMs = engineState.lyricsOffsetMs,
                    accentColor = Color.White,
                    onSeekTo = callbacks.onSeekTo,
                    onAdjustOffset = callbacks.onAdjustLyricsOffset,
                    onResetOffset = callbacks.onResetLyricsOffset,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * MODERN UI 3: Zen Stacked Parallax (Minimalist Zen redesigned)
 * Floating stacked queue cards behind the main cover with 3D rotationY + translationX
 * parallax when swiping horizontally to switch tracks, gentle breathing motion, and floating pill controls.
 */
@Composable
fun MinimalistZenPlayer(
    engineState: ThemeEngineState,
    callbacks: PlayerCallbacks
) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)

    var dragX by remember { mutableFloatStateOf(0f) }
    val animDragX by animateFloatAsState(
        targetValue = dragX,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 320f),
        label = "zenParallax"
    )

    var draggingSlider by remember { mutableStateOf(false) }
    var sliderVal by remember { mutableFloatStateOf(0f) }
    val durationMs = pb.durationMs.coerceAtLeast(1L)
    val effectiveProgress = if (draggingSlider) sliderVal else (pb.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    val nextTrack = pb.queue.getOrNull(pb.currentIndex + 1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF10131A), Color(0xFF07080C))))
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ModernTopHeader(
            label = "ZEN PARALLAX",
            accent = Color(0xFFE2E8F0),
            callbacks = callbacks
        )

        if (pb.requiresGoogleLogin) {
            GoogleLoginRequiredBanner(onConnectGoogle = callbacks.onOpenGoogleLogin)
        }

        // Stacked Cards Deck with 3D Swipe Parallax
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(track.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragX < -120f) callbacks.onNext()
                            else if (dragX > 120f) callbacks.onPrevious()
                            dragX = 0f
                        },
                        onDragCancel = { dragX = 0f },
                        onHorizontalDrag = { _, delta ->
                            dragX = (dragX + delta).coerceIn(-260f, 260f)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Back stacked card 2
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .aspectRatio(1f)
                    .offset(y = (-24).dp)
                    .graphicsLayer {
                        scaleX = 0.88f
                        scaleY = 0.88f
                        alpha = 0.35f
                    },
                shape = RoundedCornerShape(30.dp),
                color = Color(0xFF1F2430)
            ) {}

            // Back stacked card 1 (next track preview)
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .aspectRatio(1f)
                    .offset(y = (-12).dp)
                    .graphicsLayer {
                        scaleX = 0.94f + (kotlin.math.abs(animDragX) / 260f) * 0.05f
                        scaleY = 0.94f + (kotlin.math.abs(animDragX) / 260f) * 0.05f
                        alpha = 0.65f
                    },
                shape = RoundedCornerShape(30.dp),
                color = Color(0xFF181C26)
            ) {
                if (nextTrack != null) {
                    ArtworkThumbnail(
                        url = nextTrack.thumbnailUrl,
                        contentDescription = nextTrack.title,
                        modifier = Modifier.fillMaxSize(),
                        cornerRadius = 30
                    )
                }
            }

            // Foreground Active Card with 3D rotationY parallax + breathing scale
            val breathScale = 1f + motion.beatPulse * 0.018f
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .aspectRatio(1f)
                    .offset { IntOffset(animDragX.roundToInt(), 0) }
                    .graphicsLayer {
                        rotationY = (animDragX / 260f) * 18f
                        rotationZ = (animDragX / 260f) * 4f
                        scaleX = breathScale
                        scaleY = breathScale
                        cameraDistance = 14f * density
                    },
                shape = RoundedCornerShape(30.dp),
                shadowElevation = 20.dp
            ) {
                ArtworkThumbnail(
                    url = track.thumbnailUrl,
                    contentDescription = track.title,
                    modifier = Modifier.fillMaxSize(),
                    cornerRadius = 30
                )
            }
        }

        Text(
            text = "Deslize o cartão para trocar de faixa",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = track.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = track.artist,
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF94A3B8),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(10.dp))

        Slider(
            value = effectiveProgress,
            onValueChange = { draggingSlider = true; sliderVal = it },
            onValueChangeFinished = {
                callbacks.onSeekTo((sliderVal * durationMs).toLong())
                draggingSlider = false
            },
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFFE2E8F0),
                activeTrackColor = Color(0xFFE2E8F0)
            )
        )

        // Floating Minimalist Pill Controls
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = callbacks.onOpenLyrics) {
                    Icon(Icons.Rounded.Lyrics, contentDescription = "Letras", tint = Color(0xFFE2E8F0))
                }
                IconButton(onClick = callbacks.onPrevious) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior")
                }
                Tactile3DButton(
                    onClick = callbacks.onTogglePlayPause,
                    containerColor = Color(0xFFE2E8F0),
                    shape = CircleShape
                ) {
                    Icon(
                        if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color(0xFF0A0C10),
                        modifier = Modifier.size(30.dp)
                    )
                }
                IconButton(onClick = callbacks.onNext) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima")
                }
                IconButton(onClick = callbacks.onOpenQueue) {
                    Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Fila", tint = Color(0xFFE2E8F0))
                }
            }
        }
    }
}

@Composable
private fun ModernTopHeader(
    label: String,
    accent: Color,
    callbacks: PlayerCallbacks
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = callbacks.onDismiss) {
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Recolher", modifier = Modifier.size(30.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
            letterSpacing = 1.2.sp
        )
        Row {
            IconButton(onClick = callbacks.onOpenEqualizer) {
                Icon(Icons.Rounded.Equalizer, contentDescription = "Equalizador")
            }
            IconButton(onClick = callbacks.onOpenSleepTimer) {
                Icon(Icons.Rounded.Bedtime, contentDescription = "Sleep Timer")
            }
        }
    }
}
