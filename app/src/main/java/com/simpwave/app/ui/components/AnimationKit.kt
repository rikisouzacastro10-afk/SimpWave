package com.simpwave.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.simpwave.app.model.Track
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Immutable
data class PlayerCallbacks(
    val onDismiss: () -> Unit,
    val onTogglePlayPause: () -> Unit,
    val onNext: () -> Unit,
    val onPrevious: () -> Unit,
    val onSeekTo: (Long) -> Unit,
    val onSkipToQueueIndex: (Int) -> Unit,
    val onToggleShuffle: () -> Unit,
    val onCycleRepeat: () -> Unit,
    val onToggleLike: (Track) -> Unit,
    val onAddToPlaylist: (Track) -> Unit,
    val onOpenQueue: () -> Unit,
    val onOpenLyrics: () -> Unit,
    val onOpenEqualizer: () -> Unit,
    val onOpenSleepTimer: () -> Unit,
    val onOpenGoogleLogin: () -> Unit,
    val onAdjustLyricsOffset: (Long) -> Unit,
    val onResetLyricsOffset: () -> Unit,
    val onSetVolume: (Float) -> Unit = {}
)

data class AudioMotionState(
    val phaseRad: Float,
    val spinDegrees: Float,
    val beatPulse: Float
)

/**
 * 60 FPS continuous motion clock shared across visualizers, tape reels, vinyl platters, and waves.
 */
@Composable
fun rememberAudioMotion(isPlaying: Boolean): AudioMotionState {
    val infiniteTransition = rememberInfiniteTransition(label = "audio60fps")
    val rawPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val rawSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "discSpin"
    )
    val rawPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beatPulse"
    )

    val activeAmplitude by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.08f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "activeAmp"
    )

    return AudioMotionState(
        phaseRad = if (isPlaying) rawPhase else rawPhase * 0.15f,
        spinDegrees = if (isPlaying) rawSpin else 0f,
        beatPulse = rawPulse * activeAmplitude
    )
}

/**
 * Multi-band 60 FPS audio spectrum visualizer drawn smoothly in Compose Canvas.
 */
@Composable
fun SpectrumVisualizer(
    barCount: Int,
    isPlaying: Boolean,
    primaryColor: Color,
    secondaryColor: Color = primaryColor,
    segmented: Boolean = false,
    modifier: Modifier = Modifier
) {
    val motion = rememberAudioMotion(isPlaying)
    val activityScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.14f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "spectrumScale"
    )

    Canvas(modifier = modifier) {
        val gap = (size.width / (barCount * 3.5f)).coerceAtLeast(2f)
        val barWidth = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(2f)

        for (i in 0 until barCount) {
            val freqFactor = 1f + (i % 5) * 0.45f
            val wave1 = sin(motion.phaseRad * freqFactor + i * 0.62f)
            val wave2 = sin(motion.phaseRad * 2.1f - i * 0.37f)
            val normalized = ((abs(wave1 * 0.65f + wave2 * 0.35f) * 0.85f + 0.15f) * activityScale)
                .coerceIn(0.06f, 1f)

            val barHeight = size.height * normalized
            val x = i * (barWidth + gap)
            val topY = size.height - barHeight
            val barColor = if (i % 2 == 0) primaryColor else secondaryColor

            if (segmented) {
                val segmentHeight = (size.height / 10f).coerceAtLeast(3f)
                val segmentGap = 2.5f
                var curY = size.height - segmentHeight
                while (curY >= topY) {
                    val segRatio = 1f - (curY / size.height)
                    val segColor = if (segRatio > 0.78f) Color(0xFFEF4444) else barColor
                    drawRect(
                        color = segColor,
                        topLeft = Offset(x, curY),
                        size = Size(barWidth, segmentHeight - segmentGap)
                    )
                    curY -= segmentHeight
                }
            } else {
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, topY),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )
            }
        }
    }
}

/**
 * Tactile 3D button with spring physics depression and haptic feedback on press.
 */
@Composable
fun Tactile3DButton(
    onClick: () -> Unit,
    containerColor: Color,
    borderColor: Color = Color.White.copy(alpha = 0.25f),
    shape: Shape = RoundedCornerShape(12.dp),
    elevationDp: Dp = 4.dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "btn3dScale"
    )
    val pressOffsetY by animateFloatAsState(
        targetValue = if (pressed) elevationDp.value else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "btn3dOffset"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = pressOffsetY * density
            }
    ) {
        Surface(
            modifier = Modifier
                .clip(shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = if (pressed) 1.dp else elevationDp
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
                content = content
            )
        }
    }
}

/**
 * Direct banner button shown when YouTube requires Google login to unlock audio playback.
 */
@Composable
fun GoogleLoginRequiredBanner(
    onConnectGoogle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF2D1620),
        border = BorderStroke(1.dp, Color(0xFFF43F5E).copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "YouTube exigiu login para este áudio.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onConnectGoogle,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF43F5E),
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Rounded.AccountCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Conectar conta Google para liberar áudio", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
