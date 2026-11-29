package com.simpwave.app.ui.theme

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.simpwave.app.model.ArtworkPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Fundo dinâmico dirigido pela capa atual:
 * - capa desfocada em crossfade de 900 ms (troca de faixa sem flicker)
 * - blobs líquidos coloridos extraídos via Palette
 * - scrim para legibilidade, scanlines CRT opcional
 * - 4 níveis de vidro líquido aplicados como véu refrativo
 */
@Composable
fun DynamicAlbumBackground(
    thumbnailUrl: String?,
    palette: ArtworkPalette,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    liquidLevel: LiquidGlassLevel = LiquidGlassLevel.MEDIUM,
    blurRadius: Dp = 46.dp,
    dim: Float = 0.58f,
    showScanlines: Boolean = false,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val phase by rememberInfiniteTransition(label = "albumBgPhase").animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(if (isPlaying) 12000 else 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "albumBgPhaseValue"
    )
    val drift by rememberInfiniteTransition(label = "albumBgDrift").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isPlaying) 7000 else 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "albumBgDriftValue"
    )

    Box(modifier = modifier.background(palette.darkVibrant.copy(alpha = 0.96f))) {
        Crossfade(
            targetState = thumbnailUrl,
            animationSpec = tween(900),
            label = "albumArtCrossfade",
            modifier = Modifier.matchParentSize()
        ) { artUrl ->
            if (artUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.radialGradient(
                                listOf(palette.dominant, palette.darkVibrant, Color.Black)
                            )
                        )
                )
            } else {
                AsyncImage(
                    model = artUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            scaleX = 1.24f + drift * 0.03f
                            scaleY = 1.24f + drift * 0.03f
                            alpha = 0.72f
                        }
                        .blur(blurRadius)
                )
            }
        }

        // Blobs líquidos orgânicos (spicy-blob-a/b/c)
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val blobA = Offset(
                x = w * (0.28f + 0.18f * sin(phase)),
                y = h * (0.30f + 0.10f * cos(phase * 0.8f))
            )
            val blobB = Offset(
                x = w * (0.76f + 0.12f * cos(phase * 0.7f)),
                y = h * (0.58f + 0.14f * sin(phase * 0.9f))
            )
            val blobC = Offset(
                x = w * (0.48f + 0.20f * sin(phase * 0.55f)),
                y = h * (0.86f + 0.08f * cos(phase))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(palette.vibrant.copy(alpha = 0.38f), Color.Transparent),
                    center = blobA,
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = blobA
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(palette.dominant.copy(alpha = 0.34f), Color.Transparent),
                    center = blobB,
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = blobB
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(palette.muted.copy(alpha = 0.48f), Color.Transparent),
                    center = blobC,
                    radius = w * 0.70f
                ),
                radius = w * 0.70f,
                center = blobC
            )
        }

        // Scrim vertical + véu de vidro líquido
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = dim * 0.58f),
                            Color.Black.copy(alpha = dim * 0.20f),
                            Color.Black.copy(alpha = dim * 0.88f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = liquidLevel.tintAlpha * 0.05f),
                            Color.Transparent,
                            palette.vibrant.copy(alpha = liquidLevel.tintAlpha * 0.06f)
                        )
                    )
                )
        )
        if (showScanlines) {
            CrtOverlay(
                scanlineAlpha = 0.10f,
                vignetteAlpha = 0.35f,
                movingBeam = true,
                beamColor = palette.vibrant
            )
        }
        content()
    }
}

/**
 * Halo pulsante da capa, usado em docks e telas LCD.
 */
@Composable
fun AlbumAura(
    palette: ArtworkPalette,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val pulse by rememberInfiniteTransition(label = "auraPulse").animateFloat(
        initialValue = 0.42f,
        targetValue = 0.86f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraAlpha"
    )
    Canvas(modifier = modifier) {
        val radius = this.size.minDimension / 2f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.vibrant.copy(alpha = if (isPlaying) pulse * 0.55f else 0.18f),
                    palette.dominant.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )
    }
}

/**
 * Onda líquida AMOLED com duas camadas de senoides defasadas.
 */
@Composable
fun LiquidWaveBackdrop(
    palette: ArtworkPalette,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    alpha: Float = 0.30f
) {
    val phase by rememberInfiniteTransition(label = "liquidWave").animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(if (isPlaying) 4200 else 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "liquidWavePhase"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val baseY = h * 0.68f
        val amp = h * (if (isPlaying) 0.055f else 0.018f)
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, h)
            lineTo(0f, baseY)
            var x = 0f
            while (x <= w) {
                lineTo(x, baseY + sin((x / w) * 4.2f + phase) * amp)
                x += 10f
            }
            lineTo(w, h)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                listOf(
                    palette.vibrant.copy(alpha = alpha),
                    palette.dominant.copy(alpha = alpha * 0.45f),
                    Color.Transparent
                )
            )
        )
        val path2 = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, h)
            lineTo(0f, baseY + amp * 0.8f)
            var x = 0f
            while (x <= w) {
                lineTo(x, baseY + amp * 0.8f + sin((x / w) * 5.4f - phase * 1.25f) * amp * 0.7f)
                x += 10f
            }
            lineTo(w, h)
            close()
        }
        drawPath(
            path = path2,
            brush = Brush.verticalGradient(
                listOf(palette.dominant.copy(alpha = alpha * 0.55f), Color.Transparent)
            )
        )
    }
}
