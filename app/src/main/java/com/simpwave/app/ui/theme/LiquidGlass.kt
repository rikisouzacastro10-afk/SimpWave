package com.simpwave.app.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 5 níveis de Liquid Glass (0..4) traduzidos do CSS do sonicsynth-ref:
 * 0 = Desligado, 1 = Sutil (blur 12px), 2 = Médio (22px),
 * 3 = Intenso (34px) e 4 = Ultra (48px + refração dupla).
 * O índice ordinal corresponde exatamente ao nível 0..4 usado na interface.
 */
enum class LiquidGlassLevel(
    val label: String,
    val blurRadius: Dp,
    val tintAlpha: Float,
    val borderAlpha: Float,
    val specularAlpha: Float,
    val shadowElevation: Dp,
    val highlightAlpha: Float
) {
    OFF("Desligado", 0.dp, 0.96f, 0f, 0f, 0.dp, 0f),
    SUBTLE("Sutil", 12.dp, 0.70f, 0.20f, 0.30f, 7.dp, 0.18f),
    MEDIUM("Médio", 22.dp, 0.52f, 0.32f, 0.50f, 14.dp, 0.28f),
    INTENSE("Intenso", 34.dp, 0.34f, 0.46f, 0.72f, 20.dp, 0.40f),
    ULTRA("Ultra", 48.dp, 0.24f, 0.62f, 0.92f, 28.dp, 0.55f)
}

/**
 * Superfície de vidro líquido com tint, borda especular, brilho superior,
 * reflexo inferior e sombra colorida. Equivale às variáveis --glass-* do CSS.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    level: LiquidGlassLevel = LiquidGlassLevel.MEDIUM,
    shape: Shape = RoundedCornerShape(24.dp),
    accent: Color = Color(0xFF8B5CF6),
    tint: Color = Color(0xFF0F1523),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    // Nível 0 = Desligado: superfície plana, sem reflexos, bordas ou sombra.
    if (level == LiquidGlassLevel.OFF) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(tint.copy(alpha = 0.94f))
        ) {
            Box(modifier = Modifier.padding(contentPadding), content = content)
        }
        return
    }
    val sheen by rememberInfiniteTransition(label = "glassSheen").animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(7600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glassSheenProgress"
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = level.shadowElevation,
                shape = shape,
                ambientColor = accent.copy(alpha = 0.35f),
                spotColor = Color.Black.copy(alpha = 0.55f)
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        tint.copy(alpha = level.tintAlpha),
                        tint.copy(alpha = (level.tintAlpha * 0.72f).coerceAtLeast(0.08f)),
                        accent.copy(alpha = level.tintAlpha * 0.16f)
                    ),
                    start = Offset.Zero,
                    end = Offset.Infinite
                )
            )
            .border(
                width = if (level == LiquidGlassLevel.ULTRA) 1.5.dp else 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = level.borderAlpha),
                        accent.copy(alpha = level.borderAlpha * 0.55f),
                        Color.White.copy(alpha = level.borderAlpha * 0.35f)
                    )
                ),
                shape = shape
            )
    ) {
        // Brilho especular superior (inset 0 1px 0 rgba(255,255,255,.75))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (level == LiquidGlassLevel.ULTRA) 2.dp else 1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.White.copy(alpha = 0f),
                            Color.White.copy(alpha = level.specularAlpha),
                            Color.White.copy(alpha = 0f)
                        )
                    )
                )
        )
        // Reflexo diagonal animado
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bandWidth = size.width * 0.22f
            val startX = size.width * sheen - bandWidth
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = level.highlightAlpha * 0.20f),
                        Color.Transparent
                    ),
                    start = Offset(startX, 0f),
                    end = Offset(startX + bandWidth, size.height)
                ),
                size = size
            )
            // Reflexo inferior curvo (inset 0 -1.5px)
            drawLine(
                color = accent.copy(alpha = level.borderAlpha * 0.30f),
                start = Offset(size.width * 0.10f, size.height - 1.5f),
                end = Offset(size.width * 0.90f, size.height - 1.5f),
                strokeWidth = 1.5f,
                cap = StrokeCap.Round
            )
        }
        Box(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun LiquidGlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = Color.White,
    level: LiquidGlassLevel = LiquidGlassLevel.MEDIUM,
    size: Dp = 42.dp,
    iconSize: Dp = 21.dp
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(size)
            .shadow(level.shadowElevation / 2, CircleShape, ambientColor = accent, spotColor = Color.Black)
            .clip(CircleShape)
            .background(
                if (level == LiquidGlassLevel.OFF) {
                    Brush.radialGradient(
                        listOf(Color.Black.copy(alpha = 0.32f), Color.Black.copy(alpha = 0.32f))
                    )
                } else {
                    Brush.radialGradient(
                        listOf(
                            Color.White.copy(alpha = 0.20f + level.tintAlpha * 0.10f),
                            Color.Black.copy(alpha = 0.18f)
                        )
                    )
                }
            )
            .border(1.dp, Color.White.copy(alpha = level.borderAlpha), CircleShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = accent,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun GlassPill(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = Color.White,
    level: LiquidGlassLevel = LiquidGlassLevel.MEDIUM
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.22f))
            .border(1.dp, Color.White.copy(alpha = level.borderAlpha), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ===================== Gradientes metálicos / acrílicos =====================

fun brushedMetalBrush(
    light: Color = Color(0xFFF8FAFC),
    mid: Color = Color(0xFFCBD5E1),
    dark: Color = Color(0xFF64748B),
    horizontal: Boolean = false
): Brush = if (horizontal) {
    Brush.horizontalGradient(
        0f to dark,
        0.08f to light,
        0.22f to mid,
        0.50f to light,
        0.78f to mid,
        0.94f to dark,
        1f to light
    )
} else {
    Brush.verticalGradient(
        0f to light,
        0.14f to mid,
        0.45f to dark,
        0.62f to mid,
        0.88f to light,
        1f to dark
    )
}

fun goldMetalBrush(): Brush = Brush.linearGradient(
    0f to Color(0xFF7C4A03),
    0.14f to Color(0xFFF59E0B),
    0.30f to Color(0xFFFFF3B0),
    0.46f to Color(0xFFD97706),
    0.62f to Color(0xFFFFF8D6),
    0.80f to Color(0xFFB45309),
    1f to Color(0xFFFDE68A)
)

fun chromeMetalBrush(): Brush = Brush.linearGradient(
    0f to Color(0xFF334155),
    0.18f to Color(0xFFE2E8F0),
    0.34f to Color(0xFF94A3B8),
    0.50f to Color(0xFFF8FAFC),
    0.68f to Color(0xFF64748B),
    0.86f to Color(0xFFE2E8F0),
    1f to Color(0xFF1E293B)
)

fun acrylicGradient(tint: Color, dark: Boolean = true): Brush = Brush.verticalGradient(
    listOf(
        Color.White.copy(alpha = if (dark) 0.18f else 0.55f),
        tint.copy(alpha = 0.38f),
        Color.Black.copy(alpha = if (dark) 0.42f else 0.12f)
    )
)

fun neonBrush(color: Color): Brush = Brush.verticalGradient(
    listOf(
        color.copy(alpha = 0.95f),
        color.copy(alpha = 0.55f),
        color.copy(alpha = 0.12f)
    )
)

// ===================== Overlays CRT / scanlines / neon =====================

/**
 * Scanlines CRT + feixe de varredura animado + vinheta, equivalente a
 * @keyframes scan-beam-sweep e às texturas de tubo do CSS.
 */
@Composable
fun CrtOverlay(
    modifier: Modifier = Modifier,
    scanlineColor: Color = Color.Black,
    scanlineAlpha: Float = 0.22f,
    spacing: Dp = 3.dp,
    vignetteColor: Color = Color.Black,
    vignetteAlpha: Float = 0.55f,
    movingBeam: Boolean = true,
    beamColor: Color = Color.White
) {
    val beam by rememberInfiniteTransition(label = "crtBeam").animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beamProgress"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val step = spacing.toPx().coerceAtLeast(2f)
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = scanlineColor.copy(alpha = scanlineAlpha),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.2f
            )
            y += step
        }
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, vignetteColor.copy(alpha = vignetteAlpha)),
                center = center,
                radius = size.maxDimension * 0.68f
            )
        )
        if (movingBeam) {
            val beamY = size.height * beam
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        beamColor.copy(alpha = 0.10f),
                        beamColor.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    startY = beamY - 50f,
                    endY = beamY + 50f
                ),
                topLeft = Offset(0f, beamY - 50f),
                size = Size(size.width, 100f)
            )
        }
    }
}

@Composable
fun NeonTube(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFF43F5E),
    thickness: Dp = 4.dp,
    shape: Shape = RoundedCornerShape(50)
) {
    val pulse by rememberInfiniteTransition(label = "neonPulse").animateFloat(
        initialValue = 0.62f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "neonAlpha"
    )
    Box(
        modifier = modifier
            .border(thickness, color.copy(alpha = 0.12f * pulse), shape)
            .border((thickness * 0.6f).coerceAtLeast(1.dp), color.copy(alpha = 0.30f * pulse), shape)
            .border(1.dp, color.copy(alpha = 0.95f), shape)
    )
}

@Composable
fun LedDot(
    color: Color,
    active: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp
) {
    val pulse by rememberInfiniteTransition(label = "ledPulse").animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ledAlpha"
    )
    val alpha = if (active) pulse else 0.18f
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = this.size.minDimension / 2f
            drawCircle(color.copy(alpha = alpha * 0.30f), radius = radius * 0.95f)
            drawCircle(color.copy(alpha = alpha), radius = radius * 0.42f)
            drawCircle(Color.White.copy(alpha = alpha * 0.8f), radius = radius * 0.14f)
        }
    }
}

/**
 * VU meter analógico com escala, arco colorido e agulha animada (CSS vu-needle-dance).
 */
@Composable
fun VuMeter(
    label: String,
    accent: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    alt: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "vu$label")
    val swing by transition.animateFloat(
        initialValue = if (alt) -22f else -30f,
        targetValue = if (alt) 22f else 26f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (alt) 960 else 850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vuNeedle$label"
    )
    val needle = if (isPlaying) swing else -30f

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFFFF7D6), Color(0xFFE7D8A8), Color(0xFFC9B77E))
                    )
                )
                .border(2.dp, Color(0xFF4A3B1E), RoundedCornerShape(10.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pivot = Offset(size.width / 2f, size.height * 0.94f)
                val radius = size.minDimension * 0.78f
                for (i in 0..10) {
                    val angle = Math.toRadians((-150f + i * 30f).toDouble()).toFloat()
                    val start = Offset(
                        pivot.x + cos(angle) * radius * 0.72f,
                        pivot.y + sin(angle) * radius * 0.72f
                    )
                    val end = Offset(
                        pivot.x + cos(angle) * radius * 0.88f,
                        pivot.y + sin(angle) * radius * 0.88f
                    )
                    drawLine(
                        color = if (i >= 8) Color(0xFFDC2626) else Color(0xFF3F3218),
                        start = start,
                        end = end,
                        strokeWidth = 2.2f
                    )
                }
                drawArc(
                    color = accent.copy(alpha = 0.75f),
                    startAngle = 205f,
                    sweepAngle = 100f,
                    useCenter = false,
                    topLeft = Offset(pivot.x - radius * 0.74f, pivot.y - radius * 0.74f),
                    size = Size(radius * 1.48f, radius * 1.48f),
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.94f)
                        rotationZ = needle
                    }
            ) {
                drawLine(
                    color = Color(0xFF1C1917),
                    start = Offset(size.width / 2f, size.height * 0.94f),
                    end = Offset(size.width / 2f, size.height * 0.14f),
                    strokeWidth = 2.4f,
                    cap = StrokeCap.Round
                )
                drawCircle(Color(0xFF1C1917), radius = 4f, center = Offset(size.width / 2f, size.height * 0.94f))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = accent
        )
    }
}

/**
 * Knob físico com rotação contínua (CSS spin-slow) e indicador de posição.
 */
@Composable
fun HardwareKnob(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    rotationDegrees: Float = 0f
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(size)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(brushedMetalBrush())
                .border(2.dp, Color.Black.copy(alpha = 0.55f), CircleShape)
                .graphicsLayer { rotationZ = rotationDegrees },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = this.size.minDimension / 2f
                drawCircle(Color.Black.copy(alpha = 0.18f), radius = radius * 0.84f)
                drawCircle(Color.White.copy(alpha = 0.35f), radius = radius * 0.56f)
                drawLine(
                    color = accent,
                    start = Offset(center.x, this.size.height * 0.16f),
                    end = Offset(center.x, this.size.height * 0.40f),
                    strokeWidth = 3.4f,
                    cap = StrokeCap.Round
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = accent.copy(alpha = 0.9f)
        )
    }
}

/**
 * Marquee contínuo sem dependências experimentais.
 */
@Composable
fun GlassMarquee(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    fontSize: Int = 12,
    fontFamily: FontFamily = FontFamily.Monospace
) {
    val offset by rememberInfiniteTransition(label = "marquee").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "marqueeOffset"
    )
    Box(modifier = modifier.clip(RoundedCornerShape(3.dp))) {
        Text(
            text = text,
            color = color,
            fontSize = fontSize.sp,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .graphicsLayer { translationX = -offset * 220f }
                .padding(horizontal = 4.dp)
        )
    }
}

/**
 * Pequeno equalizador de 5 barras reutilizável em LCDs e docks.
 */
@Composable
fun MiniEqBars(
    accent: Color,
    isPlaying: Boolean,
    bars: Int = 5,
    modifier: Modifier = Modifier
) {
    val phase by rememberInfiniteTransition(label = "miniEq").animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "miniEqPhase"
    )
    Canvas(modifier = modifier) {
        val gap = size.width / (bars * 3f)
        val barW = (size.width - gap * (bars - 1)) / bars
        for (i in 0 until bars) {
            val amplitude = if (isPlaying) {
                (0.28f + 0.72f * kotlin.math.abs(sin(phase + i * 0.9f))).coerceIn(0.1f, 1f)
            } else {
                0.10f
            }
            val h = size.height * amplitude
            drawRoundRect(
                color = accent.copy(alpha = 0.45f + amplitude * 0.55f),
                topLeft = Offset(i * (barW + gap), size.height - h),
                size = Size(barW, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2, barW / 2)
            )
        }
    }
}
