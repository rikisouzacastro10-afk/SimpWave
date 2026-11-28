package com.simpwave.app.ui.screens.players

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpwave.app.model.AppUiTheme
import com.simpwave.app.ui.components.ArtworkThumbnail
import com.simpwave.app.ui.components.GoogleLoginRequiredBanner
import com.simpwave.app.ui.components.PlayerCallbacks
import com.simpwave.app.ui.components.SpectrumVisualizer
import com.simpwave.app.ui.components.Tactile3DButton
import com.simpwave.app.ui.components.formatMillis
import com.simpwave.app.ui.components.rememberAudioMotion
import com.simpwave.app.ui.theme.ThemeEngineState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RetroPlayerDispatcher(
    theme: AppUiTheme,
    engineState: ThemeEngineState,
    callbacks: PlayerCallbacks
) {
    when (theme) {
        AppUiTheme.WINAMP_CLASSIC -> WinampClassicPlayer(engineState, callbacks)
        AppUiTheme.WALKMAN_CASSETTE -> WalkmanCassettePlayer(engineState, callbacks)
        AppUiTheme.VINYL_TURNTABLE -> VinylTurntablePlayer(engineState, callbacks)
        AppUiTheme.BOOMBOX_80S -> Boombox80sPlayer(engineState, callbacks)
        AppUiTheme.VALVE_RADIO_VFD -> ValveRadioVfdPlayer(engineState, callbacks)
        AppUiTheme.VAPORWAVE_CRT -> VaporwaveCrtPlayer(engineState, callbacks)
        AppUiTheme.REEL_TO_REEL -> ReelToReelPlayer(engineState, callbacks)
        AppUiTheme.JUKEBOX_NEON -> JukeboxNeonPlayer(engineState, callbacks)
        AppUiTheme.MINIDISC_CYBER -> MiniDiscCyberPlayer(engineState, callbacks)
        AppUiTheme.CRT_OSCILLOSCOPE -> CrtOscilloscopePlayer(engineState, callbacks)
        else -> WinampClassicPlayer(engineState, callbacks)
    }
}

@Composable
private fun RetroHardwareHeader(
    title: String,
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
            Text(
                text = title,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = accent
            )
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
 * RETRO 1: Winamp 2.9 Classic
 */
@Composable
private fun WinampClassicPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1D24))
            .padding(12.dp)
    ) {
        RetroHardwareHeader("WINAMP 2.91 • SIMPWAVE", Color(0xFF22C55E), callbacks, pb.requiresGoogleLogin)

        // Top Main Window
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF282D38),
            border = BorderStroke(2.dp, Color(0xFF525866)),
            shape = RoundedCornerShape(4.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0A0D10))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "SIMPWAVE WINAMP *** ${track.title} - ${track.artist} ***",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = Color(0xFF4ADE80),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(66.dp)
                            .background(Color.Black)
                            .border(1.dp, Color(0xFF4ADE80).copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = formatMillis(pb.positionMs),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color(0xFF22C55E)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    SpectrumVisualizer(
                        barCount = 16,
                        isPlaying = pb.isPlaying,
                        primaryColor = Color(0xFF22C55E),
                        secondaryColor = Color(0xFFEAB308),
                        segmented = true,
                        modifier = Modifier
                            .weight(1f)
                            .height(66.dp)
                            .background(Color.Black)
                            .padding(4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = progress,
                    onValueChange = { callbacks.onSeekTo((it * duration).toLong()) },
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFFEAB308),
                        activeTrackColor = Color(0xFF22C55E)
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Tactile3DButton(onClick = callbacks.onPrevious, containerColor = Color(0xFF3A4150), modifier = Modifier.weight(1f)) {
                        Text("|<", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                    Tactile3DButton(onClick = callbacks.onTogglePlayPause, containerColor = Color(0xFF3A4150), modifier = Modifier.weight(1f)) {
                        Text(if (pb.isPlaying) "||" else "|>", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color(0xFF4ADE80))
                    }
                    Tactile3DButton(onClick = callbacks.onNext, containerColor = Color(0xFF3A4150), modifier = Modifier.weight(1f)) {
                        Text(">|", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom Winamp Playlist Editor Window
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            color = Color(0xFF0A0E12),
            border = BorderStroke(2.dp, Color(0xFF525866)),
            shape = RoundedCornerShape(4.dp)
        ) {
            LazyColumn(modifier = Modifier.padding(8.dp)) {
                itemsIndexed(pb.queue) { idx, item ->
                    val current = idx == pb.currentIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (current) Color(0xFF1D4ED8) else Color.Transparent)
                            .clickable { callbacks.onSkipToQueueIndex(idx) }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${idx + 1}. ${item.artist} - ${item.title}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = if (current) Color.White else Color(0xFF4ADE80),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = item.formattedDuration,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = Color(0xFF4ADE80)
                        )
                    }
                }
            }
        }
    }
}

/**
 * RETRO 2: Sony Walkman Cassette Player with transparent acrylic window & spinning 60 FPS spools
 */
@Composable
private fun WalkmanCassettePlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF202531), Color(0xFF11131A))))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RetroHardwareHeader("SONY WALKMAN WM-D6C", Color(0xFFF97316), callbacks, pb.requiresGoogleLogin)

        Spacer(modifier = Modifier.height(10.dp))

        // Cassette Body + Transparent Window Canvas
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF2C3240),
            border = BorderStroke(2.dp, Color(0xFF64748B))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("TYPE IV METAL • DOLBY NR", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFFF97316))
                    Text(
                        text = "CNT %04d".format((pb.positionMs / 1000L).toInt()),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color(0xFFE2E8F0)
                    )
                }

                // Cassette Shell + Rotating Reels
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF171A21))
                        .border(2.dp, Color(0xFF475569), RoundedCornerShape(14.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val leftCenter = Offset(w * 0.28f, h * 0.50f)
                        val rightCenter = Offset(w * 0.72f, h * 0.50f)

                        // Tape ribbon inside window
                        drawRect(
                            color = Color(0xFF3E2723),
                            topLeft = Offset(w * 0.16f, h * 0.28f),
                            size = Size(w * 0.68f, h * 0.44f)
                        )
                        // Transparent acrylic window highlight
                        drawLine(
                            color = Color.White.copy(alpha = 0.18f),
                            start = Offset(w * 0.15f, h * 0.15f),
                            end = Offset(w * 0.45f, h * 0.85f),
                            strokeWidth = 24f
                        )

                        listOf(leftCenter, rightCenter).forEach { c ->
                            drawCircle(color = Color(0xFF0F1117), radius = 58f, center = c)
                            drawCircle(color = Color(0xFFE2E8F0), radius = 34f, center = c)
                            rotate(degrees = motion.spinDegrees, pivot = c) {
                                for (tooth in 0 until 6) {
                                    val ang = tooth * 60f * (PI / 180f).toFloat()
                                    drawLine(
                                        color = Color(0xFFF97316),
                                        start = Offset(c.x + cos(ang) * 14f, c.y + sin(ang) * 14f),
                                        end = Offset(c.x + cos(ang) * 32f, c.y + sin(ang) * 32f),
                                        strokeWidth = 6f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                            drawCircle(color = Color(0xFF1E293B), radius = 14f, center = c)
                        }
                    }
                    // Cassette Paper Label overlay
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp),
                        color = Color(0xFFFDF4E3),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${track.title} — ${track.artist}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                Slider(
                    value = progress,
                    onValueChange = { callbacks.onSeekTo((it * duration).toLong()) },
                    colors = SliderDefaults.colors(thumbColor = Color(0xFFF97316), activeTrackColor = Color(0xFFF97316))
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Raised Mechanical Walkman Push-Keys
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Tactile3DButton(onClick = callbacks.onPrevious, containerColor = Color(0xFF94A3B8), modifier = Modifier.weight(1f), elevationDp = 8.dp) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "REW", tint = Color.Black)
            }
            Tactile3DButton(onClick = callbacks.onTogglePlayPause, containerColor = Color(0xFFF97316), modifier = Modifier.weight(1.4f), elevationDp = 8.dp) {
                Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "PLAY", tint = Color.Black, modifier = Modifier.size(30.dp))
            }
            Tactile3DButton(onClick = callbacks.onNext, containerColor = Color(0xFF94A3B8), modifier = Modifier.weight(1f), elevationDp = 8.dp) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "FF", tint = Color.Black)
            }
        }
    }
}

/**
 * RETRO 3: Turntable Hi-Fi 33 RPM (Spinning vinyl disc + artwork label + articulated tonearm)
 */
@Composable
private fun VinylTurntablePlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)
    val tonearmAngle by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pb.isPlaying) 24f else 4f,
        label = "tonearm"
    )
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1410))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RetroHardwareHeader("TECHNICS SL-1200 HI-FI", Color(0xFFFBBF24), callbacks, pb.requiresGoogleLogin)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            // Spinning Vinyl + Grooves + Articulated Tonearm
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = center
                    val r = size.minDimension * 0.45f
                    drawCircle(color = Color(0xFF2D2722), radius = r + 14f, center = c)
                    drawCircle(color = Color(0xFF0A0A0A), radius = r, center = c)
                    for (g in 4..14 step 2) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = r * (g / 15f),
                            center = c,
                            style = Stroke(width = 1.5f)
                        )
                    }
                }
                // Rotating Center Label with Album Cover
                ArtworkThumbnail(
                    url = track.thumbnailUrl,
                    contentDescription = track.title,
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .graphicsLayer { rotationZ = motion.spinDegrees },
                    cornerRadius = 52
                )
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD4D4D8))
                )
                // Articulated Tonearm
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pivot = Offset(size.width * 0.88f, size.height * 0.16f)
                    rotate(degrees = tonearmAngle, pivot = pivot) {
                        drawLine(
                            color = Color(0xFFD4D4D8),
                            start = pivot,
                            end = Offset(size.width * 0.72f, size.height * 0.62f),
                            strokeWidth = 10f,
                            cap = StrokeCap.Round
                        )
                        drawRect(
                            color = Color(0xFFF59E0B),
                            topLeft = Offset(size.width * 0.69f, size.height * 0.60f),
                            size = Size(18f, 26f)
                        )
                    }
                    drawCircle(color = Color(0xFFA1A1AA), radius = 20f, center = pivot)
                }
            }
        }

        Text(track.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(track.artist, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFFDE68A), maxLines = 1, overflow = TextOverflow.Ellipsis)

        Slider(
            value = progress,
            onValueChange = { callbacks.onSeekTo((it * duration).toLong()) },
            colors = SliderDefaults.colors(thumbColor = Color(0xFFFBBF24), activeTrackColor = Color(0xFFD97706))
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Tactile3DButton(onClick = callbacks.onPrevious, containerColor = Color(0xFF2D251E)) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior")
            }
            Tactile3DButton(onClick = callbacks.onTogglePlayPause, containerColor = Color(0xFFD97706), shape = CircleShape) {
                Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play/Pause", tint = Color.Black, modifier = Modifier.size(32.dp))
            }
            Tactile3DButton(onClick = callbacks.onNext, containerColor = Color(0xFF2D251E)) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima")
            }
        }
    }
}

/**
 * RETRO 4: Boombox 80s Ghettoblaster (Dual pulsing woofers + dual analog needle VU meters)
 */
@Composable
private fun Boombox80sPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF15161B))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RetroHardwareHeader("GHETTOBLASTER 1986", Color(0xFFEF4444), callbacks, pb.requiresGoogleLogin)

        // Chrome Carrying Handle
        Box(
            modifier = Modifier
                .fillMaxWidth(0.65f)
                .height(14.dp)
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF64748B), Color(0xFFE2E8F0), Color(0xFF64748B))))
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF252830),
            border = BorderStroke(3.dp, Color(0xFF94A3B8))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Dual Analog Needle VU Meters
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("L-CH", "R-CH").forEachIndexed { idx, ch ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(72.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFEF3C7))
                                .border(2.dp, Color(0xFF334155), RoundedCornerShape(8.dp))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val pivot = Offset(size.width * 0.5f, size.height * 0.92f)
                                val swing = sin(motion.phaseRad * (if (idx == 0) 2.2f else 2.6f) + idx) * (if (pb.isPlaying) 32f else 0f)
                                val angle = if (pb.isPlaying) -12f + swing else -45f
                                drawArc(
                                    color = Color(0xFFEF4444),
                                    startAngle = -140f,
                                    sweepAngle = 100f,
                                    useCenter = false,
                                    topLeft = Offset(size.width * 0.12f, size.height * 0.16f),
                                    size = Size(size.width * 0.76f, size.height * 1.1f),
                                    style = Stroke(width = 4f)
                                )
                                rotate(degrees = angle, pivot = pivot) {
                                    drawLine(
                                        color = Color(0xFF0F172A),
                                        start = pivot,
                                        end = Offset(pivot.x, size.height * 0.14f),
                                        strokeWidth = 4f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                            Text(
                                text = ch,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(4.dp)
                            )
                        }
                    }
                }

                // Dual Pulsing Woofers + Center Deck Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    WooferCone(pulse = motion.beatPulse, modifier = Modifier.size(112.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ArtworkThumbnail(url = track.thumbnailUrl, contentDescription = track.title, modifier = Modifier.size(72.dp), cornerRadius = 8)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(track.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(track.artist, fontSize = 11.sp, color = Color(0xFFCBD5E1), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    WooferCone(pulse = motion.beatPulse, modifier = Modifier.size(112.dp))
                }

                Slider(
                    value = progress,
                    onValueChange = { callbacks.onSeekTo((it * duration).toLong()) },
                    colors = SliderDefaults.colors(thumbColor = Color(0xFFEF4444), activeTrackColor = Color(0xFFEF4444))
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Tactile3DButton(onClick = callbacks.onPrevious, containerColor = Color(0xFF475569)) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior")
                    }
                    Tactile3DButton(onClick = callbacks.onTogglePlayPause, containerColor = Color(0xFFEF4444)) {
                        Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play/Pause")
                    }
                    Tactile3DButton(onClick = callbacks.onNext, containerColor = Color(0xFF475569)) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima")
                    }
                }
            }
        }
    }
}

@Composable
private fun WooferCone(pulse: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = center
        val baseR = size.minDimension * 0.45f
        val pump = pulse * 10f
        drawCircle(color = Color(0xFF090A0D), radius = baseR, center = c)
        drawCircle(color = Color(0xFF334155), radius = baseR * 0.85f + pump * 0.4f, center = c, style = Stroke(6f))
        drawCircle(color = Color(0xFF1E293B), radius = baseR * 0.62f + pump * 0.7f, center = c)
        drawCircle(color = Color(0xFFEF4444), radius = baseR * 0.25f + pump, center = c)
    }
}

/**
 * RETRO 5: Valve Radio & VFD Display (Glowing vacuum tubes + cyan VFD dot-matrix display)
 */
@Composable
private fun ValveRadioVfdPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1B110A))
            .padding(14.dp)
    ) {
        RetroHardwareHeader("TUBE AMP & VFD 1978", Color(0xFFFB923C), callbacks, pb.requiresGoogleLogin)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF2D1B10),
            border = BorderStroke(3.dp, Color(0xFFD97706))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 3 Glowing Vacuum Tubes
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0F0A07))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    repeat(3) { idx ->
                        val glow = 0.45f + motion.beatPulse * 0.55f
                        Canvas(modifier = Modifier.size(72.dp, 120.dp)) {
                            // Glass tube envelope
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.14f),
                                topLeft = Offset(10f, 8f),
                                size = Size(size.width - 20f, size.height - 16f),
                                cornerRadius = CornerRadius(24f, 24f),
                                style = Stroke(3f)
                            )
                            // Warm orange filament glow
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0xFFFF6D00).copy(alpha = glow), Color.Transparent)
                                ),
                                radius = 44f + motion.beatPulse * 14f,
                                center = Offset(size.width / 2f, size.height * (0.48f + idx * 0.03f))
                            )
                            drawLine(
                                color = Color(0xFFFFAB40),
                                start = Offset(size.width / 2f, 28f),
                                end = Offset(size.width / 2f, size.height - 24f),
                                strokeWidth = 6f
                            )
                        }
                    }
                }

                // Cyan/Green VFD Segmented Display
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF031715),
                    border = BorderStroke(1.dp, Color(0xFF2DD4BF).copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = track.title.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFF2DD4BF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${track.artist}  [${formatMillis(pb.positionMs)} / ${formatMillis(duration)}]",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = Color(0xFF5EEAD4)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        SpectrumVisualizer(
                            barCount = 20,
                            isPlaying = pb.isPlaying,
                            primaryColor = Color(0xFF2DD4BF),
                            secondaryColor = Color(0xFF14B8A6),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                        )
                    }
                }

                Slider(
                    value = progress,
                    onValueChange = { callbacks.onSeekTo((it * duration).toLong()) },
                    colors = SliderDefaults.colors(thumbColor = Color(0xFFFB923C), activeTrackColor = Color(0xFFFB923C))
                )

                // Twin Rotary Knobs + Center Play Lever
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Tactile3DButton(onClick = callbacks.onPrevious, containerColor = Color(0xFF78350F), shape = CircleShape) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = Color(0xFFFDE68A))
                    }
                    Tactile3DButton(onClick = callbacks.onTogglePlayPause, containerColor = Color(0xFFFB923C), shape = CircleShape) {
                        Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.Black, modifier = Modifier.size(32.dp))
                    }
                    Tactile3DButton(onClick = callbacks.onNext, containerColor = Color(0xFF78350F), shape = CircleShape) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = Color(0xFFFDE68A))
                    }
                }
            }
        }
    }
}

/**
 * RETRO 6: Vaporwave CRT 84 (3D moving synthwave perspective grid + striped sun + CRT scanlines)
 */
@Composable
private fun VaporwaveCrtPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF120620))
            .padding(12.dp)
    ) {
        RetroHardwareHeader("CRT SYNTHWAVE // 1984", Color(0xFFEC4899), callbacks, pb.requiresGoogleLogin)

        // CRT Monitor Screen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .border(6.dp, Color(0xFF33264A), RoundedCornerShape(24.dp))
                .background(Color(0xFF19072B))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val horizon = h * 0.56f

                // Striped Retro Sun
                drawCircle(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFACC15), Color(0xFFEC4899))),
                    radius = w * 0.25f,
                    center = Offset(w * 0.5f, horizon - w * 0.08f)
                )

                // Moving 3D Perspective Grid below horizon
                for (i in -6..6) {
                    drawLine(
                        color = Color(0xFF22D3EE).copy(alpha = 0.65f),
                        start = Offset(w * 0.5f + i * 18f, horizon),
                        end = Offset(w * 0.5f + i * 140f, h),
                        strokeWidth = 2.5f
                    )
                }
                val scroll = (motion.phaseRad / (2f * PI.toFloat()))
                for (row in 0..8) {
                    val t = ((row + scroll) / 8f).coerceIn(0f, 1f)
                    val y = horizon + (h - horizon) * (t * t)
                    drawLine(
                        color = Color(0xFFEC4899).copy(alpha = 0.65f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 2f
                    )
                }

                // CRT Scanlines
                var sy = 0f
                while (sy < h) {
                    drawLine(Color.Black.copy(alpha = 0.24f), Offset(0f, sy), Offset(w, sy), strokeWidth = 2f)
                    sy += 6f
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("VHS-HI-FI", fontFamily = FontFamily.Monospace, color = Color(0xFF22D3EE), fontWeight = FontWeight.Bold)
                    Text("PLAY ${formatMillis(pb.positionMs)}", fontFamily = FontFamily.Monospace, color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold)
                }
                ArtworkThumbnail(url = track.thumbnailUrl, contentDescription = track.title, modifier = Modifier.size(140.dp), cornerRadius = 12)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(track.title, fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artist, color = Color(0xFF22D3EE), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Slider(
            value = progress,
            onValueChange = { callbacks.onSeekTo((it * duration).toLong()) },
            colors = SliderDefaults.colors(thumbColor = Color(0xFF22D3EE), activeTrackColor = Color(0xFFEC4899))
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Tactile3DButton(onClick = callbacks.onPrevious, containerColor = Color(0xFF3B0764)) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = Color(0xFF22D3EE))
            }
            Tactile3DButton(onClick = callbacks.onTogglePlayPause, containerColor = Color(0xFFEC4899)) {
                Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play/Pause", tint = Color.White)
            }
            Tactile3DButton(onClick = callbacks.onNext, containerColor = Color(0xFF3B0764)) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = Color(0xFF22D3EE))
            }
        }
    }
}

/**
 * RETRO 7: Akai GX Reel-to-Reel Deck (Two large perforated aluminum spools spinning in sync)
 */
@Composable
private fun ReelToReelPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1C20))
            .padding(14.dp)
    ) {
        RetroHardwareHeader("AKAI GX-747 REEL DECK", Color(0xFFF59E0B), callbacks, pb.requiresGoogleLogin)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF2E323B),
            border = BorderStroke(2.dp, Color(0xFF94A3B8))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    val left = Offset(size.width * 0.27f, size.height * 0.48f)
                    val right = Offset(size.width * 0.73f, size.height * 0.48f)
                    val radius = size.minDimension * 0.36f

                    // Magnetic tape path
                    drawLine(Color(0xFF111827), Offset(left.x, left.y + radius * 0.7f), Offset(size.width * 0.5f, size.height * 0.92f), strokeWidth = 5f)
                    drawLine(Color(0xFF111827), Offset(size.width * 0.5f, size.height * 0.92f), Offset(right.x, right.y + radius * 0.7f), strokeWidth = 5f)

                    listOf(left, right).forEach { c ->
                        drawCircle(color = Color(0xFF0F172A), radius = radius * 0.95f, center = c)
                        rotate(motion.spinDegrees, pivot = c) {
                            drawCircle(color = Color(0xFFE2E8F0), radius = radius, center = c, style = Stroke(10f))
                            for (spoke in 0 until 3) {
                                val ang = spoke * 120f * (PI / 180f).toFloat()
                                drawLine(
                                    color = Color(0xFFE2E8F0),
                                    start = c,
                                    end = Offset(c.x + cos(ang) * radius, c.y + sin(ang) * radius),
                                    strokeWidth = 14f
                                )
                            }
                        }
                        drawCircle(color = Color(0xFFF59E0B), radius = 16f, center = c)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    ArtworkThumbnail(url = track.thumbnailUrl, contentDescription = track.title, modifier = Modifier.size(56.dp), cornerRadius = 8)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(track.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(track.artist, color = Color(0xFFF59E0B), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Slider(
                    value = progress,
                    onValueChange = { callbacks.onSeekTo((it * duration).toLong()) },
                    colors = SliderDefaults.colors(thumbColor = Color(0xFFF59E0B), activeTrackColor = Color(0xFFF59E0B))
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Tactile3DButton(onClick = callbacks.onPrevious, containerColor = Color(0xFF475569)) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior")
                    }
                    Tactile3DButton(onClick = callbacks.onTogglePlayPause, containerColor = Color(0xFFF59E0B)) {
                        Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.Black)
                    }
                    Tactile3DButton(onClick = callbacks.onNext, containerColor = Color(0xFF475569)) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima")
                    }
                }
            }
        }
    }
}

/**
 * RETRO 8: Jukebox Wurlitzer Neon (Cycling multicolor neon arch + A1..B4 interactive queue selector)
 */
@Composable
private fun JukeboxNeonPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)
    val neon1 = Color.hsv(((motion.spinDegrees) % 360f), 0.9f, 1f)
    val neon2 = Color.hsv(((motion.spinDegrees + 140f) % 360f), 0.9f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF160812))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RetroHardwareHeader("WURLITZER NEON 1015", neon1, callbacks, pb.requiresGoogleLogin)

        // Glowing Neon Arch Frame
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(topStart = 120.dp, topEnd = 120.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
            color = Color(0xFF220B1C),
            border = BorderStroke(5.dp, Brush.horizontalGradient(listOf(neon1, neon2, neon1)))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(6.dp))
                ArtworkThumbnail(url = track.thumbnailUrl, contentDescription = track.title, modifier = Modifier.size(136.dp), cornerRadius = 68)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(track.title, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artist, color = neon2, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                // Alphanumeric Queue Selection Keypad (A1..B3)
                val codes = listOf("A1", "A2", "A3", "B1", "B2", "B3")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    codes.chunked(3).forEachIndexed { rowIdx, rowCodes ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowCodes.forEachIndexed { colIdx, code ->
                                val qIdx = rowIdx * 3 + colIdx
                                val exists = qIdx in pb.queue.indices
                                val isCur = qIdx == pb.currentIndex
                                Tactile3DButton(
                                    onClick = { if (exists) callbacks.onSkipToQueueIndex(qIdx) },
                                    containerColor = if (isCur) neon1 else Color(0xFF3A1230),
                                    modifier = Modifier.width(80.dp)
                                ) {
                                    Text(
                                        text = code,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCur) Color.Black else Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Tactile3DButton(onClick = callbacks.onPrevious, containerColor = Color(0xFF3A1230)) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior")
                    }
                    Tactile3DButton(onClick = callbacks.onTogglePlayPause, containerColor = neon2) {
                        Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.Black)
                    }
                    Tactile3DButton(onClick = callbacks.onNext, containerColor = Color(0xFF3A1230)) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima")
                    }
                }
            }
        }
    }
}

/**
 * RETRO 9: Sony MiniDisc MZ-R90 (Spinning iridescent optical disc inside translucent cartridge)
 */
@Composable
private fun MiniDiscCyberPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A1428))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RetroHardwareHeader("SONY MINIDISC MZ-R90", Color(0xFFFB923C), callbacks, pb.requiresGoogleLogin)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF142447),
            border = BorderStroke(2.dp, Color(0xFF60A5FA).copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Translucent Cartridge + Spinning Iridescent Disc
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF1D4ED8).copy(alpha = 0.25f))
                        .border(2.dp, Color(0xFF93C5FD).copy(alpha = 0.6f), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .size(176.dp)
                            .graphicsLayer { rotationZ = motion.spinDegrees }
                    ) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFEC4899), Color(0xFF22C55E), Color(0xFF38BDF8))
                            ),
                            radius = size.minDimension * 0.48f
                        )
                        drawCircle(color = Color(0xFF0A1428), radius = size.minDimension * 0.14f)
                    }
                    ArtworkThumbnail(url = track.thumbnailUrl, contentDescription = track.title, modifier = Modifier.size(64.dp), cornerRadius = 32)
                }

                // Segmented Amber LCD Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1E140A),
                    border = BorderStroke(1.dp, Color(0xFFFB923C))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("ATRAC LP2 • ${track.title}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color(0xFFFB923C), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${track.artist} — ${formatMillis(pb.positionMs)}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFFFDBA74))
                    }
                }

                Slider(
                    value = progress,
                    onValueChange = { callbacks.onSeekTo((it * duration).toLong()) },
                    colors = SliderDefaults.colors(thumbColor = Color(0xFFFB923C), activeTrackColor = Color(0xFF60A5FA))
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Tactile3DButton(onClick = callbacks.onPrevious, containerColor = Color(0xFF1E3A8A)) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior")
                    }
                    Tactile3DButton(onClick = callbacks.onTogglePlayPause, containerColor = Color(0xFFFB923C)) {
                        Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.Black)
                    }
                    Tactile3DButton(onClick = callbacks.onNext, containerColor = Color(0xFF1E3A8A)) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima")
                    }
                }
            }
        }
    }
}

/**
 * RETRO 10: Green Phosphor P31 Analog Oscilloscope (Real-time 60 FPS multi-harmonic waveform)
 */
@Composable
private fun CrtOscilloscopePlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val motion = rememberAudioMotion(pb.isPlaying)
    val duration = pb.durationMs.coerceAtLeast(1L)
    val progress = (pb.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF131615))
            .padding(14.dp)
    ) {
        RetroHardwareHeader("TEKTRONIX P31 OSCILLOSCOPE", Color(0xFF4ADE80), callbacks, pb.requiresGoogleLogin)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF031407))
                .border(4.dp, Color(0xFF334155), RoundedCornerShape(18.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cy = h * 0.5f

                // Millimeter Graticule Grid
                for (gx in 1..7) {
                    val x = w * (gx / 8f)
                    drawLine(Color(0xFF166534).copy(alpha = 0.5f), Offset(x, 0f), Offset(x, h), strokeWidth = 1.5f)
                }
                for (gy in 1..5) {
                    val y = h * (gy / 6f)
                    drawLine(Color(0xFF166534).copy(alpha = 0.5f), Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
                }

                // Live P31 Phosphor Waveform
                val amp = if (pb.isPlaying) h * (0.18f + motion.beatPulse * 0.16f) else 4f
                val wavePath = Path().apply {
                    moveTo(0f, cy)
                    var x = 0f
                    while (x <= w) {
                        val t = (x / w) * 14f
                        val y = cy + (sin(t + motion.phaseRad * 3f) * 0.6f + sin(t * 2.3f - motion.phaseRad * 5f) * 0.4f) * amp
                        lineTo(x, y)
                        x += 6f
                    }
                }
                drawPath(wavePath, color = Color(0xFF4ADE80).copy(alpha = 0.35f), style = Stroke(width = 12f))
                drawPath(wavePath, color = Color(0xFF86EFAC), style = Stroke(width = 4f))
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                Text("CH1: ${track.title}", fontFamily = FontFamily.Monospace, color = Color(0xFF86EFAC), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("CH2: ${track.artist} • ${formatMillis(pb.positionMs)}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF4ADE80))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Slider(
            value = progress,
            onValueChange = { callbacks.onSeekTo((it * duration).toLong()) },
            colors = SliderDefaults.colors(thumbColor = Color(0xFF4ADE80), activeTrackColor = Color(0xFF22C55E))
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Tactile3DButton(onClick = callbacks.onPrevious, containerColor = Color(0xFF1E293B)) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = Color(0xFF4ADE80))
            }
            Tactile3DButton(onClick = callbacks.onTogglePlayPause, containerColor = Color(0xFF22C55E)) {
                Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.Black)
            }
            Tactile3DButton(onClick = callbacks.onNext, containerColor = Color(0xFF1E293B)) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = Color(0xFF4ADE80))
            }
        }
    }
}
