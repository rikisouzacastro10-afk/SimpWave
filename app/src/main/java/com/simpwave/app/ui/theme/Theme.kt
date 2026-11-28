package com.simpwave.app.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val WaveViolet = Color(0xFF8B5CF6)
val WaveVioletContainer = Color(0xFF2D1F54)
val WaveCyan = Color(0xFF00E5FF)
val WaveCyanContainer = Color(0xFF003842)
val ObsidianBg = Color(0xFF0B0B10)
val ObsidianSurface = Color(0xFF13131C)
val ObsidianSurfaceHigh = Color(0xFF1D1D2B)
val AmoledBlack = Color(0xFF000000)
val AmoledSurface = Color(0xFF0B0B0E)
val TextPrimary = Color(0xFFF3F4F8)
val TextSecondary = Color(0xFFA0A4B8)

private val SimpWaveDarkScheme = darkColorScheme(
    primary = WaveViolet,
    onPrimary = Color.White,
    primaryContainer = WaveVioletContainer,
    onPrimaryContainer = Color(0xFFE9DDFF),
    secondary = WaveCyan,
    onSecondary = Color(0xFF002026),
    secondaryContainer = WaveCyanContainer,
    onSecondaryContainer = Color(0xFFB3F7FF),
    tertiary = Color(0xFFFF6B9D),
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFF2E2F42),
    error = Color(0xFFFF5C77),
    onError = Color.White
)

private val SimpWaveAmoledScheme = SimpWaveDarkScheme.copy(
    background = AmoledBlack,
    surface = AmoledSurface,
    surfaceVariant = Color(0xFF141419)
)

private val SimpWaveTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun SimpWaveTheme(
    amoledBlack: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val baseScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val dynamic = dynamicDarkColorScheme(context)
        if (amoledBlack) dynamic.copy(background = AmoledBlack, surface = AmoledSurface) else dynamic
    } else {
        if (amoledBlack) SimpWaveAmoledScheme else SimpWaveDarkScheme
    }

    MaterialTheme(
        colorScheme = baseScheme,
        typography = SimpWaveTypography,
        content = content
    )
}
