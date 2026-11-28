package com.simpwave.app.ui.screens.players

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpwave.app.model.AppUiTheme
import com.simpwave.app.ui.components.ArtworkThumbnail
import com.simpwave.app.ui.components.GoogleLoginRequiredBanner
import com.simpwave.app.ui.components.PlayerCallbacks
import com.simpwave.app.ui.components.Tactile3DButton
import com.simpwave.app.ui.components.formatMillis
import com.simpwave.app.ui.components.rememberAudioMotion
import com.simpwave.app.ui.theme.ThemeEngineState
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IpodPlayerDispatcher(
    theme: AppUiTheme,
    engineState: ThemeEngineState,
    callbacks: PlayerCallbacks
) {
    when (theme) {
        AppUiTheme.IPOD_CLASSIC_SILVER -> IpodClassicSilverPlayer(engineState, callbacks)
        AppUiTheme.IPOD_CLASSIC_U2 -> IpodClassicU2Player(engineState, callbacks)
        AppUiTheme.IPOD_NANO_CHROMA -> IpodNanoChromaPlayer(engineState, callbacks)
        AppUiTheme.IPOD_MINI_AQUA -> IpodMiniAquaPlayer(engineState, callbacks)
        AppUiTheme.IPOD_NANO_WATCH -> IpodNanoWatchPlayer(engineState, callbacks)
        AppUiTheme.IPOD_SHUFFLE_CLIP -> IpodShuffleClipPlayer(engineState, callbacks)
        AppUiTheme.IPOD_TOUCH_1G -> IpodTouch1GPlayer(engineState, callbacks)
        AppUiTheme.IPOD_HIFI_DOCK -> IpodHiFiDockPlayer(engineState, callbacks)
        AppUiTheme.IPOD_TRANSPARENT_MOD -> IpodTransparentModPlayer(engineState, callbacks)
        AppUiTheme.IPOD_GOLD_EDITION -> IpodGoldEditionPlayer(engineState, callbacks)
        else -> IpodClassicSilverPlayer(engineState, callbacks)
    }
}

/**
 * Real angular Click Wheel powered by atan2(y - cy, x - cx) drag tracking and haptic ticks.
 */
@Composable
private fun InteractiveClickWheel(
    wheelColor: Color,
    labelColor: Color,
    centerColor: Color,
    borderColor: Color = Color.White.copy(alpha = 0.25f),
    sizeDp: Dp = 232.dp,
    onWheelStep: (Int) -> Unit,
    onMenuClick: () -> Unit,
    onPrevClick: () -> Unit,
    onNextClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onSelectClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var accumulatedAngle by remember { mutableFloatStateOf(0f) }
    var lastAngle by remember { mutableStateOf<Float?>(null) }

    Box(
        modifier = Modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(wheelColor)
            .border(2.dp, borderColor, CircleShape)
            .pointerInput(Unit) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                detectDragGestures(
                    onDragStart = { offset ->
                        lastAngle = atan2(offset.y - cy, offset.x - cx)
                        accumulatedAngle = 0f
                    },
                    onDragEnd = { lastAngle = null },
                    onDragCancel = { lastAngle = null },
                    onDrag = { change, _ ->
                        val angle = atan2(change.position.y - cy, change.position.x - cx)
                        val prev = lastAngle
                        if (prev != null) {
                            var delta = angle - prev
                            if (delta > PI) delta -= (2f * PI.toFloat())
                            if (delta < -PI) delta += (2f * PI.toFloat())
                            accumulatedAngle += delta
                            val threshold = (18f * PI.toFloat() / 180f)
                            if (accumulatedAngle >= threshold) {
                                accumulatedAngle -= threshold
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onWheelStep(1)
                            } else if (accumulatedAngle <= -threshold) {
                                accumulatedAngle += threshold
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onWheelStep(-1)
                            }
                        }
                        lastAngle = angle
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "MENU",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = labelColor,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .clickable(onClick = onMenuClick)
                .padding(top = 18.dp, start = 16.dp, end = 16.dp, bottom = 8.dp)
        )
        IconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onPrevClick()
            },
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 10.dp)
        ) {
            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = labelColor)
        }
        IconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onNextClick()
            },
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
        ) {
            Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = labelColor)
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPlayPauseClick()
                }
                .padding(bottom = 16.dp, start = 18.dp, end = 18.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = labelColor, modifier = Modifier.size(18.dp))
            Icon(Icons.Rounded.Pause, contentDescription = null, tint = labelColor, modifier = Modifier.size(18.dp))
        }

        // Center Select Button
        Tactile3DButton(
            onClick = onSelectClick,
            containerColor = centerColor,
            shape = CircleShape,
            modifier = Modifier.size(sizeDp * 0.36f)
        ) {}
    }
}

@Composable
private fun IpodTopChrome(
    modelLabel: String,
    accent: Color,
    callbacks: PlayerCallbacks,
    showLoginBanner: Boolean
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = callbacks.onDismiss) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Recolher", tint = Color.White)
            }
            Text(modelLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = accent)
            Row {
                IconButton(onClick = callbacks.onOpenLyrics) {
                    Icon(Icons.Rounded.Lyrics, contentDescription = "Letras", tint = accent)
                }
                IconButton(onClick = callbacks.onOpenEqualizer) {
                    Icon(Icons.Rounded.Equalizer, contentDescription = "EQ", tint = accent)
                }
                IconButton(onClick = callbacks.onOpenQueue) {
                    Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Fila", tint = accent)
                }
            }
        }
        if (showLoginBanner) {
            GoogleLoginRequiredBanner(onConnectGoogle = callbacks.onOpenGoogleLogin)
        }
    }
}

/**
 * IPOD 1: Classic Silver with 3D Perspective Cover Flow + atan2 Click Wheel
 */
@Composable
private fun IpodClassicSilverPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    var showCoverFlow by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF3E424B), Color(0xFF1F2228))))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IpodTopChrome("iPOD CLASSIC 6G", Color(0xFFE2E8F0), callbacks, pb.requiresGoogleLogin)

        // Anodized Aluminum Body
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(30.dp),
            color = Color(0xFFD4D7DD),
            border = BorderStroke(3.dp, Color(0xFFF8FAFC))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Classic LCD Display
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(235.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(3.dp, Color(0xFF1E293B))
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1))))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (pb.isPlaying) "▶ Tocando" else "❚❚ Pausado",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
                        }

                        if (showCoverFlow) {
                            // 3D Perspective Cover Flow
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .background(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF020617))))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val prevTrack = pb.queue.getOrNull(pb.currentIndex - 1)
                                val nextTrack = pb.queue.getOrNull(pb.currentIndex + 1)
                                ArtworkThumbnail(
                                    url = prevTrack?.thumbnailUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .graphicsLayer { rotationY = 42f; alpha = 0.65f },
                                    cornerRadius = 6
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                ArtworkThumbnail(
                                    url = track.thumbnailUrl,
                                    contentDescription = track.title,
                                    modifier = Modifier.size(118.dp),
                                    cornerRadius = 8
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                ArtworkThumbnail(
                                    url = nextTrack?.thumbnailUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .graphicsLayer { rotationY = -42f; alpha = 0.65f },
                                    cornerRadius = 6
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF020617))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(track.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${track.artist} • ${formatMillis(pb.positionMs)} / ${formatMillis(duration)}", fontSize = 11.sp, color = Color(0xFF94A3B8), maxLines = 1)
                            }
                        } else {
                            // Classic Split Now Playing View
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ArtworkThumbnail(
                                    url = track.thumbnailUrl,
                                    contentDescription = track.title,
                                    modifier = Modifier
                                        .size(116.dp)
                                        .graphicsLayer { rotationY = 14f },
                                    cornerRadius = 6
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${pb.currentIndex + 1} de ${pb.queue.size.coerceAtLeast(1)}", fontSize = 11.sp, color = Color(0xFF64748B))
                                    Text(track.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F172A), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(track.artist, fontSize = 13.sp, color = Color(0xFF334155), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = Color(0xFF3B82F6),
                            trackColor = Color(0xFFE2E8F0)
                        )
                    }
                }

                InteractiveClickWheel(
                    wheelColor = Color(0xFFF8FAFC),
                    labelColor = Color(0xFF475569),
                    centerColor = Color(0xFFD4D7DD),
                    onWheelStep = { step -> callbacks.onSeekTo((pb.positionMs + step * 4_000L).coerceIn(0L, duration)) },
                    onMenuClick = callbacks.onOpenQueue,
                    onPrevClick = callbacks.onPrevious,
                    onNextClick = callbacks.onNext,
                    onPlayPauseClick = callbacks.onTogglePlayPause,
                    onSelectClick = { showCoverFlow = !showCoverFlow }
                )
            }
        }
    }
}

/**
 * IPOD 2: Classic U2 Matte Black + Pulsating Crimson Click Wheel
 */
@Composable
private fun IpodClassicU2Player(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050507))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IpodTopChrome("iPOD U2 SPECIAL EDITION", Color(0xFFEF4444), callbacks, pb.requiresGoogleLogin)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(30.dp),
            color = Color(0xFF111115),
            border = BorderStroke(2.dp, Color(0xFFDC2626).copy(alpha = 0.55f + motion.beatPulse * 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(225.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black,
                    border = BorderStroke(2.dp, Color(0xFFDC2626))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ArtworkThumbnail(url = track.thumbnailUrl, contentDescription = track.title, modifier = Modifier.size(120.dp), cornerRadius = 8)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("U2 EDITION", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFFEF4444))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(track.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(track.artist, fontSize = 13.sp, color = Color(0xFFFCA5A5), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Column {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp),
                                color = Color(0xFFDC2626),
                                trackColor = Color(0xFF27272A)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(formatMillis(pb.positionMs), fontSize = 11.sp, color = Color(0xFFFCA5A5))
                                Text(formatMillis(duration), fontSize = 11.sp, color = Color(0xFFFCA5A5))
                            }
                        }
                    }
                }

                InteractiveClickWheel(
                    wheelColor = Color(0xFFDC2626),
                    labelColor = Color.White,
                    centerColor = Color(0xFF09090B),
                    borderColor = Color(0xFFFCA5A5),
                    onWheelStep = { step -> callbacks.onSeekTo((pb.positionMs + step * 5_000L).coerceIn(0L, duration)) },
                    onMenuClick = callbacks.onOpenLyrics,
                    onPrevClick = callbacks.onPrevious,
                    onNextClick = callbacks.onNext,
                    onPlayPauseClick = callbacks.onTogglePlayPause,
                    onSelectClick = callbacks.onOpenQueue
                )
            }
        }
    }
}

/**
 * IPOD 3: iPod Nano 4G Chroma (Slim amber/gold metallic silhouette + angled cover + Click Wheel)
 */
@Composable
private fun IpodNanoChromaPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF191103))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IpodTopChrome("iPOD NANO 4G CHROMA", Color(0xFFFBBF24), callbacks, pb.requiresGoogleLogin)

        Surface(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .weight(1f),
            shape = RoundedCornerShape(34.dp),
            color = Color(0xFFF59E0B),
            border = BorderStroke(3.dp, Color(0xFFFDE047))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(235.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0F172A),
                    border = BorderStroke(2.dp, Color.Black)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        ArtworkThumbnail(
                            url = track.thumbnailUrl,
                            contentDescription = track.title,
                            modifier = Modifier
                                .size(135.dp)
                                .graphicsLayer { rotationY = -12f },
                            cornerRadius = 10
                        )
                        Text(track.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp),
                            color = Color(0xFFFDE047)
                        )
                    }
                }

                InteractiveClickWheel(
                    wheelColor = Color(0xFFFDE68A),
                    labelColor = Color(0xFF78350F),
                    centerColor = Color(0xFFF59E0B),
                    sizeDp = 196.dp,
                    onWheelStep = { step -> callbacks.onSeekTo((pb.positionMs + step * 4_000L).coerceIn(0L, duration)) },
                    onMenuClick = callbacks.onOpenQueue,
                    onPrevClick = callbacks.onPrevious,
                    onNextClick = callbacks.onNext,
                    onPlayPauseClick = callbacks.onTogglePlayPause,
                    onSelectClick = callbacks.onOpenLyrics
                )
            }
        }
    }
}

/**
 * IPOD 4: iPod Mini Aqua Monochrome Backlit Pixel-Art LCD
 */
@Composable
private fun IpodMiniAquaPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF081A20))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IpodTopChrome("iPOD MINI LCD 2004", Color(0xFF22D3EE), callbacks, pb.requiresGoogleLogin)

        Surface(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .weight(1f),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF0E7490),
            border = BorderStroke(3.dp, Color(0xFF67E8F9))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Monochrome Backlit Aqua LCD
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFA5F3FC),
                    border = BorderStroke(3.dp, Color(0xFF164E63))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (pb.isPlaying) "▶ NOW PLAYING" else "❚❚ PAUSED", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF083344))
                            Text("${pb.currentIndex + 1}/${pb.queue.size.coerceAtLeast(1)}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF083344))
                        }
                        Column {
                            Text(track.title, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color(0xFF083344), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF155E75), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        // Blocky LCD Progress Bar
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            val blocks = 16
                            val filled = (progress * blocks).toInt()
                            for (b in 0 until blocks) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(12.dp)
                                        .background(if (b <= filled) Color(0xFF083344) else Color(0xFF67E8F9))
                                )
                            }
                        }
                    }
                }

                InteractiveClickWheel(
                    wheelColor = Color(0xFFF1F5F9),
                    labelColor = Color(0xFF0E7490),
                    centerColor = Color(0xFF0E7490),
                    onWheelStep = { step -> callbacks.onSeekTo((pb.positionMs + step * 5_000L).coerceIn(0L, duration)) },
                    onMenuClick = callbacks.onOpenQueue,
                    onPrevClick = callbacks.onPrevious,
                    onNextClick = callbacks.onNext,
                    onPlayPauseClick = callbacks.onTogglePlayPause,
                    onSelectClick = callbacks.onOpenLyrics
                )
            }
        }
    }
}

/**
 * IPOD 5: iPod Nano 6G Watch (Compact square watch-frame with animated analog dial & touch controls)
 */
@Composable
private fun IpodNanoWatchPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)
    var showAnalogClock by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E101D))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        IpodTopChrome("iPOD NANO 6G WATCH", Color(0xFF818CF8), callbacks, pb.requiresGoogleLogin)

        // Square Watch Chassis
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .aspectRatio(1f)
                .clickable { showAnalogClock = !showAnalogClock },
            shape = RoundedCornerShape(38.dp),
            color = Color(0xFF1E2238),
            border = BorderStroke(6.dp, Color(0xFF94A3B8))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                ArtworkThumbnail(url = track.thumbnailUrl, contentDescription = track.title, modifier = Modifier.fillMaxSize(), cornerRadius = 32)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = if (showAnalogClock) 0.58f else 0.32f))
                )
                if (showAnalogClock) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(28.dp)) {
                        drawCircle(color = Color(0xFF818CF8), style = Stroke(4f))
                        rotate(motion.spinDegrees, pivot = center) {
                            drawLine(Color(0xFFC7D2FE), center, Offset(center.x, size.height * 0.14f), strokeWidth = 5f, cap = StrokeCap.Round)
                        }
                        drawCircle(Color.White, radius = 8f, center = center)
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(track.title, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${track.artist} • Toque para relógio", fontSize = 11.sp, color = Color(0xFFC7D2FE), maxLines = 1)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Tactile3DButton(onClick = callbacks.onPrevious, containerColor = Color(0xFF1E2238), shape = CircleShape) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior")
            }
            Tactile3DButton(onClick = callbacks.onTogglePlayPause, containerColor = Color(0xFF818CF8), shape = CircleShape) {
                Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.Black, modifier = Modifier.size(32.dp))
            }
            Tactile3DButton(onClick = callbacks.onNext, containerColor = Color(0xFF1E2238), shape = CircleShape) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima")
            }
        }
    }
}

/**
 * IPOD 6: iPod Shuffle LED Clip (Screenless clip + pulsing green/amber LED ring + aluminum pad)
 */
@Composable
private fun IpodShuffleClipPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)
    val ledColor = if (pb.isPlaying) Color(0xFF34D399) else Color(0xFFF59E0B)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121519))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        IpodTopChrome("iPOD SHUFFLE 4G CLIP", ledColor, callbacks, pb.requiresGoogleLogin)

        // Floating Minimal Track Badge
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xFF1F242C),
            border = BorderStroke(1.dp, ledColor.copy(alpha = 0.5f + motion.beatPulse * 0.5f))
        ) {
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(ledColor))
                Spacer(modifier = Modifier.width(10.dp))
                ArtworkThumbnail(url = track.thumbnailUrl, contentDescription = track.title, modifier = Modifier.size(36.dp), cornerRadius = 18)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(track.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artist, fontSize = 12.sp, color = Color(0xFF94A3B8), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Aluminum Clip Body with Pulsating LED Halo + Giant Control Pad
        Box(
            modifier = Modifier
                .size(280.dp)
                .clip(RoundedCornerShape(42.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8))))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size((236 + motion.beatPulse * 14).dp)
                    .clip(CircleShape)
                    .border(4.dp, ledColor, CircleShape)
            )
            InteractiveClickWheel(
                wheelColor = Color(0xFF1E293B),
                labelColor = Color.White,
                centerColor = Color(0xFFE2E8F0),
                sizeDp = 224.dp,
                onWheelStep = { step -> callbacks.onSeekTo((pb.positionMs + step * 5_000L).coerceAtLeast(0L)) },
                onMenuClick = callbacks.onToggleShuffle,
                onPrevClick = callbacks.onPrevious,
                onNextClick = callbacks.onNext,
                onPlayPauseClick = callbacks.onTogglePlayPause,
                onSelectClick = callbacks.onTogglePlayPause
            )
        }

        Text("VoiceOver / Shuffle Ativo", color = Color(0xFF94A3B8), fontSize = 12.sp)
    }
}

/**
 * IPOD 7: iPod Touch 2007 (Diagonal glass glare + mirrored dock + Slide-to-Skip bar)
 */
@Composable
private fun IpodTouch1GPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    var slideX by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07090F))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IpodTopChrome("iPOD TOUCH 2007 OS 1.1", Color(0xFF60A5FA), callbacks, pb.requiresGoogleLogin)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(32.dp),
            color = Color.Black,
            border = BorderStroke(3.dp, Color(0xFF64748B))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(track.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    ArtworkThumbnail(url = track.thumbnailUrl, contentDescription = track.title, modifier = Modifier.size(220.dp), cornerRadius = 12)
                    Text(track.artist, color = Color(0xFF93C5FD), maxLines = 1, overflow = TextOverflow.Ellipsis)

                    Slider(
                        value = progress,
                        onValueChange = { callbacks.onSeekTo((it * duration).toLong()) },
                        colors = SliderDefaults.colors(thumbColor = Color(0xFFE0F2FE), activeTrackColor = Color(0xFF60A5FA))
                    )

                    // Slide-to-Skip Skeuomorphic Dock Bar
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        if (slideX > 110f) callbacks.onNext()
                                        else if (slideX < -110f) callbacks.onPrevious()
                                        slideX = 0f
                                    },
                                    onDragCancel = { slideX = 0f },
                                    onHorizontalDrag = { _, d -> slideX = (slideX + d).coerceIn(-160f, 160f) }
                                )
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF1E293B),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("deslize para pular faixa  >>>", fontSize = 13.sp, color = Color.White.copy(alpha = 0.72f))
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        IconButton(onClick = callbacks.onPrevious) { Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior") }
                        Tactile3DButton(onClick = callbacks.onTogglePlayPause, containerColor = Color(0xFF3B82F6), shape = CircleShape) {
                            Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play")
                        }
                        IconButton(onClick = callbacks.onNext) { Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima") }
                    }
                }
                // Diagonal Glass Reflection Overlay
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.06f),
                        start = Offset(0f, size.height * 0.35f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 90f
                    )
                }
            }
        }
    }
}

/**
 * IPOD 8: iPod Hi-Fi Speaker Dock (iPod seated atop Apple Hi-Fi speaker cabinet with 60 FPS soundwaves)
 */
@Composable
private fun IpodHiFiDockPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF161A22))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        IpodTopChrome("APPLE iPOD HI-FI DOCK", Color(0xFF38BDF8), callbacks, pb.requiresGoogleLogin)

        // Docked Mini iPod on Top
        Surface(
            modifier = Modifier.fillMaxWidth(0.56f),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(2.dp, Color(0xFFCBD5E1))
        ) {
            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    modifier = Modifier.fillMaxWidth().height(110.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF0F172A)
                ) {
                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        ArtworkThumbnail(url = track.thumbnailUrl, contentDescription = track.title, modifier = Modifier.size(72.dp), cornerRadius = 6)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(track.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, fontSize = 10.sp, color = Color(0xFF38BDF8), maxLines = 1)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0xFFE2E8F0)), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(Color(0xFF94A3B8)))
                }
            }
        }

        // Apple Hi-Fi Speaker Cabinet with Animated Acoustic Waves
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFFF1F5F9),
            border = BorderStroke(2.dp, Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(-1, 1).forEach { _ ->
                    Canvas(modifier = Modifier.size(110.dp)) {
                        drawCircle(color = Color(0xFF1E293B), radius = size.minDimension * 0.45f)
                        drawCircle(
                            color = Color(0xFF38BDF8).copy(alpha = 0.55f),
                            radius = size.minDimension * (0.28f + motion.beatPulse * 0.14f),
                            style = Stroke(4f)
                        )
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Tactile3DButton(onClick = callbacks.onPrevious, containerColor = Color(0xFF334155)) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior")
            }
            Tactile3DButton(onClick = callbacks.onTogglePlayPause, containerColor = Color(0xFF38BDF8)) {
                Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.Black)
            }
            Tactile3DButton(onClick = callbacks.onNext, containerColor = Color(0xFF334155)) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima")
            }
        }
    }
}

/**
 * IPOD 9: Transparent Clear Mod (Visible internal PCB traces, copper coil, battery & pulsing LEDs)
 */
@Composable
private fun IpodTransparentModPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0F14))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IpodTopChrome("iPOD CLEAR PCB MOD", Color(0xFF22D3EE), callbacks, pb.requiresGoogleLogin)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(30.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .border(2.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(30.dp))
        ) {
            // Internal PCB, Battery & Pulsing SMD LEDs Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Battery pack silhouette
                drawRect(color = Color(0xFF1E293B), topLeft = Offset(w * 0.12f, h * 0.48f), size = Size(w * 0.34f, h * 0.38f))
                // Copper wireless/haptic coil
                drawCircle(color = Color(0xFFD97706), radius = 64f, center = Offset(w * 0.5f, h * 0.72f), style = Stroke(8f))
                // PCB gold traces
                for (t in 0..5) {
                    val y = h * (0.50f + t * 0.06f)
                    drawLine(Color(0xFF22D3EE).copy(alpha = 0.35f), Offset(w * 0.52f, y), Offset(w * 0.88f, y), strokeWidth = 3f)
                }
                // Pulsing SMD LEDs
                val ledAlpha = 0.35f + motion.beatPulse * 0.65f
                drawCircle(Color(0xFFA855F7).copy(alpha = ledAlpha), radius = 14f, center = Offset(w * 0.18f, h * 0.54f))
                drawCircle(Color(0xFF22D3EE).copy(alpha = ledAlpha), radius = 14f, center = Offset(w * 0.82f, h * 0.54f))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF090D12).copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, Color(0xFF22D3EE))
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        ArtworkThumbnail(url = track.thumbnailUrl, contentDescription = track.title, modifier = Modifier.size(110.dp), cornerRadius = 8)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("DAC WOLFSON WM8758", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = Color(0xFF22D3EE))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(track.title, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, fontSize = 12.sp, color = Color(0xFFA5F3FC), maxLines = 1)
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(progress = { progress }, color = Color(0xFFA855F7), modifier = Modifier.fillMaxWidth())
                        }
                    }
                }

                InteractiveClickWheel(
                    wheelColor = Color.White.copy(alpha = 0.16f),
                    labelColor = Color(0xFF22D3EE),
                    centerColor = Color.White.copy(alpha = 0.25f),
                    borderColor = Color(0xFF22D3EE).copy(alpha = 0.6f),
                    onWheelStep = { step -> callbacks.onSeekTo((pb.positionMs + step * 5_000L).coerceIn(0L, duration)) },
                    onMenuClick = callbacks.onOpenQueue,
                    onPrevClick = callbacks.onPrevious,
                    onNextClick = callbacks.onNext,
                    onPlayPauseClick = callbacks.onTogglePlayPause,
                    onSelectClick = callbacks.onOpenLyrics
                )
            }
        }
    }
}

/**
 * IPOD 10: 24K Gold Edition (Animated 60 FPS diagonal metallic sheen + warm amber OLED + Gold Click Wheel)
 */
@Composable
private fun IpodGoldEditionPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    val shimmerOffset = (motion.spinDegrees / 360f) * 600f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1405))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IpodTopChrome("iPOD 24K GOLD EDITION", Color(0xFFFDE047), callbacks, pb.requiresGoogleLogin)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFB45309), Color(0xFFFACC15), Color(0xFFFEF08A), Color(0xFFD97706)),
                        start = Offset(shimmerOffset - 300f, 0f),
                        end = Offset(shimmerOffset + 300f, 900f)
                    )
                )
                .border(3.dp, Color(0xFFFEF08A), RoundedCornerShape(32.dp))
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF140F05),
                    border = BorderStroke(2.dp, Color(0xFFFDE047))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ArtworkThumbnail(url = track.thumbnailUrl, contentDescription = track.title, modifier = Modifier.size(110.dp), cornerRadius = 10)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("24K LIMITED", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFFFACC15))
                                Text(track.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(track.artist, fontSize = 13.sp, color = Color(0xFFFDE68A), maxLines = 1)
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = Color(0xFFFACC15),
                            trackColor = Color(0xFF422006)
                        )
                    }
                }

                InteractiveClickWheel(
                    wheelColor = Color(0xFFFDE047),
                    labelColor = Color(0xFF713F12),
                    centerColor = Color(0xFFB45309),
                    borderColor = Color(0xFFFEF9C3),
                    onWheelStep = { step -> callbacks.onSeekTo((pb.positionMs + step * 4_000L).coerceIn(0L, duration)) },
                    onMenuClick = callbacks.onOpenQueue,
                    onPrevClick = callbacks.onPrevious,
                    onNextClick = callbacks.onNext,
                    onPlayPauseClick = callbacks.onTogglePlayPause,
                    onSelectClick = callbacks.onOpenLyrics
                )
            }
        }
    }
}
