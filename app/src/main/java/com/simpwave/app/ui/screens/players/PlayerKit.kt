package com.simpwave.app.ui.screens.players

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpwave.app.model.LyricLine
import com.simpwave.app.model.PlaybackState
import com.simpwave.app.model.RepeatMode as PlaybackRepeatMode
import com.simpwave.app.model.Track
import com.simpwave.app.ui.components.ArtworkThumbnail
import com.simpwave.app.ui.components.GoogleLoginRequiredBanner
import com.simpwave.app.ui.components.PlayerCallbacks
import com.simpwave.app.ui.components.formatMillis
import com.simpwave.app.ui.theme.GlassMarquee
import com.simpwave.app.ui.theme.LyricsState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Kit de hardware compartilhado pelos 45 players. Cada interface monta estes
 * componentes em uma topologia própria (não é um template único).
 */

@Composable
fun PlayerTopBar(
    title: String,
    accent: Color,
    callbacks: PlayerCallbacks,
    modifier: Modifier = Modifier,
    titleColor: Color = accent,
    showMinimize: Boolean = true,
    showActions: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showMinimize) {
            IconButton(onClick = callbacks.onDismiss, modifier = Modifier.size(40.dp)) {
                Icon(
                    Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Minimizar",
                    tint = titleColor
                )
            }
        }
        Text(
            text = title,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.4.sp,
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        )
        if (showActions) {
            IconButton(onClick = callbacks.onOpenLyrics, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Rounded.Lyrics, contentDescription = "Letras", tint = accent, modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = callbacks.onOpenEqualizer, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Rounded.Equalizer, contentDescription = "Audio FX", tint = accent, modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = callbacks.onOpenQueue, modifier = Modifier.size(38.dp)) {
                Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Fila", tint = accent, modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
fun PlayerStatusBanner(pb: PlaybackState, callbacks: PlayerCallbacks) {
    if (pb.requiresGoogleLogin) {
        GoogleLoginRequiredBanner(onConnectGoogle = callbacks.onOpenGoogleLogin)
    }
    if (pb.isResolvingStream || pb.isBuffering) {
        Text(
            text = "Carregando áudio...",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = Color(0xFFFBBF24),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
        )
    }
    pb.errorMessage?.takeIf { !pb.requiresGoogleLogin }?.let { msg ->
        Text(
            text = msg,
            fontSize = 10.sp,
            color = Color(0xFFF87171),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
        )
    }
}

/**
 * Barra de progresso seekable desenhada em Canvas (controle total de altura,
 * cantos e cores), com drag horizontal e tap para pular.
 */
@Composable
fun PlayerSeekBar(
    positionMs: Long,
    durationMs: Long,
    accent: Color,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier,
    inactiveColor: Color = Color.White.copy(alpha = 0.16f),
    textColor: Color = Color.White.copy(alpha = 0.65f),
    barHeight: Dp = 5.dp,
    square: Boolean = false,
    showTimes: Boolean = true,
    showThumb: Boolean = true
) {
    val safeDuration = durationMs.coerceAtLeast(1L)
    var dragFraction by remember { mutableStateOf<Float?>(null) }
    val baseFraction = (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    val fraction = dragFraction ?: baseFraction

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((barHeight + 16.dp).coerceAtLeast(24.dp))
                .pointerInput(safeDuration) {
                    detectTapGestures { offset ->
                        val f = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onSeekTo((f * safeDuration).toLong())
                    }
                }
                .pointerInput(safeDuration) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            dragFraction?.let { f -> onSeekTo((f * safeDuration).toLong()) }
                            dragFraction = null
                        },
                        onDragCancel = { dragFraction = null },
                        onHorizontalDrag = { change, delta ->
                            change.consume()
                            dragFraction = ((dragFraction ?: baseFraction) + delta / size.width.toFloat())
                                .coerceIn(0f, 1f)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(barHeight)) {
                val h = size.height
                if (square) {
                    drawRect(color = inactiveColor, size = size)
                    drawRect(color = accent, size = Size(size.width * fraction, h))
                } else {
                    drawRoundRect(
                        color = inactiveColor,
                        cornerRadius = CornerRadius(h / 2f, h / 2f),
                        size = size
                    )
                    drawRoundRect(
                        color = accent,
                        cornerRadius = CornerRadius(h / 2f, h / 2f),
                        size = Size(size.width * fraction, h)
                    )
                }
            }
            if (showThumb) {
                Canvas(modifier = Modifier.fillMaxWidth().height(14.dp)) {
                    val x = (size.width * fraction).coerceIn(4f, size.width - 4f)
                    drawCircle(color = accent.copy(alpha = 0.25f), radius = 7f, center = Offset(x, size.height / 2f))
                    drawCircle(color = accent, radius = 4f, center = Offset(x, size.height / 2f))
                }
            }
        }
        if (showTimes) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatMillis(positionMs), fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = textColor)
                Text(formatMillis(durationMs), fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = textColor)
            }
        }
    }
}

@Composable
fun PlayerTransport(
    callbacks: PlayerCallbacks,
    isPlaying: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    container: Color = Color.White.copy(alpha = 0.08f),
    iconTint: Color = Color.White,
    playSize: Dp = 56.dp,
    playContainer: Color = accent,
    playIconTint: Color = Color.Black,
    shape: Shape = CircleShape,
    showShuffleRepeat: Boolean = true,
    shuffleEnabled: Boolean = false,
    repeatMode: PlaybackRepeatMode = PlaybackRepeatMode.OFF
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showShuffleRepeat) {
            TransportIcon(
                icon = Icons.Rounded.Shuffle,
                description = "Aleatório",
                tint = if (shuffleEnabled) accent else iconTint.copy(alpha = 0.55f),
                size = 42.dp,
                onClick = callbacks.onToggleShuffle
            )
        }
        TransportIcon(
            icon = Icons.Rounded.SkipPrevious,
            description = "Anterior",
            tint = iconTint,
            size = 46.dp,
            onClick = callbacks.onPrevious
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(playSize)
                .shadow(8.dp, shape)
                .clip(shape)
                .background(playContainer)
                .border(1.dp, Color.White.copy(alpha = 0.24f), shape)
                .clickable(onClick = callbacks.onTogglePlayPause),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Pausar" else "Tocar",
                tint = playIconTint,
                modifier = Modifier.size(playSize * 0.48f)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        TransportIcon(
            icon = Icons.Rounded.SkipNext,
            description = "Próxima",
            tint = iconTint,
            size = 46.dp,
            onClick = callbacks.onNext
        )
        if (showShuffleRepeat) {
            TransportIcon(
                icon = if (repeatMode == PlaybackRepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                description = "Repetir",
                tint = if (repeatMode != PlaybackRepeatMode.OFF) accent else iconTint.copy(alpha = 0.55f),
                size = 42.dp,
                onClick = callbacks.onCycleRepeat
            )
        }
    }
}

@Composable
private fun TransportIcon(
    icon: ImageVector,
    description: String,
    tint: Color,
    size: Dp,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick, modifier = Modifier.size(size)) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(size * 0.52f))
    }
}

@Composable
fun HardwareKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = Color(0xFFD4D4D8),
    contentColor: Color = Color(0xFF18181B),
    shape: Shape = RoundedCornerShape(6.dp),
    icon: ImageVector? = null,
    pressedOffset: Dp = 3.dp,
    border: Color = Color.Black.copy(alpha = 0.35f),
    fontSize: Int = 9
) {
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .shadow(pressedOffset, shape)
            .clip(shape)
            .background(container)
            .border(1.dp, border, shape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (icon != null) {
                Icon(icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(16.dp))
            }
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize.sp,
                color = contentColor,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Equalizador animado (CSS AnimatedEqBars): 0.8s, pausa em 18%.
 */
@Composable
fun EqBars(
    count: Int,
    color: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    secondaryColor: Color = color,
    gapRatio: Float = 0.55f
) {
    val transition = rememberInfiniteTransition(label = "eqBars")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eqPhase"
    )
    Canvas(modifier = modifier) {
        val gap = (size.width / (count * (1f + gapRatio) + gapRatio)).coerceAtLeast(1.5f)
        val barW = ((size.width - gap * (count - 1)) / count).coerceAtLeast(1f)
        for (i in 0 until count) {
            val amp = if (isPlaying) {
                (0.18f + 0.82f * abs(sin(phase * (1.1f + (i % 4) * 0.18f) + i * 0.55f))).coerceIn(0.08f, 1f)
            } else {
                0.18f
            }
            val h = size.height * amp
            drawRoundRect(
                color = if (i % 2 == 0) color else secondaryColor,
                topLeft = Offset(i * (barW + gap), size.height - h),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}

@Composable
fun LedMeter(
    segments: Int,
    accent: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    offColor: Color = accent.copy(alpha = 0.14f),
    square: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "ledMeter")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ledPhase"
    )
    val active = if (isPlaying) (segments * (0.35f + phase * 0.62f)).toInt().coerceIn(1, segments) else 0
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(segments) { i ->
            val on = i < active
            val segColor = when {
                i >= segments - 2 -> Color(0xFFF43F5E)
                i >= segments - 5 -> Color(0xFFFBBF24)
                else -> accent
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(7.dp)
                    .clip(if (square) RoundedCornerShape(0.dp) else RoundedCornerShape(1.dp))
                    .background(if (on) segColor else offColor)
            )
        }
    }
}

@Composable
fun CassetteReel(
    size: Dp,
    isPlaying: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    hubColor: Color = Color(0xFFF4EBD9)
) {
    val transition = rememberInfiniteTransition(label = "reel")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = -360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "reelSpin"
    )
    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer { rotationZ = if (isPlaying) rotation else 0f }
    ) {
        val r = this.size.minDimension / 2f
        drawCircle(color = hubColor.copy(alpha = 0.32f), radius = r)
        drawCircle(color = accent.copy(alpha = 0.55f), radius = r * 0.88f, style = Stroke(width = 2f))
        drawCircle(color = hubColor, radius = r * 0.62f)
        drawCircle(color = Color(0xFF27272A), radius = r * 0.20f)
        repeat(6) { i ->
            val angle = (i * 60f) * PI.toFloat() / 180f
            val inner = Offset(center.x + cos(angle) * r * 0.22f, center.y + sin(angle) * r * 0.22f)
            val outer = Offset(center.x + cos(angle) * r * 0.58f, center.y + sin(angle) * r * 0.58f)
            drawLine(color = accent.copy(alpha = 0.7f), start = inner, end = outer, strokeWidth = 2.2f, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun VinylDisc(
    size: Dp,
    artworkUrl: String?,
    isPlaying: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    labelFraction: Float = 0.38f
) {
    val transition = rememberInfiniteTransition(label = "vinyl")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinylSpin"
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { rotationZ = if (isPlaying) rotation else 0f },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            drawCircle(Color(0xFF0B0B0C), radius = r)
            drawCircle(Color(0xFF27272A), radius = r, style = Stroke(width = 3f))
            var groove = r * 0.92f
            while (groove > r * 0.44f) {
                drawCircle(Color.White.copy(alpha = 0.045f), radius = groove, style = Stroke(width = 1f))
                groove -= r * 0.055f
            }
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.12f), Color.Transparent, Color.Transparent)
                ),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = true
            )
            drawCircle(accent.copy(alpha = 0.20f), radius = r * labelFraction)
        }
        ArtworkThumbnail(
            url = artworkUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(labelFraction),
            cornerRadius = 100
        )
        Canvas(modifier = Modifier.fillMaxSize(labelFraction * 0.22f)) {
            drawCircle(Color(0xFF09090B), radius = this.size.minDimension / 2f)
            drawCircle(Color(0xFFE4E4E7), radius = this.size.minDimension * 0.12f)
        }
    }
}

@Composable
fun SpeakerCircle(
    size: Dp,
    isPlaying: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "speaker")
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(540, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speakerPulse"
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { scaleX = if (isPlaying) pulse else 1f; scaleY = if (isPlaying) pulse else 1f }
        ) {
            val r = this.size.minDimension / 2f
            drawCircle(Color(0xFF18181B), radius = r)
            drawCircle(Color(0xFF3F3F46), radius = r * 0.92f, style = Stroke(width = 4f))
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF3F3F46), Color(0xFF18181B), Color(0xFF09090B)),
                    center = center,
                    radius = r
                ),
                radius = r * 0.82f
            )
            drawCircle(Color(0xFF27272A), radius = r * 0.46f)
            drawCircle(accent.copy(alpha = 0.75f), radius = r * 0.46f, style = Stroke(width = 2f))
            drawCircle(Color(0xFF09090B), radius = r * 0.26f)
        }
    }
}

@Composable
fun HardwareKnob(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    degrees: Float = 0f,
    onClick: (() -> Unit)? = null
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(size)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFE4E4E7), Color(0xFF71717A), Color(0xFF27272A), Color(0xFFA1A1AA))
                    )
                )
                .border(2.dp, Color.Black.copy(alpha = 0.5f), CircleShape)
                .graphicsLayer { rotationZ = degrees }
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(Color.Black.copy(alpha = 0.16f), radius = this.size.minDimension * 0.40f)
                drawCircle(Color.White.copy(alpha = 0.32f), radius = this.size.minDimension * 0.28f)
                drawLine(
                    color = accent,
                    start = Offset(center.x, this.size.height * 0.14f),
                    end = Offset(center.x, this.size.height * 0.36f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
        }
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = accent.copy(alpha = 0.9f),
            modifier = Modifier.padding(top = 3.dp)
        )
    }
}

@Composable
fun QueuePanel(
    queue: List<Track>,
    currentIndex: Int,
    accent: Color,
    onSkipToIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White,
    mutedColor: Color = Color.White.copy(alpha = 0.55f),
    surface: Color = Color.White.copy(alpha = 0.04f),
    header: String = "FILA",
    square: Boolean = false,
    showIndex: Boolean = true
) {
    Column(
        modifier = modifier
            .clip(if (square) RoundedCornerShape(0.dp) else RoundedCornerShape(10.dp))
            .background(surface)
            .padding(8.dp)
    ) {
        Text(
            text = "$header (${queue.size})",
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = accent,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            itemsIndexed(queue) { index, item ->
                val active = index == currentIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(if (square) RoundedCornerShape(0.dp) else RoundedCornerShape(5.dp))
                        .background(if (active) accent.copy(alpha = 0.22f) else Color.Transparent)
                        .clickable { onSkipToIndex(index) }
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showIndex) {
                        Text(
                            text = (index + 1).toString().padStart(2, '0'),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            color = if (active) accent else mutedColor,
                            modifier = Modifier.width(22.dp)
                        )
                    }
                    Text(
                        text = item.title,
                        fontSize = 10.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        color = if (active) textColor else textColor.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = item.formattedDuration,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp,
                        color = mutedColor
                    )
                }
            }
        }
    }
}

@Composable
fun InlineLyricsPanel(
    lyricsState: LyricsState,
    positionMs: Long,
    offsetMs: Long,
    accent: Color,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White,
    mutedColor: Color = Color.White.copy(alpha = 0.42f),
    surface: Color = Color.White.copy(alpha = 0.04f),
    square: Boolean = false,
    header: String = "LETRAS"
) {
    val lines = remember(lyricsState.lyrics) {
        lyricsState.lyrics?.lines?.filter { it.timestampMs != null }.orEmpty()
    }
    val activeIndex = remember(lines, positionMs, offsetMs) {
        val effective = positionMs - offsetMs
        lines.indexOfLast { (it.timestampMs ?: 0L) <= effective }
    }
    val listState = rememberLazyListState()
    LaunchedEffect(activeIndex) {
        if (activeIndex in lines.indices) {
            listState.animateScrollToItem(activeIndex)
        }
    }

    Column(
        modifier = modifier
            .clip(if (square) RoundedCornerShape(0.dp) else RoundedCornerShape(10.dp))
            .background(surface)
            .padding(8.dp)
    ) {
        Text(
            text = header,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = accent,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        if (lines.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (lyricsState.isLoading) "Buscando letra..." else "Sem letra sincronizada",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = mutedColor
                )
            }
        } else {
            LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                itemsIndexed(lines) { index, line ->
                    val active = index == activeIndex
                    Text(
                        text = line.text.ifBlank { "♪" },
                        fontSize = if (active) 12.sp else 10.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        color = if (active) textColor else mutedColor,
                        lineHeight = 15.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (active) accent.copy(alpha = 0.16f) else Color.Transparent)
                            .clickable {
                                line.timestampMs?.let { onSeekTo((it + offsetMs).coerceAtLeast(0L)) }
                            }
                            .padding(horizontal = 5.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerAlbumArt(
    track: Track,
    size: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Int = 14,
    borderColor: Color? = null
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius.dp))
            .then(
                if (borderColor != null) Modifier.border(1.5.dp, borderColor, RoundedCornerShape(cornerRadius.dp))
                else Modifier
            )
    ) {
        ArtworkThumbnail(
            url = track.thumbnailUrl,
            contentDescription = track.title,
            modifier = Modifier.fillMaxSize(),
            cornerRadius = cornerRadius
        )
    }
}

@Composable
fun TitleMarquee(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    fontSize: Int = 12
) {
    GlassMarquee(
        text = text,
        color = color,
        modifier = modifier,
        fontSize = fontSize,
        fontFamily = FontFamily.Monospace
    )
}

@Composable
fun ProgressRing(
    fraction: Float,
    accent: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 6.dp
) {
    Canvas(modifier = modifier) {
        val stroke = strokeWidth.toPx()
        drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawArc(
            color = accent,
            startAngle = -90f,
            sweepAngle = 360f * fraction.coerceIn(0f, 1f),
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun WaveformStrip(
    fraction: Float,
    accent: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    bars: Int = 36
) {
    val transition = rememberInfiniteTransition(label = "waveform")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    Canvas(modifier = modifier) {
        val barW = size.width / (bars * 1.7f)
        val gap = (size.width - barW * bars) / (bars - 1).coerceAtLeast(1)
        for (i in 0 until bars) {
            val base = 0.24f + 0.52f * abs(sin(i * 0.63f))
            val wobble = if (isPlaying) 0.22f * abs(sin(phase * 1.4f + i * 0.35f)) else 0f
            val h = size.height * (base + wobble).coerceIn(0.08f, 1f)
            val played = (i.toFloat() / bars) <= fraction
            drawRoundRect(
                color = if (played) accent else accent.copy(alpha = 0.22f),
                topLeft = Offset(i * (barW + gap), (size.height - h) / 2f),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}

@Composable
fun CrtScanlines(
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    alpha: Float = 0.22f,
    spacing: Dp = 3.dp
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val step = spacing.toPx().coerceAtLeast(2f)
        var y = 0f
        while (y < size.height) {
            drawLine(color = color.copy(alpha = alpha), start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 1f)
            y += step
        }
    }
}

@Composable
fun DotMatrixGrid(
    modifier: Modifier = Modifier,
    rows: Int = 3,
    columns: Int = 18,
    color: Color = Color.Black.copy(alpha = 0.4f)
) {
    Canvas(modifier = modifier) {
        val dx = size.width / columns
        val dy = size.height / rows
        for (r in 0 until rows) {
            for (c in 0 until columns) {
                drawCircle(color = color, radius = (dx * 0.18f).coerceAtMost(2.2f), center = Offset(dx * (c + 0.5f), dy * (r + 0.5f)))
            }
        }
    }
}

@Composable
fun KeyboardKey(
    note: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sharp: Boolean = false
) {
    Box(
        modifier = modifier
            .height(if (sharp) 42.dp else 58.dp)
            .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
            .background(if (active) accent else if (sharp) Color(0xFF18181B) else Color(0xFFF4F4F5))
            .border(1.dp, Color.Black.copy(alpha = 0.4f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.BottomCenter
    ) {
        Text(
            text = note,
            fontFamily = FontFamily.Monospace,
            fontSize = 7.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) Color.Black else if (sharp) Color(0xFFE4E4E7) else Color(0xFF18181B),
            modifier = Modifier.padding(bottom = 3.dp)
        )
    }
}

@Composable
fun FlipCardDigit(
    value: String,
    accent: Color,
    background: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = accent
        )
        Canvas(modifier = Modifier.fillMaxWidth().height(1.dp).align(Alignment.Center)) {
            drawLine(Color.Black.copy(alpha = 0.75f), Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 2f)
            drawLine(Color.White.copy(alpha = 0.12f), Offset(0f, 2f), Offset(size.width, 2f), strokeWidth = 1f)
        }
    }
}

@Composable
fun KazooFace(
    accent: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "buddy")
    val hop by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "buddyHop"
    )
    Canvas(
        modifier = modifier.graphicsLayer {
            translationY = if (isPlaying) -hop * 7f * density else 0f
            scaleX = if (isPlaying) 1f + hop * 0.05f else 1f
            scaleY = if (isPlaying) 1f + hop * 0.05f else 1f
        }
    ) {
        val r = this.size.minDimension * 0.34f
        drawCircle(Color.White, radius = r, center = Offset(center.x, center.y + r * 0.15f))
        drawCircle(accent.copy(alpha = 0.65f), radius = r, center = Offset(center.x, center.y + r * 0.15f), style = Stroke(width = 3f))
        drawCircle(Color(0xFF1F2937), radius = r * 0.10f, center = Offset(center.x - r * 0.34f, center.y + r * 0.05f))
        drawCircle(Color(0xFF1F2937), radius = r * 0.10f, center = Offset(center.x + r * 0.34f, center.y + r * 0.05f))
        drawCircle(accent.copy(alpha = 0.35f), radius = r * 0.14f, center = Offset(center.x - r * 0.52f, center.y + r * 0.34f))
        drawCircle(accent.copy(alpha = 0.35f), radius = r * 0.14f, center = Offset(center.x + r * 0.52f, center.y + r * 0.34f))
        val smile = Path().apply {
            moveTo(center.x - r * 0.20f, center.y + r * 0.28f)
            quadraticBezierTo(center.x, center.y + r * 0.48f, center.x + r * 0.20f, center.y + r * 0.28f)
        }
        drawPath(smile, Color(0xFF1F2937), style = Stroke(width = 3f, cap = StrokeCap.Round))
        val earLeft = Path().apply {
            moveTo(center.x - r * 0.60f, center.y - r * 0.55f)
            lineTo(center.x - r * 0.38f, center.y - r * 1.05f)
            lineTo(center.x - r * 0.16f, center.y - r * 0.58f)
            close()
        }
        val earRight = Path().apply {
            moveTo(center.x + r * 0.60f, center.y - r * 0.55f)
            lineTo(center.x + r * 0.38f, center.y - r * 1.05f)
            lineTo(center.x + r * 0.16f, center.y - r * 0.58f)
            close()
        }
        drawPath(earLeft, Color.White)
        drawPath(earRight, Color.White)
        drawPath(earLeft, accent.copy(alpha = 0.65f), style = Stroke(width = 3f))
        drawPath(earRight, accent.copy(alpha = 0.65f), style = Stroke(width = 3f))
    }
}

@Composable
fun StatusDot(active: Boolean, color: Color, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "statusDot")
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotPulse"
    )
    Box(
        modifier = modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(if (active) color.copy(alpha = pulse) else color.copy(alpha = 0.18f))
    )
}

@Composable
fun TurntableArm(
    playing: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val angle by animateFloatAsState(
        targetValue = if (playing) 24f else 2f,
        animationSpec = tween(700),
        label = "tonearm"
    )
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(listOf(Color(0xFFFDE68A), Color(0xFFB45309), Color(0xFF78350F)))
                )
                .border(2.dp, accent.copy(alpha = 0.5f), CircleShape)
        )
        Box(
            modifier = Modifier
                .padding(start = 30.dp, top = 16.dp)
                .width(148.dp)
                .height(6.dp)
                .graphicsLayer {
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                    rotationZ = angle
                }
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFFE4E4E7), Color(0xFF71717A), Color(0xFFD4D4D8))),
                    RoundedCornerShape(3.dp)
                )
        )
        Box(
            modifier = Modifier
                .padding(start = 168.dp, top = 8.dp)
                .size(width = 24.dp, height = 20.dp)
                .graphicsLayer {
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                    rotationZ = angle
                }
                .background(Color(0xFF27272A), RoundedCornerShape(3.dp))
                .border(1.dp, Color(0xFFA1A1AA), RoundedCornerShape(3.dp))
        )
    }
}

@Composable
fun PlayerActionChip(
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    square: Boolean = false
) {
    Box(
        modifier = modifier
            .clip(if (square) RoundedCornerShape(0.dp) else RoundedCornerShape(50))
            .background(if (active) accent else Color.White.copy(alpha = 0.06f))
            .border(1.dp, if (active) accent else Color.White.copy(alpha = 0.18f), if (square) RoundedCornerShape(0.dp) else RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) Color.Black else accent,
            maxLines = 1
        )
    }
}

@Composable
fun RowScope.MiniLabel(text: String, color: Color) {
    Text(
        text = text,
        fontFamily = FontFamily.Monospace,
        fontSize = 8.sp,
        letterSpacing = 0.8.sp,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun EmptyQueueHint(color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = color.copy(alpha = 0.5f), modifier = Modifier.size(28.dp))
        Text(
            text = "Fila vazia",
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            color = color.copy(alpha = 0.55f)
        )
    }
}

@Composable
fun MiniPlayerFooter(
    pb: PlaybackState,
    accent: Color,
    callbacks: PlayerCallbacks,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White
) {
    val track = pb.currentTrack ?: return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlayerAlbumArt(track = track, size = 38.dp, cornerRadius = 8)
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(track.title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, fontSize = 9.sp, color = textColor.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onClick = callbacks.onTogglePlayPause, modifier = Modifier.size(36.dp)) {
            Icon(
                if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = accent
            )
        }
        IconButton(onClick = callbacks.onNext, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = textColor)
        }
    }
}

@Suppress("unused")
@Composable
private fun PlayerKitPreviewGuard(lines: List<LyricLine>) = lines.size
