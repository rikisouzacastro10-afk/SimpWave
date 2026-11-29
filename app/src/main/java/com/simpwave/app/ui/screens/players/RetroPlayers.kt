package com.simpwave.app.ui.screens.players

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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpwave.app.model.AppUiTheme
import com.simpwave.app.model.PlaybackState
import com.simpwave.app.model.RepeatMode as PlaybackRepeatMode
import com.simpwave.app.model.Track
import com.simpwave.app.ui.components.ArtworkThumbnail
import com.simpwave.app.ui.components.PlayerCallbacks
import com.simpwave.app.ui.theme.GlassMarquee
import com.simpwave.app.ui.theme.LedDot
import com.simpwave.app.ui.theme.NeonTube
import com.simpwave.app.ui.theme.ThemeEngineState
import com.simpwave.app.ui.theme.VuMeter
import com.simpwave.app.ui.theme.acrylicGradient
import com.simpwave.app.ui.theme.brushedMetalBrush
import com.simpwave.app.ui.theme.chromeMetalBrush
import com.simpwave.app.ui.theme.goldMetalBrush
import com.simpwave.app.ui.theme.neonBrush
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
        AppUiTheme.WALKMAN_CASSETTE -> RetroWalkmanPlayer(engineState, callbacks)
        AppUiTheme.TPS_L2 -> RetroTpsL2Player(engineState, callbacks)
        AppUiTheme.BOOMBOX -> RetroBoomboxPlayer(engineState, callbacks)
        AppUiTheme.WINAMP_RACK -> RetroWinampRackPlayer(engineState, callbacks)
        AppUiTheme.WINAMP_CLASSIC -> RetroWinampClassicPlayer(engineState, callbacks)
        AppUiTheme.VINYL_TURNTABLE -> RetroVinylTurntablePlayer(engineState, callbacks)
        AppUiTheme.VFD_CRT -> RetroVfdCrtPlayer(engineState, callbacks)
        AppUiTheme.TV_CRT_VHS -> RetroTvCrtVhsPlayer(engineState, callbacks)
        AppUiTheme.MINIDISC_Y2K -> RetroMiniDiscY2KPlayer(engineState, callbacks)
        AppUiTheme.MINIDISC_MZ_R50 -> RetroMiniDiscMzR50Player(engineState, callbacks)
        AppUiTheme.JUKEBOX_NEON -> RetroJukeboxPlayer(engineState, callbacks)
        AppUiTheme.REEL_TO_REEL -> RetroReelToReelPlayer(engineState, callbacks)
        AppUiTheme.OSCILLOSCOPE -> RetroOscilloscopePlayer(engineState, callbacks)
        AppUiTheme.CYBERDECK_DOS -> RetroCyberdeckPlayer(engineState, callbacks)
        AppUiTheme.DUALSCREEN_3DS -> RetroDualScreen3dsPlayer(engineState, callbacks)
        AppUiTheme.SYNTH_OP1 -> RetroSynthOp1Player(engineState, callbacks)
        AppUiTheme.FLIPCLOCK_77 -> RetroFlipClockPlayer(engineState, callbacks)
        AppUiTheme.KAWAII_TAMAGOTCHI -> RetroTamagotchiPlayer(engineState, callbacks)
        AppUiTheme.KAWAII_RADIO -> RetroKawaiiRadioPlayer(engineState, callbacks)
        AppUiTheme.PAGER_BEEPER -> RetroPagerBeeperPlayer(engineState, callbacks)
        else -> RetroWalkmanPlayer(engineState, callbacks)
    }
}

@Composable
private fun RetroVolumeSlider(
    volume: Float,
    accent: Color,
    onVolume: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
        Slider(
            value = volume,
            onValueChange = onVolume,
            modifier = Modifier
                .weight(1f)
                .height(24.dp)
                .padding(horizontal = 4.dp),
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.16f)
            )
        )
        Text(
            text = "${(volume * 100).toInt()}%",
            fontFamily = FontFamily.Monospace,
            fontSize = 8.sp,
            color = accent
        )
    }
}

// ============================== 1. WALKMAN ==============================

@Composable
private fun RetroWalkmanPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.8f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF141A24), Color(0xFF0D1420), Color(0xFF080C14))))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        PlayerTopBar("WALKMAN TPS-M90 · METAL STEREO", Color(0xFFFB923C), callbacks)
        PlayerStatusBanner(pb, callbacks)
        Spacer(modifier = Modifier.height(6.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(18.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF233B5C), Color(0xFF1C2E4A), Color(0xFF132036))))
                .border(2.dp, Color(0xFF94A3B8).copy(alpha = 0.45f), RoundedCornerShape(26.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("DOLBY B · MEGA BASS", fontFamily = FontFamily.Monospace, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE2E8F0))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusDot(pb.isPlaying, Color(0xFFFB923C))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(if (pb.isPlaying) "PLAY" else "STOP", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFFFB923C))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                HardwareKey("REW", { callbacks.onPrevious() }, Modifier.weight(1f), container = Color(0xFFCBD5E1), contentColor = Color(0xFF0F172A))
                HardwareKey(
                    "PLAY",
                    { callbacks.onTogglePlayPause() },
                    Modifier.weight(1.15f),
                    container = if (pb.isPlaying) Color(0xFFFB923C) else Color(0xFFE2E8F0),
                    contentColor = Color(0xFF0F172A)
                )
                HardwareKey("FF", { callbacks.onNext() }, Modifier.weight(1f), container = Color(0xFFCBD5E1), contentColor = Color(0xFF0F172A))
                HardwareKey(
                    "HOTLINE",
                    { showLyrics = !showLyrics },
                    Modifier.weight(1.25f),
                    container = if (showLyrics) Color(0xFFF59E0B) else Color(0xFFFB923C),
                    contentColor = Color(0xFF0F172A)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(154.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF18181B))
                    .border(3.dp, Color(0xFF94A3B8).copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFFF4EBD9))
                        .padding(8.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("TYPE IV · METAL 90", fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF18181B))
                        Spacer(modifier = Modifier.weight(1f))
                        Text("SIDE A", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF92400E))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CassetteReel(48.dp, pb.isPlaying, Color(0xFFEA580C), hubColor = Color(0xFFF4EBD9))
                        Column(
                            modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            TitleMarquee(track.title, Color(0xFF18181B), Modifier.fillMaxWidth(), fontSize = 10)
                            Text(track.artist, fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFF57534E), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(4.dp))
                            EqBars(10, Color(0xFFEA580C), pb.isPlaying, Modifier.fillMaxWidth().height(12.dp))
                        }
                        CassetteReel(48.dp, pb.isPlaying, Color(0xFFEA580C), hubColor = Color(0xFFF4EBD9))
                    }
                    Canvas(modifier = Modifier.fillMaxWidth().height(4.dp)) {
                        drawLine(Color(0xFF78350F).copy(alpha = 0.5f), Offset(0f, 2f), Offset(size.width, 2f), strokeWidth = 2f)
                        drawCircle(Color(0xFFEA580C), radius = 2.5f, center = Offset(size.width * 0.5f, 2f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VuMeter("L", Color(0xFFFB923C), pb.isPlaying, Modifier.weight(1f))
                VuMeter("R", Color(0xFFFB923C), pb.isPlaying, Modifier.weight(1f), alt = true)
                Column(modifier = Modifier.weight(1.2f), verticalArrangement = Arrangement.Center) {
                    Text("PEAK", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFFFB923C))
                    LedMeter(8, Color(0xFFFB923C), pb.isPlaying, Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    RetroVolumeSlider(volume, Color(0xFFFB923C), { volume = it; callbacks.onSetVolume(it) })
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFFFB923C), callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.14f), textColor = Color(0xFFCBD5E1), barHeight = 4.dp)
            PlayerTransport(callbacks, pb.isPlaying, Color(0xFFFB923C), iconTint = Color(0xFFE2E8F0), playContainer = Color(0xFFFB923C), playIconTint = Color(0xFF0F172A), shape = CircleShape)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PlayerActionChip("FITAS", Color(0xFFFB923C), { showLyrics = false }, active = !showLyrics)
                PlayerActionChip("LETRAS", Color(0xFFFB923C), { showLyrics = true }, active = showLyrics)
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (showLyrics) {
                InlineLyricsPanel(
                    engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, Color(0xFFFB923C),
                    callbacks.onSeekTo,
                    Modifier.fillMaxWidth().height(170.dp),
                    textColor = Color(0xFFF4EBD9), mutedColor = Color(0xFF94A3B8),
                    surface = Color(0xFF0B1220)
                )
            } else {
                QueuePanel(
                    pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, Color(0xFFFB923C), callbacks.onSkipToQueueIndex,
                    Modifier.fillMaxWidth().height(170.dp),
                    textColor = Color(0xFFE2E8F0), mutedColor = Color(0xFF94A3B8),
                    surface = Color(0xFF0B1220), header = "FITAS NA FILA"
                )
            }
        }
    }
}

// ============================== 2. TPS-L2 ==============================

@Composable
private fun RetroTpsL2Player(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.76f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0F1E33), Color(0xFF0A1526))))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        PlayerTopBar("TPS-L2 STEREO CASSETTE · 1979", Color(0xFFF97316), callbacks)
        PlayerStatusBanner(pb, callbacks)
        Spacer(modifier = Modifier.height(6.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(18.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF2B6CB0), Color(0xFF1D4E89), Color(0xFF143763))))
                .border(2.dp, Color(0xFFCBD5E1).copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1), Color(0xFF94A3B8))))
                    .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LedDot(Color(0xFFDC2626), pb.isPlaying, size = 7.dp)
                Spacer(modifier = Modifier.width(5.dp))
                Text("STEREO · HOTLINE", fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                Spacer(modifier = Modifier.weight(1f))
                Text("DUAL PHONES A/B", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF334155))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                HardwareKey("REW", { callbacks.onPrevious() }, Modifier.weight(1f), container = Color(0xFFE2E8F0), contentColor = Color(0xFF0F172A), shape = RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                HardwareKey("PLAY", { callbacks.onTogglePlayPause() }, Modifier.weight(1f), container = if (pb.isPlaying) Color(0xFF22C55E) else Color(0xFFE2E8F0), contentColor = Color(0xFF0F172A), shape = RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                HardwareKey("STOP", { callbacks.onTogglePlayPause(); callbacks.onSeekTo(0L) }, Modifier.weight(1f), container = Color(0xFFE2E8F0), contentColor = Color(0xFF0F172A), shape = RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                HardwareKey("FF", { callbacks.onNext() }, Modifier.weight(1f), container = Color(0xFFE2E8F0), contentColor = Color(0xFF0F172A), shape = RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                HardwareKey("HOTLINE", { showLyrics = !showLyrics }, Modifier.weight(1.25f), container = Color(0xFFF97316), contentColor = Color(0xFF0F172A), shape = RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF09090B))
                    .border(4.dp, Color(0xFFCBD5E1).copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                    .padding(6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFF3EAD3))
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("SIDE A · 60 MIN", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C2D12))
                        Spacer(modifier = Modifier.weight(1f))
                        Box(Modifier.clip(RoundedCornerShape(3.dp)).background(Color(0xFFF97316)).padding(horizontal = 5.dp, vertical = 1.dp)) {
                            Text("STEREO", fontFamily = FontFamily.Monospace, fontSize = 6.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        }
                    }
                    Text(track.artist, fontFamily = FontFamily.Monospace, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1917), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    TitleMarquee(track.title, Color(0xFF44403C), Modifier.fillMaxWidth(), fontSize = 9)
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CassetteReel(46.dp, pb.isPlaying, Color(0xFFF97316), hubColor = Color(0xFFF3EAD3))
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            PlayerAlbumArt(track, 52.dp, cornerRadius = 4, borderColor = Color(0xFFF97316))
                            Spacer(modifier = Modifier.height(3.dp))
                            EqBars(10, Color(0xFFF97316), pb.isPlaying, Modifier.fillMaxWidth(0.85f).height(10.dp))
                        }
                        CassetteReel(46.dp, pb.isPlaying, Color(0xFFF97316), hubColor = Color(0xFFF3EAD3))
                    }
                    Canvas(modifier = Modifier.fillMaxWidth().height(3.dp)) {
                        drawLine(Color(0xFFC2410C).copy(alpha = 0.55f), Offset(0f, 1.5f), Offset(size.width, 1.5f), strokeWidth = 2f)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("L + R GAIN", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFFDE68A))
                    RetroVolumeSlider(volume, Color(0xFFF97316), { volume = it; callbacks.onSetVolume(it) })
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFF475569), Color(0xFF1E293B))))
                        .border(2.dp, Color(0xFFCBD5E1).copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("L2", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE2E8F0))
                }
            }
            PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFFF97316), callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.16f), textColor = Color(0xFFBAE6FD), barHeight = 4.dp)
            Spacer(modifier = Modifier.height(8.dp))
            if (showLyrics) {
                InlineLyricsPanel(
                    engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, Color(0xFFF97316),
                    callbacks.onSeekTo,
                    Modifier.fillMaxWidth().height(160.dp),
                    textColor = Color(0xFFE0F2FE), mutedColor = Color(0xFF93C5FD),
                    surface = Color(0xFF0B1A2E), header = "HOTLINE · LETRAS"
                )
            } else {
                QueuePanel(
                    pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, Color(0xFFF97316), callbacks.onSkipToQueueIndex,
                    Modifier.fillMaxWidth().height(160.dp),
                    textColor = Color(0xFFE0F2FE), mutedColor = Color(0xFF93C5FD),
                    surface = Color(0xFF0B1A2E), header = "FITAS NA FILA"
                )
            }
        }
    }
}

// ============================== 3. BOOMBOX ==============================

@Composable
private fun RetroBoomboxPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.85f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1816))
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        PlayerTopBar("BLASTER 84 STEREO", Color(0xFFEF4444), callbacks)
        PlayerStatusBanner(pb, callbacks)

        // alça cromada
        Box(
            modifier = Modifier
                .fillMaxWidth(0.66f)
                .height(18.dp)
                .align(Alignment.CenterHorizontally)
                .border(8.dp, Color(0xFF71717A), RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(20.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF3F3F46), Color(0xFF27272A), Color(0xFF18181B))))
                .border(2.dp, Color(0xFF71717A).copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("BLASTER 84", fontFamily = FontFamily.Monospace, fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFFEF4444))
                Spacer(modifier = Modifier.width(6.dp))
                Box(Modifier.clip(RoundedCornerShape(3.dp)).background(Color(0xFFEF4444).copy(alpha = 0.15f)).padding(horizontal = 4.dp, vertical = 1.dp)) {
                    Text("SUPER BASS", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFFFCA5A5))
                }
                Spacer(modifier = Modifier.weight(1f))
                Text("240W PMPO", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFA1A1AA))
            }
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // coluna de alto-falante esquerdo
                Column(modifier = Modifier.weight(0.8f), horizontalAlignment = Alignment.CenterHorizontally) {
                    SpeakerCircle(84.dp, pb.isPlaying, Color(0xFFEF4444))
                    Text("LEFT", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFA1A1AA))
                    Text("WOOFER 120W", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFF71717A))
                }
                // deck central
                Column(
                    modifier = Modifier
                        .weight(1.6f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF09090B))
                        .border(2.dp, Color(0xFF52525B), RoundedCornerShape(10.dp))
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlayerAlbumArt(track, 54.dp, cornerRadius = 4, borderColor = Color(0xFFEF4444))
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            TitleMarquee(track.title, Color(0xFFF4F4F5), Modifier.fillMaxWidth(), fontSize = 9)
                            Text(track.artist, fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFA1A1AA), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(3.dp))
                            EqBars(18, Color(0xFFEF4444), pb.isPlaying, Modifier.fillMaxWidth().height(13.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("AMP", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFFCA5A5))
                        Spacer(modifier = Modifier.width(4.dp))
                        LedMeter(12, Color(0xFFEF4444), pb.isPlaying, Modifier.weight(1f))
                    }
                    PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFFEF4444), callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.14f), textColor = Color(0xFFA1A1AA), barHeight = 4.dp, showTimes = false)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(onClick = callbacks.onPrevious, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = Color(0xFFE4E4E7))
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFEF4444))
                                .clickable(onClick = callbacks.onTogglePlayPause),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                        }
                        IconButton(onClick = callbacks.onNext, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = Color(0xFFE4E4E7))
                        }
                    }
                }
                // coluna de alto-falante direito
                Column(modifier = Modifier.weight(0.8f), horizontalAlignment = Alignment.CenterHorizontally) {
                    SpeakerCircle(84.dp, pb.isPlaying, Color(0xFFEF4444))
                    Text("RIGHT", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFA1A1AA))
                    Text("WOOFER 120W", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFF71717A))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlayerActionChip("DECK", Color(0xFFEF4444), { showLyrics = false }, active = !showLyrics)
                PlayerActionChip("LETRA", Color(0xFFEF4444), { showLyrics = true }, active = showLyrics)
                RetroVolumeSlider(volume, Color(0xFFEF4444), { volume = it; callbacks.onSetVolume(it) }, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (showLyrics) {
                InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, Color(0xFFEF4444), callbacks.onSeekTo, Modifier.fillMaxWidth().height(150.dp), textColor = Color(0xFFF4F4F5), mutedColor = Color(0xFFA1A1AA), surface = Color(0xFF09090B), header = "LETRAS")
            } else {
                QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, Color(0xFFEF4444), callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(150.dp), textColor = Color(0xFFF4F4F5), mutedColor = Color(0xFFA1A1AA), surface = Color(0xFF09090B), header = "FITA DUPLA")
            }
        }
    }
}

// ============================== 4. WINAMP RACK ==============================

@Composable
private fun RetroWinampRackPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var volume by remember { mutableFloatStateOf(0.82f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF13161D))
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        PlayerTopBar("SONICAMP HI-FI RACK · 192KBPS PCM", Color(0xFFFBBF24), callbacks)
        PlayerStatusBanner(pb, callbacks)
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StatusDot(pb.isPlaying, Color(0xFF4ADE80))
            Spacer(modifier = Modifier.width(5.dp))
            Text("LINK:${if (pb.isPlaying) "ACTIVE" else "STANDBY"} · ${pb.queue.size} TRACKS", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFF4ADE80))
        }
        Spacer(modifier = Modifier.height(6.dp))

        // Módulo 01 — main deck
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0xFF232834))
                .border(2.dp, Color(0xFF52525B), RoundedCornerShape(5.dp))
                .padding(2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF181C24))
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LedDot(Color(0xFF4ADE80), pb.isPlaying, size = 7.dp)
                Spacer(modifier = Modifier.width(5.dp))
                Text("MODULE 01 · MAIN DECK", fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24))
                Spacer(modifier = Modifier.weight(1f))
                Text("44.1 KHZ · STEREO", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFA1A1AA))
            }
            Row(modifier = Modifier.padding(7.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1.4f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF060908))
                            .border(2.dp, Color(0xFF3F3F46), RoundedCornerShape(3.dp))
                            .padding(7.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PlayerAlbumArt(track, 58.dp, cornerRadius = 3, borderColor = Color(0xFF4ADE80))
                            Spacer(modifier = Modifier.width(7.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                TitleMarquee(track.title, Color(0xFF4ADE80), Modifier.fillMaxWidth(), fontSize = 10)
                                Text(track.artist, fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFF22D3EE), maxLines = 1)
                                Spacer(modifier = Modifier.height(4.dp))
                                EqBars(20, Color(0xFF4ADE80), pb.isPlaying, Modifier.fillMaxWidth().height(18.dp), secondaryColor = Color(0xFFFBBF24))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            listOf("60", "170", "310", "600", "1K", "3K", "6K", "12K", "16K").forEach {
                                Text(it, fontFamily = FontFamily.Monospace, fontSize = 5.sp, color = Color(0xFF71717A))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        HardwareKey("PREV", { callbacks.onPrevious() }, Modifier.weight(1f), container = Color(0xFF3F3F46), contentColor = Color(0xFFE4E4E7), fontSize = 7)
                        HardwareKey("PLAY", { callbacks.onTogglePlayPause() }, Modifier.weight(1f), container = Color(0xFF4ADE80), contentColor = Color(0xFF07120A), fontSize = 7)
                        HardwareKey("NEXT", { callbacks.onNext() }, Modifier.weight(1f), container = Color(0xFF3F3F46), contentColor = Color(0xFFE4E4E7), fontSize = 7)
                        HardwareKey(if (pb.shuffleEnabled) "SHF ON" else "SHF", callbacks.onToggleShuffle, Modifier.weight(0.8f), container = if (pb.shuffleEnabled) Color(0xFF4ADE80) else Color(0xFF27272A), contentColor = if (pb.shuffleEnabled) Color(0xFF07120A) else Color(0xFFA1A1AA), fontSize = 6)
                        HardwareKey(if (pb.repeatMode == PlaybackRepeatMode.OFF) "REP" else pb.repeatMode.name, callbacks.onCycleRepeat, Modifier.weight(0.8f), container = if (pb.repeatMode == PlaybackRepeatMode.OFF) Color(0xFF27272A) else Color(0xFF4ADE80), contentColor = if (pb.repeatMode == PlaybackRepeatMode.OFF) Color(0xFFA1A1AA) else Color(0xFF07120A), fontSize = 6)
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("dBFS", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFFBBF24))
                        Spacer(modifier = Modifier.width(4.dp))
                        LedMeter(16, Color(0xFF4ADE80), pb.isPlaying, Modifier.weight(1f))
                    }
                    PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFF4ADE80), callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.12f), textColor = Color(0xFFA1A1AA), barHeight = 6.dp, square = true)
                }
                Column(modifier = Modifier.weight(0.7f)) {
                    VuMeter("CH-L", Color(0xFF4ADE80), pb.isPlaying, Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(4.dp))
                    VuMeter("CH-R", Color(0xFF4ADE80), pb.isPlaying, Modifier.fillMaxWidth(), alt = true)
                    Spacer(modifier = Modifier.height(4.dp))
                    RetroVolumeSlider(volume, Color(0xFF4ADE80), { volume = it; callbacks.onSetVolume(it) })
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        // Módulos 02 e 03
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0xFF232834))
                    .border(2.dp, Color(0xFF52525B), RoundedCornerShape(5.dp))
                    .padding(2.dp)
            ) {
                Text("MODULE 02 · PLAYLIST EDITOR", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24), modifier = Modifier.background(Color(0xFF181C24)).fillMaxWidth().padding(5.dp))
                QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, Color(0xFF4ADE80), callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(210.dp), textColor = Color(0xFFE4E4E7), mutedColor = Color(0xFFA1A1AA), surface = Color(0xFF060908), header = "DB:READY")
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0xFF232834))
                    .border(2.dp, Color(0xFF52525B), RoundedCornerShape(5.dp))
                    .padding(2.dp)
            ) {
                Text("MODULE 03 · LRCLIB MONITOR", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24), modifier = Modifier.background(Color(0xFF181C24)).fillMaxWidth().padding(5.dp))
                InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, Color(0xFF4ADE80), callbacks.onSeekTo, Modifier.fillMaxWidth().height(210.dp), textColor = Color(0xFFE4E4E7), mutedColor = Color(0xFFA1A1AA), surface = Color(0xFF060908), header = "TIME-SYNC")
            }
        }
    }
}

// ============================== 5. WINAMP CLASSIC ==============================

@Composable
private fun RetroWinampClassicPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.8f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF14161D))
            .verticalScroll(rememberScrollState())
            .padding(8.dp)
    ) {
        PlayerTopBar("WINAMP 2.91 · SIMPWAVE", Color(0xFFA3E635), callbacks)
        PlayerStatusBanner(pb, callbacks)
        Spacer(modifier = Modifier.height(4.dp))

        // Janela principal
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF202430))
                .border(BorderStroke(2.dp, Color(0xFF71717A)), RoundedCornerShape(0.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(Color(0xFF172554), Color(0xFF1E3A8A), Color(0xFF0F172A))))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("WINAMP 2.91", fontFamily = FontFamily.Monospace, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE4E4E7))
                Spacer(modifier = Modifier.weight(1f))
                Text("*** MP3 / HI-FI ***", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFA3E635))
                Spacer(modifier = Modifier.width(6.dp))
                Text("_ □ ×", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Color(0xFFCBD5E1))
            }
            Row(modifier = Modifier.padding(6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PlayerAlbumArt(track, 44.dp, cornerRadius = 0, borderColor = Color(0xFFA3E635))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (pb.isPlaying) "PLAY ▶" else "PAUSE ❚❚", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFFA3E635))
                        Spacer(modifier = Modifier.weight(1f))
                        Text("320 kbps · 44kHz", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFA3E635))
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    EqBars(14, Color(0xFFA3E635), pb.isPlaying, Modifier.fillMaxWidth().height(22.dp), secondaryColor = Color(0xFFFACC15))
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(1.dp))
                            .background(Color(0xFF071109))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        TitleMarquee("${track.artist} - ${track.title} (Official Audio)", Color(0xFFA3E635), Modifier.fillMaxWidth(), fontSize = 8)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("STEREO", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFFA3E635))
                        Text("KBPS 320", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFFA3E635))
                        Text("KHZ 44", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFFA3E635))
                    }
                    RetroVolumeSlider(volume, Color(0xFFA3E635), { volume = it; callbacks.onSetVolume(it) })
                }
            }
            PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFFA3E635), callbacks.onSeekTo, inactiveColor = Color(0xFF3F3F46), textColor = Color(0xFFA3E635), barHeight = 4.dp, square = true, modifier = Modifier.padding(horizontal = 6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                HardwareKey("Z\nPREV", { callbacks.onPrevious() }, Modifier.weight(1f), container = Color(0xFF3F3F46), contentColor = Color(0xFFE4E4E7), fontSize = 6, shape = RoundedCornerShape(2.dp))
                HardwareKey("X\nPLAY", { callbacks.onTogglePlayPause() }, Modifier.weight(1.2f), container = Color(0xFFA3E635), contentColor = Color(0xFF07120A), fontSize = 6, shape = RoundedCornerShape(2.dp))
                HardwareKey("V\nSTOP", { callbacks.onTogglePlayPause(); callbacks.onSeekTo(0L) }, Modifier.weight(1f), container = Color(0xFF3F3F46), contentColor = Color(0xFFE4E4E7), fontSize = 6, shape = RoundedCornerShape(2.dp))
                HardwareKey("B\nNEXT", { callbacks.onNext() }, Modifier.weight(1f), container = Color(0xFF3F3F46), contentColor = Color(0xFFE4E4E7), fontSize = 6, shape = RoundedCornerShape(2.dp))
                HardwareKey("MIC", { showLyrics = !showLyrics }, Modifier.weight(0.9f), container = if (showLyrics) Color(0xFFA3E635) else Color(0xFF27272A), contentColor = if (showLyrics) Color(0xFF07120A) else Color(0xFFA3E635), fontSize = 6, shape = RoundedCornerShape(2.dp))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        // Janela equalizador
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF202430))
                .border(BorderStroke(2.dp, Color(0xFF71717A)))
        ) {
            Text("WINAMP EQUALIZER / ON · AUTO", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA3E635), modifier = Modifier.fillMaxWidth().background(Color(0xFF181C24)).padding(4.dp))
            EqBars(18, Color(0xFF34D399), pb.isPlaying, Modifier.fillMaxWidth().height(56.dp).padding(6.dp), secondaryColor = Color(0xFFFBBF24))
        }
        Spacer(modifier = Modifier.height(6.dp))
        // Playlist / lyrics
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF202430))
                .border(BorderStroke(2.dp, Color(0xFF71717A)))
        ) {
            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFF181C24)).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (showLyrics) "LYRICS PLUGIN" else "WINAMP PLAYLIST EDITOR", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA3E635), modifier = Modifier.weight(1f))
                Text("${pb.queue.size} ITEMS", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFFA1A1AA))
            }
            if (showLyrics) {
                InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, Color(0xFFA3E635), callbacks.onSeekTo, Modifier.fillMaxWidth().height(190.dp), textColor = Color(0xFFA3E635), mutedColor = Color(0xFF4D7C0F), surface = Color(0xFF070B08), header = "PLUGIN")
            } else {
                QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, Color(0xFFA3E635), callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(190.dp), textColor = Color(0xFFA3E635), mutedColor = Color(0xFF4D7C0F), surface = Color(0xFF070B08), header = "PLAYLIST", square = true)
            }
        }
    }
}

// ============================== 6. VINYL TURNTABLE ==============================

@Composable
private fun RetroVinylTurntablePlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.8f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF16110D), Color(0xFF0D0906))))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        PlayerTopBar("WALNUT HI-FI TURNTABLE", Color(0xFFF59E0B), callbacks)
        PlayerStatusBanner(pb, callbacks)
        Spacer(modifier = Modifier.height(6.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(20.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF4A2E1B), Color(0xFF3A2314), Color(0xFF26160C))))
                .border(2.dp, Color(0xFFB45309).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("DIRECT DRIVE QUARTZ LOCK", fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFDE68A))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LedDot(Color(0xFFDC2626), pb.isPlaying, size = 6.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("33⅓ RPM · STROBE", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFD6B48A))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(248.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Color(0xFFF59E0B).copy(alpha = 0.20f), Color.Transparent)))
                    )
                    VinylDisc(206.dp, track.thumbnailUrl, pb.isPlaying, Color(0xFFF59E0B))
                }
                TurntableArm(
                    playing = pb.isPlaying,
                    accent = Color(0xFFFDE68A),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 4.dp)
                )
            }
            Text(track.title, fontFamily = FontFamily.Serif, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFEF3C7), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${track.artist} · ${track.album ?: "Single"}", fontFamily = FontFamily.Serif, fontSize = 11.sp, color = Color(0xFFD6B48A), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VuMeter("PHONO L", Color(0xFFF59E0B), pb.isPlaying, Modifier.weight(1f))
                VuMeter("PHONO R", Color(0xFFF59E0B), pb.isPlaying, Modifier.weight(1f), alt = true)
                Column(modifier = Modifier.weight(0.9f), verticalArrangement = Arrangement.Center) {
                    Text("PRE", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFFDE68A))
                    LedMeter(8, Color(0xFFF59E0B), pb.isPlaying, Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(4.dp))
                    RetroVolumeSlider(volume, Color(0xFFF59E0B), { volume = it; callbacks.onSetVolume(it) })
                }
            }
            PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFFF59E0B), callbacks.onSeekTo, inactiveColor = Color(0xFF78350F).copy(alpha = 0.7f), textColor = Color(0xFFD6B48A), barHeight = 4.dp)
            PlayerTransport(callbacks, pb.isPlaying, Color(0xFFF59E0B), iconTint = Color(0xFFFEF3C7), playContainer = Color(0xFFD97706), playIconTint = Color(0xFF1C140F), shape = CircleShape)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PlayerActionChip("LPs", Color(0xFFF59E0B), { showLyrics = false }, active = !showLyrics)
                PlayerActionChip("ENCARTE", Color(0xFFF59E0B), { showLyrics = true }, active = showLyrics)
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (showLyrics) {
                InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, Color(0xFFF59E0B), callbacks.onSeekTo, Modifier.fillMaxWidth().height(160.dp), textColor = Color(0xFFFEF3C7), mutedColor = Color(0xFFD6B48A), surface = Color(0xFF1C140F), header = "ENCARTE & LETRAS")
            } else {
                QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, Color(0xFFF59E0B), callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(160.dp), textColor = Color(0xFFFEF3C7), mutedColor = Color(0xFFD6B48A), surface = Color(0xFF1C140F), header = "LPS NA ESTANTE")
            }
        }
    }
}

// ============================== 7. VFD CRT TERMINAL ==============================

@Composable
private fun RetroVfdCrtPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val emerald = Color(0xFF34D399)
    var volume by remember { mutableFloatStateOf(0.8f) }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF040A08))) {
        CrtScanlines(color = emerald, alpha = 0.10f, spacing = 3.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = callbacks.onDismiss) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Minimizar", tint = emerald)
                }
                Icon(Icons.Rounded.Tv, contentDescription = null, tint = emerald, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("VFD-CRT AUDIO TERMINAL · NET:UP", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = emerald, modifier = Modifier.weight(1f))
                Text("DAC:24-BIT · 44.1KHZ", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF10B981))
            }
            PlayerStatusBanner(pb, callbacks)
            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF06120E))
                    .border(2.dp, Color(0xFF10B981).copy(alpha = 0.45f))
                    .padding(10.dp)
            ) {
                Text("NOW STREAMING BUFFER", fontFamily = FontFamily.Monospace, fontSize = 8.sp, letterSpacing = 2.sp, color = Color(0xFF10B981))
                Text("STATUS: ${if (pb.isPlaying) "ACTIVE" else "STANDBY"}", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = emerald)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .background(Brush.radialGradient(listOf(emerald.copy(alpha = 0.35f), Color.Transparent)))
                    ) {
                        PlayerAlbumArt(track, 78.dp, cornerRadius = 0, borderColor = emerald)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        GlassMarquee(track.title, Color(0xFF6EE7B7), Modifier.fillMaxWidth(), fontSize = 18, fontFamily = FontFamily.Monospace)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text("${track.artist} · ${track.album ?: "SINGLE"}", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Color(0xFF10B981), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("BUFFER ${(pb.positionMs / 1000).toInt()}S / ${(pb.durationMs / 1000).toInt()}S", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF059669))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.4f))
                        .padding(6.dp)
                ) {
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            listOf("32HZ", "250HZ", "1KHZ", "4KHZ", "16KHZ").forEach {
                                Text(it, fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFF059669))
                            }
                        }
                        EqBars(24, emerald, pb.isPlaying, Modifier.fillMaxWidth().height(96.dp), secondaryColor = Color(0xFF6EE7B7))
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("CH-L", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = emerald)
                        LedMeter(16, emerald, pb.isPlaying, Modifier.fillMaxWidth(), square = true)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("CH-R", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = emerald)
                        LedMeter(16, emerald, pb.isPlaying, Modifier.fillMaxWidth(), square = true)
                    }
                }
                PlayerSeekBar(pb.positionMs, pb.durationMs, emerald, callbacks.onSeekTo, inactiveColor = Color(0xFF064E3B), textColor = Color(0xFF10B981), barHeight = 6.dp, square = true)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    HardwareKey("PREV", { callbacks.onPrevious() }, Modifier.weight(1f), container = Color(0xFF06120E), contentColor = emerald, shape = RoundedCornerShape(0.dp), border = emerald.copy(alpha = 0.5f))
                    HardwareKey(if (pb.isPlaying) "PAUSE" else "PLAY", { callbacks.onTogglePlayPause() }, Modifier.weight(1.4f), container = emerald, contentColor = Color(0xFF02140C), shape = RoundedCornerShape(0.dp), border = emerald)
                    HardwareKey("NEXT", { callbacks.onNext() }, Modifier.weight(1f), container = Color(0xFF06120E), contentColor = emerald, shape = RoundedCornerShape(0.dp), border = emerald.copy(alpha = 0.5f))
                    RetroVolumeSlider(volume, emerald, { volume = it; callbacks.onSetVolume(it) }, Modifier.weight(1.2f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFF06120E))
                        .border(2.dp, Color(0xFF10B981).copy(alpha = 0.45f))
                        .padding(6.dp)
                ) {
                    Text("SYNCED LYRICS MATRIX / LRCLIB", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = emerald)
                    InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, emerald, callbacks.onSeekTo, Modifier.fillMaxWidth().height(190.dp), textColor = Color(0xFFD1FAE5), mutedColor = Color(0xFF059669), surface = Color.Transparent, square = true, header = "LRCLIB")
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFF06120E))
                        .border(2.dp, Color(0xFF10B981).copy(alpha = 0.45f))
                        .padding(6.dp)
                ) {
                    Text("QUEUE INDEX / AUTO-NEXT", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = emerald)
                    QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, emerald, callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(190.dp), textColor = Color(0xFFD1FAE5), mutedColor = Color(0xFF059669), surface = Color.Transparent, square = true, header = "INDEX")
                }
            }
        }
    }
}

// ============================== 8. TV CRT VHS ==============================

@Composable
private fun RetroTvCrtVhsPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val emerald = Color(0xFF34D399)
    var showLyrics by remember { mutableStateOf(false) }
    var channel by remember { mutableIntStateOf(3) }
    var volume by remember { mutableFloatStateOf(0.78f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF171311))
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        PlayerTopBar("TRINITRON VHS · HI-FI STEREO", emerald, callbacks)
        PlayerStatusBanner(pb, callbacks)
        Spacer(modifier = Modifier.height(4.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(20.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF3B261A), Color(0xFF281C15), Color(0xFF1A130F))))
                .border(4.dp, Color(0xFF78350F).copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                .padding(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF070B08))
                    .border(8.dp, Color(0xFF27272A), RoundedCornerShape(28.dp))
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (pb.isPlaying) "PLAY ▶ SP" else "PAUSE ❚❚", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = emerald)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("CH ${channel.toString().padStart(2, '0')}", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = emerald)
                    }
                    Text("HI-FI STEREO · VCR COUNTER 00:${(pb.currentIndex + 1) * 14}:42", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF10B981))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlayerAlbumArt(track, 92.dp, cornerRadius = 2, borderColor = emerald)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            GlassMarquee(track.title, Color(0xFF6EE7B7), Modifier.fillMaxWidth(), fontSize = 13, fontFamily = FontFamily.Monospace)
                            Text(track.artist, fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Color(0xFF10B981), maxLines = 1)
                            Spacer(modifier = Modifier.height(4.dp))
                            EqBars(14, emerald, pb.isPlaying, Modifier.fillMaxWidth().height(20.dp), secondaryColor = Color(0xFF6EE7B7))
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("SAP / MTS · TRACKING AUTO", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFF059669))
                    PlayerSeekBar(pb.positionMs, pb.durationMs, emerald, callbacks.onSeekTo, inactiveColor = Color(0xFF064E3B), textColor = Color(0xFF10B981), barHeight = 4.dp, square = true)
                }
                CrtScanlines(color = Color.Black, alpha = 0.22f, spacing = 3.dp)
                // OSD glow
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f)),
                                center = Offset(150f, 150f),
                                radius = 420f
                            )
                        )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            // Painel VCR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF18181B).copy(alpha = 0.92f))
                    .border(2.dp, Color(0xFF3F3F46), RoundedCornerShape(8.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HardwareKnob("CH", Color(0xFFFBBF24), size = 44.dp, degrees = channel * 45f, onClick = { channel = (channel + 1) % 12; callbacks.onNext() })
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        HardwareKey("PREV", { callbacks.onPrevious() }, Modifier.weight(1f), container = Color(0xFF27272A), contentColor = emerald, fontSize = 6)
                        HardwareKey(if (pb.isPlaying) "PAUSE" else "PLAY", { callbacks.onTogglePlayPause() }, Modifier.weight(1.2f), container = emerald, contentColor = Color(0xFF02140C), fontSize = 6)
                        HardwareKey("NEXT", { callbacks.onNext() }, Modifier.weight(1f), container = Color(0xFF27272A), contentColor = emerald, fontSize = 6)
                        HardwareKey("CC", { showLyrics = !showLyrics }, Modifier.weight(0.8f), container = if (showLyrics) emerald else Color(0xFF27272A), contentColor = if (showLyrics) Color(0xFF02140C) else emerald, fontSize = 6)
                    }
                    RetroVolumeSlider(volume, emerald, { volume = it; callbacks.onSetVolume(it) })
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (showLyrics) {
                InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, emerald, callbacks.onSeekTo, Modifier.fillMaxWidth().height(180.dp), textColor = Color(0xFFD1FAE5), mutedColor = Color(0xFF10B981), surface = Color(0xFF070B08), header = "CLOSED CAPTIONS")
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF070B08))
                        .border(2.dp, Color(0xFF3F3F46), RoundedCornerShape(8.dp))
                        .padding(6.dp)
                ) {
                    Text("CANAIS VHF (${pb.queue.size})", fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = emerald)
                    pb.queue.ifEmpty { listOf(track) }.take(6).forEachIndexed { index, item ->
                        val active = index == pb.currentIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (active) emerald.copy(alpha = 0.2f) else Color.Transparent)
                                .clickable { callbacks.onSkipToQueueIndex(index) }
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("CH${(index + 1).toString().padStart(2, '0')}", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = emerald, modifier = Modifier.width(36.dp))
                            Text(item.title, fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = if (active) Color.White else Color(0xFF6EE7B7), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Text(item.formattedDuration, fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF059669))
                        }
                    }
                }
            }
        }
    }
}

// ============================== 9. MINIDISC Y2K ==============================

@Composable
private fun RetroMiniDiscY2KPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.8f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0D1829), Color(0xFF13233A), Color(0xFF08101C))))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        PlayerTopBar("NET-MD MZ-Y2K // ATRAC-R", Color(0xFF38BDF8), callbacks)
        PlayerStatusBanner(pb, callbacks)
        Spacer(modifier = Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(18.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF0F172A))))
                .border(2.dp, Color(0xFF64748B).copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                .padding(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("80MIN DISC · MDLP2", fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7DD3FC))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusDot(pb.isPlaying, Color(0xFF4ADE80))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (pb.isPlaying) "USB-SYNC" else "LOCAL", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF4ADE80))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF1E3A5F), Color(0xFF132944))))
                        .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.size(104.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f
                            drawCircle(
                                brush = Brush.sweepGradient(listOf(Color(0xFF38BDF8), Color.White, Color(0xFF3B82F6), Color(0xFF38BDF8))),
                                radius = r
                            )
                            drawCircle(Color(0xFF0C4A6E), radius = r * 0.72f)
                            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.45f), radius = r * 0.30f, style = Stroke(width = 2f))
                        }
                        ArtworkThumbnail(track.thumbnailUrl, track.title, Modifier.size(44.dp), cornerRadius = 100)
                    }
                    Text("MD 80 MIN", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF7DD3FC))
                }
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1A2922))
                        .border(2.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (pb.isPlaying) "▶ DISC" else "❚❚ HOLD", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFF6EE7B7))
                        Spacer(modifier = Modifier.weight(1f))
                        Text("MDLP2 · GROUP 01", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFF34D399))
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    TitleMarquee(track.title, Color(0xFFA7F3D0), Modifier.fillMaxWidth(), fontSize = 10)
                    Text(track.artist, fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFF34D399), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(4.dp))
                    EqBars(12, Color(0xFF34D399), pb.isPlaying, Modifier.fillMaxWidth().height(18.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = Color(0xFF6EE7B7), modifier = Modifier.size(11.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ATRAC", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFF34D399))
                        Spacer(modifier = Modifier.weight(1f))
                        Text("SYNC OK", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFF6EE7B7))
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = callbacks.onPrevious) { Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = Color(0xFFCBD5E1)) }
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF2563EB))))
                        .clickable(onClick = callbacks.onTogglePlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
                IconButton(onClick = callbacks.onNext) { Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = Color(0xFFCBD5E1)) }
                Spacer(modifier = Modifier.weight(1f))
                PlayerActionChip(if (showLyrics) "LETRAS ON" else "LETRAS", Color(0xFF38BDF8), { showLyrics = !showLyrics }, active = showLyrics)
            }
            PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFF38BDF8), callbacks.onSeekTo, inactiveColor = Color(0xFF334155), textColor = Color(0xFF7DD3FC), barHeight = 4.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ATRAC LED", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFF7DD3FC))
                    LedMeter(10, Color(0xFF38BDF8), pb.isPlaying, Modifier.fillMaxWidth())
                }
                RetroVolumeSlider(volume, Color(0xFF38BDF8), { volume = it; callbacks.onSetVolume(it) }, Modifier.weight(1.4f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0B1220))
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
                        .padding(6.dp)
                ) {
                    Text("ÍNDICE DO DISCO (${pb.queue.size})", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
                    QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, Color(0xFF38BDF8), callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(170.dp), textColor = Color(0xFFE0F2FE), mutedColor = Color(0xFF7DD3FC), surface = Color.Transparent, header = "TRACKS")
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0B1220))
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
                        .padding(6.dp)
                ) {
                    Text("LETRAS / MD TEXT", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
                    InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, Color(0xFF38BDF8), callbacks.onSeekTo, Modifier.fillMaxWidth().height(170.dp), textColor = Color(0xFFE0F2FE), mutedColor = Color(0xFF7DD3FC), surface = Color.Transparent, header = "MD TEXT")
                }
            }
        }
    }
}

// ============================== 10. MZ-R50 ==============================

@Composable
private fun RetroMiniDiscMzR50Player(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.8f) }
    var jog by remember { mutableIntStateOf(0) }
    val amber = Color(0xFFFCD34D)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111722))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        PlayerTopBar("MZ-R50 PORTABLE MINIDISC · 1997", amber, callbacks)
        PlayerStatusBanner(pb, callbacks)
        Spacer(modifier = Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(18.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF2B374B), Color(0xFF1E293B), Color(0xFF131B29))))
                .border(2.dp, Color(0xFF64748B).copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                .padding(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Album, contentDescription = null, tint = amber, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("ATRAC 4.5 · 40s ESP", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFFCBD5E1), modifier = Modifier.weight(1f))
                Text("DIGITAL SYNC", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF7DD3FC))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(0.9f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF09090B).copy(alpha = 0.9f))
                        .border(1.dp, Color(0xFF475569), RoundedCornerShape(10.dp))
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f
                            drawCircle(
                                brush = Brush.sweepGradient(listOf(Color(0xFF38BDF8), Color(0xFF8B5CF6), amber, Color(0xFF38BDF8))),
                                radius = r * 0.9f
                            )
                            drawCircle(Color(0xFF0F172A), radius = r * 0.62f)
                            drawCircle(Color(0xFF475569), radius = r * 0.18f)
                        }
                        ArtworkThumbnail(track.thumbnailUrl, track.title, Modifier.fillMaxSize(0.38f), cornerRadius = 100)
                    }
                    Text("MD 74 MIN", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = amber, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp))
                }
                Column(
                    modifier = Modifier
                        .weight(1.35f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0F172A))
                        .border(2.dp, Color(0xFF334155), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (pb.isPlaying) "▶ TOC READING OK" else "❚❚ STANDBY", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = amber)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("ATRAC", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFF7DD3FC))
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    TitleMarquee(track.title, amber, Modifier.fillMaxWidth(), fontSize = 11)
                    Text(track.artist, fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFF7DD3FC), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(4.dp))
                    EqBars(16, amber, pb.isPlaying, Modifier.fillMaxWidth().height(26.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("TRACK ${pb.currentIndex + 1} / ${pb.queue.size} · ${track.formattedDuration}", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF94A3B8))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HardwareKey("PREV", { callbacks.onPrevious() }, Modifier.weight(0.9f), container = Color(0xFF334155), contentColor = Color(0xFFE2E8F0), fontSize = 7)
                HardwareKey(if (pb.isPlaying) "PAUSE" else "PLAY", { callbacks.onTogglePlayPause() }, Modifier.weight(1.1f), container = amber, contentColor = Color(0xFF111722), fontSize = 7)
                HardwareKey("NEXT", { callbacks.onNext() }, Modifier.weight(0.9f), container = Color(0xFF334155), contentColor = Color(0xFFE2E8F0), fontSize = 7)
                HardwareKey("LYRIC", { showLyrics = !showLyrics }, Modifier.weight(1f), container = if (showLyrics) Color(0xFF38BDF8) else Color(0xFF334155), contentColor = if (showLyrics) Color(0xFF0C4A6E) else Color(0xFF7DD3FC), fontSize = 7)
                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF0F172A))
                        .border(1.dp, amber.copy(alpha = 0.65f), RoundedCornerShape(50))
                        .clickable {
                            jog += 1
                            if (pb.queue.isNotEmpty()) callbacks.onSkipToQueueIndex((pb.currentIndex + 1) % pb.queue.size)
                        }
                        .padding(horizontal = 6.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = amber, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("JOG DIAL", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = amber)
                    }
                }
            }
            PlayerSeekBar(pb.positionMs, pb.durationMs, amber, callbacks.onSeekTo, inactiveColor = Color(0xFF334155), textColor = Color(0xFF94A3B8), barHeight = 4.dp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("VOL", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = amber)
                RetroVolumeSlider(volume, amber, { volume = it; callbacks.onSetVolume(it) }, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (showLyrics) {
                InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, amber, callbacks.onSeekTo, Modifier.fillMaxWidth().height(180.dp), textColor = Color(0xFFFEF3C7), mutedColor = Color(0xFF94A3B8), surface = Color(0xFF0F172A), header = "LYRIC MONITOR")
            } else {
                QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, amber, callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(180.dp), textColor = Color(0xFFFEF3C7), mutedColor = Color(0xFF94A3B8), surface = Color(0xFF0F172A), header = "TOC · MINIDISC")
            }
        }
    }
}

// ============================== 11. JUKEBOX ==============================

@Composable
private fun RetroJukeboxPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.8f) }
    val arch = RoundedCornerShape(topStart = 110.dp, topEnd = 110.dp, bottomStart = 22.dp, bottomEnd = 22.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF140A10), Color(0xFF1F0A16), Color(0xFF0C0509))))
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        PlayerTopBar("WURLITZER DINER '58", Color(0xFFFDE68A), callbacks)
        PlayerStatusBanner(pb, callbacks)
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("HI-FI 45 RPM", fontFamily = FontFamily.Serif, fontSize = 11.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, color = Color(0xFFFCD34D))
            Spacer(modifier = Modifier.weight(1f))
            Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFF59E0B)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                Text("CREDIT 02", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C140F))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(24.dp, arch)
                .clip(arch)
                .background(Brush.verticalGradient(listOf(Color(0xFF451428), Color(0xFF2B0D19), Color(0xFF1A080F))))
                .border(4.dp, Color(0xFFE4E4E7).copy(alpha = 0.7f), arch)
                .padding(12.dp)
        ) {
            NeonTube(
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .height(14.dp)
                    .align(Alignment.CenterHorizontally),
                color = Color(0xFFF59E0B),
                thickness = 9.dp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                repeat(7) { i ->
                    LedDot(
                        color = if (i % 2 == 0) Color(0xFFFCD34D) else Color(0xFFFB7185),
                        active = pb.isPlaying,
                        size = 10.dp
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(164.dp)
                                .clip(CircleShape)
                                .background(Brush.radialGradient(listOf(Color(0xFFF59E0B).copy(alpha = 0.25f), Color.Transparent)))
                        )
                        VinylDisc(150.dp, track.thumbnailUrl, pb.isPlaying, Color(0xFFF59E0B))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    TitleMarquee(track.title, Color(0xFFFDE68A), Modifier.fillMaxWidth(), fontSize = 10)
                    Text(track.artist, fontFamily = FontFamily.Serif, fontSize = 9.sp, color = Color(0xFFFCD34D), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(4.dp))
                    EqBars(14, Color(0xFFFB7185), pb.isPlaying, Modifier.fillMaxWidth().height(18.dp), secondaryColor = Color(0xFFF59E0B))
                    Spacer(modifier = Modifier.height(4.dp))
                    VuMeter("TUBE AMP", Color(0xFFF59E0B), pb.isPlaying, Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(3.dp))
                    PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFFF59E0B), callbacks.onSeekTo, inactiveColor = Color(0xFF4C0519), textColor = Color(0xFFFCD34D), barHeight = 4.dp, showTimes = false)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = callbacks.onPrevious, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = Color(0xFFFDE68A))
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF59E0B))
                                .clickable(onClick = callbacks.onTogglePlayPause),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF1C140F))
                        }
                        IconButton(onClick = callbacks.onNext, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = Color(0xFFFDE68A))
                        }
                    }
                }
                Column(modifier = Modifier.weight(1.18f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (showLyrics) "LETRAS" else "SELETOR DE DISCOS A1 – B8",
                            fontFamily = FontFamily.Serif,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFCD34D),
                            modifier = Modifier.weight(1f)
                        )
                        PlayerActionChip(if (showLyrics) "DISCOS" else "LETRA", Color(0xFFF59E0B), { showLyrics = !showLyrics }, active = showLyrics)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    if (showLyrics) {
                        InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, Color(0xFFF59E0B), callbacks.onSeekTo, Modifier.fillMaxWidth().height(290.dp), textColor = Color(0xFFFDE68A), mutedColor = Color(0xFFFB7185), surface = Color(0xFF211018), header = "ENCARTE")
                    } else {
                        val items = pb.queue.ifEmpty { listOf(track) }.take(12)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(290.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF211018))
                                .border(2.dp, Color(0xFFFB7185).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            items.chunked(2).forEachIndexed { rowIndex, pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    pair.forEachIndexed { colIndex, item ->
                                        val index = rowIndex * 2 + colIndex
                                        val active = index == pb.currentIndex
                                        val code = if (index < 6) "A${index + 1}" else "B${index - 5}"
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (active) Color(0xFFF59E0B).copy(alpha = 0.2f) else Color(0xFF140A10))
                                                .border(1.dp, if (active) Color(0xFFF59E0B) else Color(0xFF4C0519), RoundedCornerShape(4.dp))
                                                .clickable { callbacks.onSkipToQueueIndex(index) }
                                                .padding(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(Modifier.clip(RoundedCornerShape(2.dp)).background(Color(0xFF9F1239)).padding(horizontal = 3.dp, vertical = 1.dp)) {
                                                Text(code, fontFamily = FontFamily.Monospace, fontSize = 6.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFDE68A))
                                            }
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(item.title, fontFamily = FontFamily.Serif, fontSize = 8.sp, color = if (active) Color(0xFFFDE68A) else Color(0xFFFECDD3), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    RetroVolumeSlider(volume, Color(0xFFF59E0B), { volume = it; callbacks.onSetVolume(it) })
                }
            }
        }
    }
}

// ============================== 12. REEL TO REEL ==============================

@Composable
private fun RetroReelToReelPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.8f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1816))
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        PlayerTopBar("REVOX A77 // MASTER TAPE RECORDER", Color(0xFFF59E0B), callbacks)
        PlayerStatusBanner(pb, callbacks)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("7½ IPS · NAB EQ", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFFD6B48A))
            Text("2-TRACK MASTER", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFFD6B48A))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.width(10.dp).height(470.dp).background(Brush.horizontalGradient(listOf(Color(0xFF3D2719), Color(0xFF6B4226)))))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFE4E4E7), Color(0xFFD4D4D8), Color(0xFFA1A1AA))))
                    .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                    .padding(8.dp)
            ) {
                // parafusos
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf(0, 1).forEach { _ -> Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF52525B))) }
                }
                Spacer(modifier = Modifier.height(2.dp))
                // tape bay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF18181B))
                        .border(2.dp, Color(0xFF3F3F46), RoundedCornerShape(4.dp))
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CassetteReel(70.dp, pb.isPlaying, Color(0xFFF59E0B), hubColor = Color(0xFFD4D4D8))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(width = 18.dp, height = 46.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF71717A))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF27272A))
                                    .border(2.dp, Color(0xFF52525B), CircleShape)
                            )
                            Text("CAPSTAN", fontFamily = FontFamily.Monospace, fontSize = 5.sp, color = Color(0xFFA1A1AA))
                        }
                        CassetteReel(70.dp, pb.isPlaying, Color(0xFFF59E0B), hubColor = Color(0xFFD4D4D8))
                    }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val y = size.height * 0.78f
                        var x = size.width * 0.18f
                        while (x < size.width * 0.82f) {
                            drawLine(Color(0xFF92400E).copy(alpha = 0.7f), Offset(x, y), Offset(x + 6f, y), strokeWidth = 2f)
                            x += 12f
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VuMeter("CH-L", Color(0xFFB45309), pb.isPlaying, Modifier.weight(1f))
                    VuMeter("CH-R", Color(0xFFB45309), pb.isPlaying, Modifier.weight(1f), alt = true)
                    Column(modifier = Modifier.weight(1.15f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF18181B))
                                .border(2.dp, Color(0xFF3F3F46), RoundedCornerShape(4.dp))
                                .padding(6.dp)
                        ) {
                            Column {
                                TitleMarquee(track.title, Color(0xFFFCD34D), Modifier.fillMaxWidth(), fontSize = 9)
                                Text(track.artist, fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFFF59E0B), maxLines = 1)
                                Spacer(modifier = Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("BIAS", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFFFCD34D))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    LedMeter(8, Color(0xFFF59E0B), pb.isPlaying, Modifier.weight(1f))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFFB45309), callbacks.onSeekTo, inactiveColor = Color(0xFF52525B), textColor = Color(0xFF3F3F46), barHeight = 4.dp, showTimes = false)
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            HardwareKey("PREV", { callbacks.onPrevious() }, Modifier.weight(1f), container = Color(0xFFA1A1AA), contentColor = Color(0xFF18181B), fontSize = 6)
                            HardwareKey(if (pb.isPlaying) "STOP" else "PLAY", { callbacks.onTogglePlayPause() }, Modifier.weight(1.2f), container = Color(0xFFD4D4D8), contentColor = Color(0xFF18181B), fontSize = 6)
                            HardwareKey("NEXT", { callbacks.onNext() }, Modifier.weight(1f), container = Color(0xFFA1A1AA), contentColor = Color(0xFF18181B), fontSize = 6)
                        }
                        RetroVolumeSlider(volume, Color(0xFFB45309), { volume = it; callbacks.onSetVolume(it) })
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PlayerActionChip("ROLOS", Color(0xFF92400E), { showLyrics = false }, active = !showLyrics)
                    PlayerActionChip("FOLHA DE LETRAS", Color(0xFF92400E), { showLyrics = true }, active = showLyrics)
                }
                Spacer(modifier = Modifier.height(4.dp))
                if (showLyrics) {
                    InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, Color(0xFF92400E), callbacks.onSeekTo, Modifier.fillMaxWidth().height(150.dp), textColor = Color(0xFF1C1917), mutedColor = Color(0xFF57534E), surface = Color(0xFFE7E5E4), header = "FOLHA DE LETRAS")
                } else {
                    QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, Color(0xFF92400E), callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(150.dp), textColor = Color(0xFF1C1917), mutedColor = Color(0xFF57534E), surface = Color(0xFFE7E5E4), header = "ROLO DE SESSÃO")
                }
            }
            Box(modifier = Modifier.width(10.dp).height(470.dp).background(Brush.horizontalGradient(listOf(Color(0xFF6B4226), Color(0xFF3D2719)))))
        }
    }
}

// ============================== 13. OSCILLOSCOPE ==============================

@Composable
private fun RetroOscilloscopePlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val teal = Color(0xFF2DD4BF)
    var waveMode by remember { mutableStateOf(true) }
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.8f) }
    val transition = rememberInfiniteTransition(label = "scope")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(animation = tween(2200, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "scopePhase"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF091215))
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        PlayerTopBar("TEK-74 STORAGE OSCILLOSCOPE · 1974", teal, callbacks)
        PlayerStatusBanner(pb, callbacks)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF1E2E35), Color(0xFF132026))))
                .border(4.dp, Color(0xFF0F766E).copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                .padding(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("MODE", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF94A3B8))
                Spacer(modifier = Modifier.width(5.dp))
                PlayerActionChip("WAVE", teal, { waveMode = true }, active = waveMode)
                Spacer(modifier = Modifier.width(3.dp))
                PlayerActionChip("XY", teal, { waveMode = false }, active = !waveMode)
                Spacer(modifier = Modifier.weight(1f))
                Text("TRIG: AUTO", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = teal)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF021411))
                    .border(4.dp, Color(0xFF18181B), RoundedCornerShape(6.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (i in 1..8) {
                        val x = size.width * i / 9f
                        val y = size.height * i / 9f
                        drawLine(teal.copy(alpha = 0.10f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                        drawLine(teal.copy(alpha = 0.10f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    }
                    drawLine(teal.copy(alpha = 0.28f), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 1.4f)
                    drawLine(teal.copy(alpha = 0.28f), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), strokeWidth = 1.4f)
                    val path = Path()
                    if (waveMode) {
                        var x = 0f
                        while (x <= size.width) {
                            val y = size.height / 2f + sin((x / size.width) * 4f * PI.toFloat() + phase) * size.height * 0.24f
                            if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
                            x += 3f
                        }
                    } else {
                        for (i in 0..360) {
                            val t = i * PI.toFloat() / 180f
                            val x = size.width / 2f + sin(t * 3f + phase) * size.width * 0.30f
                            val y = size.height / 2f + sin(t * 2f) * size.height * 0.30f
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                    }
                    drawPath(path, teal.copy(alpha = if (pb.isPlaying) 0.95f else 0.45f), style = Stroke(width = 2.4f))
                    drawCircle(teal, radius = 4f, center = Offset(size.width * 0.5f, size.height * 0.5f))
                }
                Column(modifier = Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Text("CH1: 500mV/DIV · TIME: 2ms", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = teal.copy(alpha = 0.8f))
                    Text(if (pb.isPlaying) "TRIG: AUTO" else "TRIG: HOLD", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = teal.copy(alpha = 0.8f), modifier = Modifier.align(Alignment.End))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PlayerAlbumArt(track, 64.dp, cornerRadius = 2, borderColor = teal)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    TitleMarquee(track.title, Color(0xFF99F6E4), Modifier.fillMaxWidth(), fontSize = 11)
                    Text(track.artist, fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = teal, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(4.dp))
                    EqBars(16, teal, pb.isPlaying, Modifier.fillMaxWidth().height(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("SIG", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = teal)
                Spacer(modifier = Modifier.width(4.dp))
                LedMeter(14, teal, pb.isPlaying, Modifier.weight(1f))
            }
            PlayerSeekBar(pb.positionMs, pb.durationMs, teal, callbacks.onSeekTo, inactiveColor = Color(0xFF134E4A), textColor = Color(0xFF5EEAD4), barHeight = 4.dp, square = true)
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                HardwareKey("PREV", { callbacks.onPrevious() }, Modifier.weight(1f), container = Color(0xFF27272A), contentColor = teal, border = teal.copy(alpha = 0.5f), fontSize = 7)
                HardwareKey(if (pb.isPlaying) "HOLD" else "PLAY", { callbacks.onTogglePlayPause() }, Modifier.weight(1.2f), container = teal, contentColor = Color(0xFF021411), fontSize = 7)
                HardwareKey("NEXT", { callbacks.onNext() }, Modifier.weight(1f), container = Color(0xFF27272A), contentColor = teal, border = teal.copy(alpha = 0.5f), fontSize = 7)
                HardwareKey("READOUT", { showLyrics = !showLyrics }, Modifier.weight(1.2f), container = if (showLyrics) teal else Color(0xFF27272A), contentColor = if (showLyrics) Color(0xFF021411) else teal, border = teal.copy(alpha = 0.5f), fontSize = 6)
                RetroVolumeSlider(volume, teal, { volume = it; callbacks.onSetVolume(it) }, Modifier.weight(1.3f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFF021411))
                        .border(1.dp, teal.copy(alpha = 0.35f))
                        .padding(6.dp)
                ) {
                    Text("SIGNAL BANK (${pb.queue.size})", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = teal)
                    QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, teal, callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(170.dp), textColor = Color(0xFFCCFBF1), mutedColor = Color(0xFF5EEAD4), surface = Color.Transparent, square = true, header = "CH")
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFF021411))
                        .border(1.dp, teal.copy(alpha = 0.35f))
                        .padding(6.dp)
                ) {
                    Text("TELEMETRY LYRICS", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = teal)
                    InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, teal, callbacks.onSeekTo, Modifier.fillMaxWidth().height(170.dp), textColor = Color(0xFFCCFBF1), mutedColor = Color(0xFF5EEAD4), surface = Color.Transparent, square = true, header = "TRACE")
                }
            }
        }
    }
}

// ============================== 14. CYBERDECK DOS ==============================

@Composable
private fun RetroCyberdeckPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val amber = Color(0xFFFBBF24)
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.8f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF120E09))
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        PlayerTopBar("CYBERDECK DOS-92 · SOUND BLASTER 16", amber, callbacks)
        PlayerStatusBanner(pb, callbacks)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("640K BASE RAM", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFD97706))
            Text("IRQ 5 · DMA 1 · 44KHZ", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFD97706))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // CRT window
            Column(
                modifier = Modifier
                    .weight(1.35f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF211C16))
                    .border(4.dp, Color(0xFFB45309).copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .padding(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF100902))
                        .border(4.dp, Color(0xFF27272A), RoundedCornerShape(6.dp))
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("C:\\SONIC\\TRACKER.EXE", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = amber)
                            Spacer(modifier = Modifier.weight(1f))
                            Text("IRQ 5 · DMA 1 · 44KHZ", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFFD97706))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PlayerAlbumArt(track, 74.dp, cornerRadius = 0, borderColor = amber)
                            Spacer(modifier = Modifier.width(7.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                GlassMarquee(track.title, amber, Modifier.fillMaxWidth(), fontSize = 11, fontFamily = FontFamily.Monospace)
                                Text("ARTIST: ${track.artist.uppercase()}", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFD97706), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(3.dp))
                                EqBars(16, amber, pb.isPlaying, Modifier.fillMaxWidth().height(16.dp), secondaryColor = Color(0xFFF59E0B))
                            }
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            listOf("CH1: C-4 01", "CH2: E-4 02", "CH3: G-4 03", "PTN: ${(pb.currentIndex + 1).toString().padStart(2, '0')}/12").forEach {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(1.dp, Color(0xFF92400E).copy(alpha = 0.6f))
                                        .padding(2.dp)
                                ) {
                                    Text(it, fontFamily = FontFamily.Monospace, fontSize = 5.sp, color = amber, maxLines = 1)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        PlayerSeekBar(pb.positionMs, pb.durationMs, amber, callbacks.onSeekTo, inactiveColor = Color(0xFF3B2506), textColor = Color(0xFFD97706), barHeight = 4.dp, square = true)
                        Spacer(modifier = Modifier.height(5.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            HardwareKey("F1", { callbacks.onPrevious() }, Modifier.weight(1f), container = Color(0xFF292524), contentColor = amber, border = Color(0xFF78350F), shape = RoundedCornerShape(2.dp), fontSize = 7)
                            HardwareKey("SPC", { callbacks.onTogglePlayPause() }, Modifier.weight(1.4f), container = amber, contentColor = Color(0xFF1C140F), border = Color(0xFF78350F), shape = RoundedCornerShape(2.dp), fontSize = 7)
                            HardwareKey("F2", { callbacks.onNext() }, Modifier.weight(1f), container = Color(0xFF292524), contentColor = amber, border = Color(0xFF78350F), shape = RoundedCornerShape(2.dp), fontSize = 7)
                            HardwareKey("F3", { showLyrics = !showLyrics }, Modifier.weight(1f), container = if (showLyrics) amber else Color(0xFF292524), contentColor = if (showLyrics) Color(0xFF1C140F) else amber, border = Color(0xFF78350F), shape = RoundedCornerShape(2.dp), fontSize = 7)
                            HardwareKey("DSP", { callbacks.onOpenEqualizer() }, Modifier.weight(1f), container = Color(0xFF292524), contentColor = amber, border = Color(0xFF78350F), shape = RoundedCornerShape(2.dp), fontSize = 7)
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(86.dp)
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(0xFF292524))
                                    .border(1.dp, Color(0xFF78350F), RoundedCornerShape(2.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("DRIVE A: 3.5\"", fontFamily = FontFamily.Monospace, fontSize = 5.sp, color = amber)
                            }
                            LedDot(amber, pb.isPlaying, size = 6.dp)
                            Text("1.44MB AUDIO BANK", fontFamily = FontFamily.Monospace, fontSize = 5.sp, color = Color(0xFFD97706))
                            RetroVolumeSlider(volume, amber, { volume = it; callbacks.onSetVolume(it) }, Modifier.weight(1f))
                        }
                    }
                    CrtScanlines(color = amber, alpha = 0.10f, spacing = 3.dp)
                }
            }
            // DIR window
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1A130A))
                    .border(2.dp, Color(0xFF92400E), RoundedCornerShape(8.dp))
                    .padding(6.dp)
            ) {
                Text(
                    if (showLyrics) "C:\\TEXT.DOC // LYRICS" else "DIR A:\\PLAYLIST (${pb.queue.size})",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    color = amber,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (showLyrics) {
                    InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, amber, callbacks.onSeekTo, Modifier.fillMaxWidth().height(310.dp), textColor = Color(0xFFFDE68A), mutedColor = Color(0xFFB45309), surface = Color(0xFF100902), square = true, header = "TEXT.DOC")
                } else {
                    val items = pb.queue.ifEmpty { listOf(track) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(310.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFF100902))
                            .border(1.dp, Color(0xFF92400E), RoundedCornerShape(2.dp))
                            .padding(4.dp)
                    ) {
                        items.take(12).forEachIndexed { index, item ->
                            val active = index == pb.currentIndex
                            Text(
                                text = "${(index + 1).toString().padStart(2, '0')} > ${item.artist} - ${item.title}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 7.sp,
                                color = if (active) Color(0xFF100902) else amber,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (active) amber else Color.Transparent)
                                    .clickable { callbacks.onSkipToQueueIndex(index) }
                                    .padding(horizontal = 3.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(if (showLyrics) "TEXT.DOC · SYNCED" else "A:\\> _", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFD97706))
            }
        }
    }
}

// ============================== 15. DUAL SCREEN 3DS ==============================

@Composable
private fun RetroDualScreen3dsPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var touchTab by remember { mutableIntStateOf(0) }
    var volume by remember { mutableFloatStateOf(0.8f) }
    val clamshell = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 10.dp, bottomEnd = 10.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF141222), Color(0xFF0C0A16))))
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        PlayerTopBar("3DS / SP DUAL-SCREEN AUDIO", Color(0xFF34D399), callbacks)
        PlayerStatusBanner(pb, callbacks)
        // tampa superior
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(clamshell)
                .background(Brush.verticalGradient(listOf(Color(0xFF292446), Color(0xFF1D1933))))
                .border(4.dp, Color(0xFF818CF8).copy(alpha = 0.35f), clamshell)
                .padding(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("3DS / SP DUAL-SCREEN AUDIO", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE0E7FF))
                Spacer(modifier = Modifier.weight(1f))
                StatusDot(pb.isPlaying, Color(0xFF34D399))
                Spacer(modifier = Modifier.width(4.dp))
                Text("3D STEREO", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFF34D399))
            }
            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF09090B))
                    .border(4.dp, Color(0xFF27272A), RoundedCornerShape(6.dp))
                    .padding(10.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlayerAlbumArt(track, 82.dp, cornerRadius = 8, borderColor = Color(0xFFF43F5E).copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            TitleMarquee(track.title, Color.White, Modifier.fillMaxWidth(), fontSize = 11)
                            Text(track.artist, fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFFFDA4AF), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(4.dp))
                            EqBars(14, Color(0xFFF43F5E), pb.isPlaying, Modifier.fillMaxWidth().height(18.dp), secondaryColor = Color(0xFFFBBF24))
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFFF43F5E), callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.15f), textColor = Color(0xFFD4D4D8), barHeight = 4.dp)
                }
            }
        }
        // dobradiça
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(Color(0xFF3F3F46), Color(0xFF71717A), Color(0xFF27272A))))
                .border(1.dp, Color(0xFFA1A1AA).copy(alpha = 0.4f), RoundedCornerShape(50))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LedDot(Color(0xFF34D399), pb.isPlaying, size = 6.dp)
            Spacer(modifier = Modifier.weight(1f))
            Text("HINGE LOCK", fontFamily = FontFamily.Monospace, fontSize = 5.sp, color = Color(0xFFE4E4E7))
            Spacer(modifier = Modifier.weight(1f))
            LedDot(Color(0xFF38BDF8), true, size = 6.dp)
        }
        // deck inferior
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF231F3D), Color(0xFF181529))))
                .border(4.dp, Color(0xFF6366F1).copy(alpha = 0.35f), RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 28.dp, bottomEnd = 28.dp))
                .padding(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // D-pad
                Box(modifier = Modifier.size(82.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val arm = size.width * 0.30f
                        drawRoundRect(Color(0xFF111827), topLeft = Offset(center.x - arm / 2f, 0f), size = Size(arm, size.height), cornerRadius = CornerRadius(4f, 4f))
                        drawRoundRect(Color(0xFF111827), topLeft = Offset(0f, center.y - arm / 2f), size = Size(size.width, arm), cornerRadius = CornerRadius(4f, 4f))
                        drawCircle(Color(0xFF374151), radius = arm * 0.34f)
                    }
                    Text("▲", color = Color(0xFFA5B4FC), fontSize = 10.sp, modifier = Modifier.align(Alignment.TopCenter).clickable { touchTab = 0 })
                    Text("▼", color = Color(0xFFA5B4FC), fontSize = 10.sp, modifier = Modifier.align(Alignment.BottomCenter).clickable { touchTab = 1 })
                    Text("◀", color = Color(0xFFA5B4FC), fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterStart).clickable { callbacks.onPrevious() })
                    Text("▶", color = Color(0xFFA5B4FC), fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterEnd).clickable { callbacks.onNext() })
                }
                // touch screen
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(216.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF09090B))
                        .border(3.dp, Color(0xFF3F3F46), RoundedCornerShape(6.dp))
                        .padding(5.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        listOf("HOME", "LETRAS", "FILA").forEachIndexed { index, label ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (touchTab == index) Color(0xFF34D399) else Color(0xFF27272A))
                                    .clickable { touchTab = index }
                                    .padding(vertical = 3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, fontFamily = FontFamily.Monospace, fontSize = 6.sp, fontWeight = FontWeight.Bold, color = if (touchTab == index) Color(0xFF02140C) else Color(0xFFA1A1AA))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    when (touchTab) {
                        1 -> InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, Color(0xFF34D399), callbacks.onSeekTo, Modifier.fillMaxSize(), textColor = Color(0xFFD1FAE5), mutedColor = Color(0xFF6EE7B7), surface = Color.Transparent, header = "LETRAS")
                        2 -> QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, Color(0xFF34D399), callbacks.onSkipToQueueIndex, Modifier.fillMaxSize(), textColor = Color(0xFFD1FAE5), mutedColor = Color(0xFF6EE7B7), surface = Color.Transparent, header = "FILA")
                        else -> Column(modifier = Modifier.fillMaxSize()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                listOf("BUSCAR", "IA MIX", "UIs").forEach {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Color(0xFF1E293B))
                                            .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f), RoundedCornerShape(3.dp))
                                            .padding(vertical = 5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(it, fontFamily = FontFamily.Monospace, fontSize = 5.sp, color = Color(0xFF7DD3FC))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            pb.queue.ifEmpty { listOf(track) }.take(6).forEachIndexed { index, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (index == pb.currentIndex) Color(0xFF34D399).copy(alpha = 0.2f) else Color.Transparent)
                                        .clickable { callbacks.onSkipToQueueIndex(index) }
                                        .padding(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${index + 1}", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFF34D399), modifier = Modifier.width(12.dp))
                                    Text(item.title, fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFE4E4E7), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Text(item.formattedDuration, fontFamily = FontFamily.Monospace, fontSize = 5.sp, color = Color(0xFF6EE7B7))
                                }
                            }
                        }
                    }
                }
                // ABXY
                Box(modifier = Modifier.size(82.dp)) {
                    AbxyButton("X", Color(0xFF38BDF8), Modifier.align(Alignment.TopCenter)) { touchTab = 1 }
                    AbxyButton("Y", Color(0xFF34D399), Modifier.align(Alignment.CenterStart)) { callbacks.onPrevious() }
                    AbxyButton("A", Color(0xFFF43F5E), Modifier.align(Alignment.CenterEnd)) { callbacks.onTogglePlayPause() }
                    AbxyButton("B", Color(0xFFFBBF24), Modifier.align(Alignment.BottomCenter)) { callbacks.onNext() }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                HardwareKey("L ◀ PREV", { callbacks.onPrevious() }, Modifier.weight(1f), container = Color(0xFF1E1B4B), contentColor = Color(0xFFA5B4FC), border = Color(0xFF6366F1).copy(alpha = 0.5f), fontSize = 6)
                HardwareKey(if (pb.isPlaying) "❚❚ PAUSE" else "▶ PLAY", { callbacks.onTogglePlayPause() }, Modifier.weight(1.4f), container = Color(0xFFF43F5E), contentColor = Color.White, fontSize = 6)
                HardwareKey("NEXT ▶ R", { callbacks.onNext() }, Modifier.weight(1f), container = Color(0xFF1E1B4B), contentColor = Color(0xFFA5B4FC), border = Color(0xFF6366F1).copy(alpha = 0.5f), fontSize = 6)
                RetroVolumeSlider(volume, Color(0xFF34D399), { volume = it; callbacks.onSetVolume(it) }, Modifier.weight(1.3f))
            }
        }
    }
}

@Composable
private fun AbxyButton(
    letter: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.25f))
            .border(2.dp, color, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(letter, fontFamily = FontFamily.Monospace, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

// ============================== 16. SYNTH OP-1 ==============================

@Composable
private fun RetroSynthOp1Player(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.8f) }
    var tapeRunning by remember { mutableStateOf(true) }
    val orange = Color(0xFFF97316)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF232326), Color(0xFF141416))))
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        PlayerTopBar("OP-1 SYNTH STUDIO · TAPE ENGINE", orange, callbacks)
        PlayerStatusBanner(pb, callbacks)
        Spacer(modifier = Modifier.height(4.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(20.dp, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFF4F4F5), Color(0xFFE4E4E7), Color(0xFFD4D4D8))))
                .border(2.dp, Color(0xFFA1A1AA), RoundedCornerShape(18.dp))
                .padding(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("teenage engineering", fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3F3F46))
                Spacer(modifier = Modifier.weight(1f))
                Text("OP-1 · UNIT 042", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF71717A))
                Spacer(modifier = Modifier.width(5.dp))
                LedDot(orange, pb.isPlaying, size = 6.dp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // coluna de knobs
                Column(modifier = Modifier.weight(0.42f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HardwareKnob("BLUE", Color(0xFF38BDF8), size = 38.dp, degrees = 32f)
                    HardwareKnob("GREEN", Color(0xFF34D399), size = 38.dp, degrees = -24f)
                    HardwareKnob("WHITE", Color(0xFFE4E4E7), size = 38.dp, degrees = 14f)
                    HardwareKnob("ORANGE", orange, size = 38.dp, degrees = 58f)
                }
                // display central
                Column(
                    modifier = Modifier
                        .weight(1.5f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF18181B))
                        .border(3.dp, Color(0xFF3F3F46), RoundedCornerShape(8.dp))
                        .padding(7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("TAPE 01", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = orange)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("${(pb.positionMs / 1000).toInt()}s", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFFA1A1AA))
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    TitleMarquee(track.title, Color(0xFFF4F4F5), Modifier.fillMaxWidth(), fontSize = 10)
                    Text(track.artist.uppercase(), fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = orange, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(5.dp))
                    WaveformStrip(
                        fraction = (pb.positionMs.toFloat() / pb.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f),
                        accent = orange,
                        isPlaying = pb.isPlaying && tapeRunning,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        bars = 30
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        listOf("SYNTH", "DRUM", "TAPE", "MIX").forEachIndexed { index, label ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (index == 2) orange else Color(0xFF27272A))
                                    .padding(vertical = 3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, fontFamily = FontFamily.Monospace, fontSize = 5.sp, fontWeight = FontWeight.Bold, color = if (index == 2) Color(0xFF18181B) else Color(0xFFA1A1AA))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    PlayerSeekBar(pb.positionMs, pb.durationMs, orange, callbacks.onSeekTo, inactiveColor = Color(0xFF3F3F46), textColor = Color(0xFFA1A1AA), barHeight = 3.dp, square = true, showThumb = false)
                }
                // coluna de fitas
                Column(modifier = Modifier.weight(0.55f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(98.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF27272A))
                            .border(2.dp, Color(0xFF52525B), RoundedCornerShape(6.dp))
                            .padding(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            CassetteReel(32.dp, pb.isPlaying && tapeRunning, orange, hubColor = Color(0xFFE4E4E7))
                            CassetteReel(32.dp, pb.isPlaying && tapeRunning, orange, hubColor = Color(0xFFE4E4E7))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        HardwareKey("◀◀", { callbacks.onPrevious() }, Modifier.weight(1f), container = Color(0xFFD4D4D8), contentColor = Color(0xFF18181B), fontSize = 6, shape = RoundedCornerShape(3.dp))
                        HardwareKey("▶", { tapeRunning = !tapeRunning }, Modifier.weight(1f), container = if (tapeRunning) Color(0xFF34D399) else Color(0xFFD4D4D8), contentColor = Color(0xFF18181B), fontSize = 7, shape = RoundedCornerShape(3.dp))
                        HardwareKey("▶▶", { callbacks.onNext() }, Modifier.weight(1f), container = Color(0xFFD4D4D8), contentColor = Color(0xFF18181B), fontSize = 6, shape = RoundedCornerShape(3.dp))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(3.dp))
                            .background(orange)
                            .clickable(onClick = callbacks.onTogglePlayPause)
                            .padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (pb.isPlaying) "PAUSE" else "PLAY", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color(0xFF18181B))
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            // teclado
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                listOf("C", "D", "E", "F", "G", "A", "B", "C").forEachIndexed { index, note ->
                    KeyboardKey(
                        note = note,
                        active = pb.isPlaying && index == (pb.currentIndex + 2) % 8,
                        accent = orange,
                        onClick = { if (index % 2 == 0) callbacks.onPrevious() else callbacks.onNext() },
                        modifier = Modifier.weight(1f),
                        sharp = false
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                EqBars(12, orange, pb.isPlaying, Modifier.weight(1f).height(16.dp))
                PlayerActionChip(if (showLyrics) "LETRA ON" else "LETRA", orange, { showLyrics = !showLyrics }, active = showLyrics, square = true)
                PlayerActionChip("FX", orange, callbacks.onOpenEqualizer, square = true)
            }
            Spacer(modifier = Modifier.height(4.dp))
            RetroVolumeSlider(volume, orange, { volume = it; callbacks.onSetVolume(it) })
            Spacer(modifier = Modifier.height(4.dp))
            if (showLyrics) {
                InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, orange, callbacks.onSeekTo, Modifier.fillMaxWidth().height(150.dp), textColor = Color(0xFF18181B), mutedColor = Color(0xFF71717A), surface = Color(0xFFF4F4F5), header = "TAPE NOTES")
            } else {
                QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, orange, callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(150.dp), textColor = Color(0xFF18181B), mutedColor = Color(0xFF71717A), surface = Color(0xFFF4F4F5), header = "TAPE SLOTS")
            }
        }
    }
}

// ============================== 17. FLIP CLOCK 77 ==============================

@Composable
private fun RetroFlipClockPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.8f) }
    val cream = Color(0xFFF5E6C8)
    val totalSeconds = (pb.positionMs / 1000).toInt()
    val mm = (totalSeconds / 60).toString().padStart(2, '0')
    val ss = (totalSeconds % 60).toString().padStart(2, '0')

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF2B241E), Color(0xFF171310))))
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        PlayerTopBar("FLIP CLOCK HI-FI 77 · AM/FM", Color(0xFFEF4444), callbacks)
        PlayerStatusBanner(pb, callbacks)
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.width(12.dp).height(460.dp).clip(RoundedCornerShape(3.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF6B4226), Color(0xFF3D2719)))))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .shadow(20.dp, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFF5E6C8), Color(0xFFE8D3AE))))
                    .border(2.dp, Color(0xFFB45309).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("SONIC", fontFamily = FontFamily.Serif, fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color(0xFF7C2D12), letterSpacing = 3.sp)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("AM · FM · SW", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF92400E))
                }
                Spacer(modifier = Modifier.height(6.dp))
                // flip clock
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FlipCardDigit(mm, Color(0xFF1C1917), Color(0xFF292524), Modifier.weight(1f))
                    FlipCardDigit(ss, Color(0xFF1C1917), Color(0xFF292524), Modifier.weight(1f))
                    Column(modifier = Modifier.weight(1.4f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("TRACK ${pb.currentIndex + 1}/${pb.queue.size.coerceAtLeast(1)}", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF92400E))
                        TitleMarquee(track.title, Color(0xFF1C1917), Modifier.fillMaxWidth(), fontSize = 10)
                        Text(track.artist, fontFamily = FontFamily.Serif, fontSize = 9.sp, color = Color(0xFF57534E), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        LedDot(Color(0xFFEF4444), pb.isPlaying, size = 6.dp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // speaker grille
                    Box(
                        modifier = Modifier
                            .weight(0.9f)
                            .height(148.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFD6C29C))
                            .border(2.dp, Color(0xFFB45309).copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                            .padding(6.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val step = 9.dp.toPx()
                            var y = step
                            while (y < size.height) {
                                drawLine(Color(0xFF7C5A34).copy(alpha = 0.55f), Offset(0f, y), Offset(size.width, y), strokeWidth = 2f)
                                y += step
                            }
                        }
                        Text("HI-FI", fontFamily = FontFamily.Serif, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C5A34), modifier = Modifier.align(Alignment.BottomCenter))
                    }
                    Column(modifier = Modifier.weight(1.1f)) {
                        PlayerAlbumArt(track, 74.dp, cornerRadius = 4, borderColor = Color(0xFF92400E))
                        Spacer(modifier = Modifier.height(5.dp))
                        EqBars(16, Color(0xFFB45309), pb.isPlaying, Modifier.fillMaxWidth().height(18.dp), secondaryColor = Color(0xFFEF4444))
                        Spacer(modifier = Modifier.height(5.dp))
                        VuMeter("L", Color(0xFFB45309), pb.isPlaying, Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(3.dp))
                        VuMeter("R", Color(0xFFB45309), pb.isPlaying, Modifier.fillMaxWidth(), alt = true)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HardwareKnob("TUNE", Color(0xFF92400E), size = 42.dp, degrees = 36f)
                    HardwareKnob("VOL", Color(0xFF92400E), size = 42.dp, degrees = -18f, onClick = callbacks.onOpenEqualizer)
                    Column(modifier = Modifier.weight(1f)) {
                        PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFFB45309), callbacks.onSeekTo, inactiveColor = Color(0xFFC4A47C), textColor = Color(0xFF7C5A34), barHeight = 4.dp, showThumb = false)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            HardwareKey("PREV", { callbacks.onPrevious() }, Modifier.weight(1f), container = Color(0xFFD6C29C), contentColor = Color(0xFF3F3F46), fontSize = 6, border = Color(0xFF92400E))
                            HardwareKey(if (pb.isPlaying) "PAUSE" else "PLAY", { callbacks.onTogglePlayPause() }, Modifier.weight(1.2f), container = Color(0xFFEF4444), contentColor = Color(0xFFFEF3C7), fontSize = 6, border = Color(0xFF991B1B))
                            HardwareKey("NEXT", { callbacks.onNext() }, Modifier.weight(1f), container = Color(0xFFD6C29C), contentColor = Color(0xFF3F3F46), fontSize = 6, border = Color(0xFF92400E))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                RetroVolumeSlider(volume, Color(0xFFB45309), { volume = it; callbacks.onSetVolume(it) })
                Spacer(modifier = Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    PlayerActionChip("RÁDIO", Color(0xFFB45309), { showLyrics = false }, active = !showLyrics)
                    PlayerActionChip("LETRAS", Color(0xFFB45309), { showLyrics = true }, active = showLyrics)
                }
                Spacer(modifier = Modifier.height(4.dp))
                if (showLyrics) {
                    InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, Color(0xFFB45309), callbacks.onSeekTo, Modifier.fillMaxWidth().height(150.dp), textColor = Color(0xFF1C1917), mutedColor = Color(0xFF78716C), surface = Color(0xFFEFE2C6), header = "FOLHA DE LETRAS")
                } else {
                    QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, Color(0xFFB45309), callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(150.dp), textColor = Color(0xFF1C1917), mutedColor = Color(0xFF78716C), surface = Color(0xFFEFE2C6), header = "ESTAÇÕES")
                }
            }
            Box(modifier = Modifier.width(12.dp).height(460.dp).clip(RoundedCornerShape(3.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF3D2719), Color(0xFF6B4226)))))
        }
    }
}

// ============================== 18. TAMAGOTCHI ==============================

@Composable
private fun RetroTamagotchiPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var volume by remember { mutableFloatStateOf(0.8f) }
    var petHappy by remember { mutableStateOf(true) }
    val pink = Color(0xFFF9A8D4)
    val mint = Color(0xFF6EE7B7)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF2A1220), Color(0xFF160A11))))
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PlayerTopBar("TAMAGOTCHI SOUND PET", pink, callbacks)
        PlayerStatusBanner(pb, callbacks)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .widthIn(max = 340.dp)
                .fillMaxWidth()
                .shadow(22.dp, RoundedCornerShape(topStart = 160.dp, topEnd = 160.dp, bottomStart = 96.dp, bottomEnd = 96.dp))
                .clip(RoundedCornerShape(topStart = 160.dp, topEnd = 160.dp, bottomStart = 96.dp, bottomEnd = 96.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFFFE4E6), Color(0xFFFBCFE8), Color(0xFFF9A8D4))))
                .border(3.dp, Color(0xFFFB7185), RoundedCornerShape(topStart = 160.dp, topEnd = 160.dp, bottomStart = 96.dp, bottomEnd = 96.dp))
                .padding(16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("SonicPet", fontFamily = FontFamily.Serif, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9F1239), letterSpacing = 2.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .size(182.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFC7D2B0))
                        .border(4.dp, Color(0xFF9F1239).copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                        .padding(8.dp)
                ) {
                    DotMatrixGrid(Modifier.fillMaxSize(), rows = 9, columns = 15, color = Color(0xFF4D5E3A).copy(alpha = 0.22f))
                    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("♥♥♥", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFF9F1239))
                            Spacer(modifier = Modifier.weight(1f))
                            Text(if (pb.isPlaying) "♪" else "z", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = Color(0xFF4D5E3A))
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        TamagotchiPet(playing = pb.isPlaying, happy = petHappy, accent = Color(0xFF4D5E3A), modifier = Modifier.size(76.dp))
                        Spacer(modifier = Modifier.weight(1f))
                        TitleMarquee(track.title, Color(0xFF37452A), Modifier.fillMaxWidth(), fontSize = 9)
                        Text(track.artist, fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF5B6B47), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EqBars(10, Color(0xFF9F1239), pb.isPlaying, Modifier.weight(1f).height(14.dp), secondaryColor = Color(0xFF4D5E3A))
                    Text("AGE 03 · 100%", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF9F1239))
                }
                Spacer(modifier = Modifier.height(8.dp))
                PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFF9F1239), callbacks.onSeekTo, inactiveColor = Color(0xFFFBCFE8), textColor = Color(0xFF9F1239), barHeight = 4.dp, showThumb = false)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TamagotchiButton("A", Color(0xFFFDE68A)) { petHappy = !petHappy }
                    TamagotchiButton(if (pb.isPlaying) "❚❚" else "▶", Color(0xFFFDE68A)) { callbacks.onTogglePlayPause() }
                    TamagotchiButton("B", Color(0xFFFDE68A)) { callbacks.onNext() }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFFB7185), modifier = Modifier.size(12.dp))
                    Text(if (petHappy) "Seu pet está feliz!" else "Seu pet quer carinho", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color(0xFF9F1239))
                }
                Spacer(modifier = Modifier.height(4.dp))
                RetroVolumeSlider(volume, Color(0xFF9F1239), { volume = it; callbacks.onSetVolume(it) })
                Spacer(modifier = Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    HardwareKey("PREV", { callbacks.onPrevious() }, Modifier.weight(1f), container = mint, contentColor = Color(0xFF064E3B), fontSize = 6, border = Color(0xFF34D399))
                    HardwareKey("MENU", callbacks.onOpenLyrics, Modifier.weight(1f), container = Color(0xFFFDE68A), contentColor = Color(0xFF78350F), fontSize = 6, border = Color(0xFFF59E0B))
                    HardwareKey("NEXT", { callbacks.onNext() }, Modifier.weight(1f), container = mint, contentColor = Color(0xFF064E3B), fontSize = 6, border = Color(0xFF34D399))
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF2A1220))
                .border(1.dp, pink.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            Text("NINHO DE MÚSICAS", fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = pink)
            Spacer(modifier = Modifier.height(4.dp))
            QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, pink, callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(150.dp), textColor = Color(0xFFFFE4E6), mutedColor = Color(0xFFF9A8D4), surface = Color.Transparent, header = "FILA")
        }
    }
}

@Composable
private fun TamagotchiPet(playing: Boolean, happy: Boolean, accent: Color, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "pet")
    val hop by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(900, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
        label = "petHop"
    )
    Canvas(modifier = modifier.graphicsLayer { translationY = if (playing) -hop * 4f * density else 0f }) {
        val px = size.minDimension / 14f
        fun block(col: Int, row: Int, w: Int, h: Int, color: Color) {
            drawRect(color, topLeft = Offset(col * px, row * px), size = Size(w * px, h * px))
        }
        // corpo
        block(4, 4, 6, 6, accent)
        block(3, 5, 8, 4, accent)
        // orelhas
        block(3, 3, 2, 2, accent)
        block(9, 3, 2, 2, accent)
        // olhos
        block(5, 6, 1, 2, Color(0xFFC7D2B0))
        block(8, 6, 1, 2, Color(0xFFC7D2B0))
        // boca
        if (happy) {
            block(6, 8, 2, 1, Color(0xFFC7D2B0))
            block(5, 7, 1, 1, Color(0xFFC7D2B0))
            block(8, 7, 1, 1, Color(0xFFC7D2B0))
        } else {
            block(6, 9, 2, 1, Color(0xFFC7D2B0))
        }
        // pés
        block(4, 10, 2, 1, accent)
        block(8, 10, 2, 1, accent)
        // notas
        if (playing) {
            block(11, 2, 1, 1, accent)
            block(12, 1, 1, 1, accent)
        }
    }
}

@Composable
private fun TamagotchiButton(label: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .shadow(5.dp, CircleShape)
            .clip(CircleShape)
            .background(color)
            .border(2.dp, Color(0xFF9F1239).copy(alpha = 0.35f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9F1239))
    }
}

// ============================== 19. KAWAII RADIO ==============================

@Composable
private fun RetroKawaiiRadioPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.8f) }
    var station by remember { mutableIntStateOf(1) }
    val peach = Color(0xFFFDBA74)
    val mint = Color(0xFF86EFAC)
    val lilac = Color(0xFFC4B5FD)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF241711), Color(0xFF160D09))))
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        PlayerTopBar("BENTO RADIO · KAWAII FM", peach, callbacks)
        PlayerStatusBanner(pb, callbacks)
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(18.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFFDE68A), Color(0xFFFBCFE8), Color(0xFFFED7AA))))
                .border(3.dp, peach, RoundedCornerShape(22.dp))
                .padding(10.dp)
        ) {
            Column {
                // antena
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(46.dp)
                        .align(Alignment.End)
                        .graphicsLayer { rotationZ = 18f; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f) }
                        .background(Brush.verticalGradient(listOf(Color(0xFFA1A1AA), Color(0xFF52525B))))
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // coluna esquerda
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFFBEB))
                                .border(2.dp, peach.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("KAWAII FM", fontFamily = FontFamily.Serif, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9A3412))
                            Text("88.${station} MHz", fontFamily = FontFamily.Monospace, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEA580C))
                            Spacer(modifier = Modifier.height(4.dp))
                            EqBars(12, Color(0xFFEA580C), pb.isPlaying, Modifier.fillMaxWidth().height(18.dp), secondaryColor = Color(0xFFDB2777))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(mint.copy(alpha = 0.6f))
                                .border(2.dp, Color(0xFF34D399), RoundedCornerShape(12.dp))
                                .clickable { station = (station % 9) + 1 }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.Radio, contentDescription = null, tint = Color(0xFF065F46), modifier = Modifier.size(22.dp))
                                Text("TROCAR ESTAÇÃO", fontFamily = FontFamily.Monospace, fontSize = 6.sp, fontWeight = FontWeight.Bold, color = Color(0xFF065F46))
                            }
                        }
                        PlayerAlbumArt(track, 92.dp, cornerRadius = 14, borderColor = Color(0xFFFB923C))
                        RetroVolumeSlider(volume, Color(0xFFEA580C), { volume = it; callbacks.onSetVolume(it) })
                    }
                    // coluna direita
                    Column(modifier = Modifier.weight(1.35f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFFFFBEB))
                                .border(2.dp, Color(0xFFFB923C), RoundedCornerShape(14.dp))
                                .padding(8.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("♡ TOCANDO AGORA", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDB2777))
                                    Spacer(modifier = Modifier.weight(1f))
                                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFFB7185), modifier = Modifier.size(11.dp))
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                TitleMarquee(track.title, Color(0xFF7C2D12), Modifier.fillMaxWidth(), fontSize = 11)
                                Text(track.artist, fontFamily = FontFamily.Serif, fontSize = 9.sp, color = Color(0xFF9A3412), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(5.dp))
                                WaveformStrip(
                                    fraction = (pb.positionMs.toFloat() / pb.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f),
                                    accent = Color(0xFFFB923C),
                                    isPlaying = pb.isPlaying,
                                    modifier = Modifier.fillMaxWidth().height(42.dp),
                                    bars = 24
                                )
                                PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFFFB923C), callbacks.onSeekTo, inactiveColor = Color(0xFFFED7AA), textColor = Color(0xFF9A3412), barHeight = 4.dp)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(lilac.copy(alpha = 0.55f))
                                    .border(2.dp, Color(0xFFA78BFA), RoundedCornerShape(12.dp))
                                    .clickable(onClick = callbacks.onPrevious)
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = Color(0xFF4C1D95))
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1.4f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.verticalGradient(listOf(Color(0xFFFB7185), Color(0xFFDB2777))))
                                    .border(2.dp, Color(0xFFFECDD3), RoundedCornerShape(16.dp))
                                    .clickable(onClick = callbacks.onTogglePlayPause)
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(lilac.copy(alpha = 0.55f))
                                    .border(2.dp, Color(0xFFA78BFA), RoundedCornerShape(12.dp))
                                    .clickable(onClick = callbacks.onNext)
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = Color(0xFF4C1D95))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            PlayerActionChip("RÁDIO", Color(0xFFEA580C), { showLyrics = false }, active = !showLyrics)
                            PlayerActionChip("LETRAS", Color(0xFFEA580C), { showLyrics = true }, active = showLyrics)
                            PlayerActionChip("FX", Color(0xFFEA580C), callbacks.onOpenEqualizer)
                        }
                        if (showLyrics) {
                            InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, Color(0xFFEA580C), callbacks.onSeekTo, Modifier.fillMaxWidth().height(170.dp), textColor = Color(0xFF7C2D12), mutedColor = Color(0xFF9A3412), surface = Color(0xFFFFFBEB), header = "LETRINHAS")
                        } else {
                            QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, Color(0xFFEA580C), callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(170.dp), textColor = Color(0xFF7C2D12), mutedColor = Color(0xFF9A3412), surface = Color(0xFFFFFBEB), header = "PLAYLIST DOCE")
                        }
                    }
                }
            }
        }
    }
}

// ============================== 20. PAGER BEEPER ==============================

@Composable
private fun RetroPagerBeeperPlayer(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.8f) }
    var page by remember { mutableIntStateOf(0) }
    val lime = Color(0xFFA3E635)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF20242A), Color(0xFF121418))))
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PlayerTopBar("PAGER BEEPER 95 · MOTOROLA", lime, callbacks)
        PlayerStatusBanner(pb, callbacks)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .shadow(20.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFE4E4E7), Color(0xFFA1A1AA), Color(0xFF71717A))))
                .border(2.dp, Color(0xFFF4F4F5).copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                .padding(12.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("MOTOROLA", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Black, color = Color(0xFF3F3F46), letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("BRAVO 95", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFF52525B))
                }
                Spacer(modifier = Modifier.height(6.dp))
                // LCD
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF9BA88B))
                        .border(3.dp, Color(0xFF3F3F46), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    DotMatrixGrid(Modifier.fillMaxSize(), rows = 8, columns = 20, color = Color(0xFF37452A).copy(alpha = 0.18f))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("MSG ${(page + 1).toString().padStart(2, '0')}/${pb.queue.size.coerceAtLeast(1).toString().padStart(2, '0')}", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2F3B24))
                            Spacer(modifier = Modifier.weight(1f))
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(4) { i ->
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height((5 + i * 2).dp)
                                            .background(if (i < 3) Color(0xFF2F3B24) else Color(0xFF6B7A5A))
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        TitleMarquee(track.title.uppercase(), Color(0xFF2F3B24), Modifier.fillMaxWidth(), fontSize = 10)
                        Text(track.artist.uppercase(), fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFF37452A), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when (page) {
                                0 -> "TOCANDO: ${track.title.uppercase()}"
                                1 -> "ARTISTA: ${track.artist.uppercase()}"
                                else -> "ALBUM: ${(track.album ?: "SINGLE").uppercase()}"
                            },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            color = Color(0xFF2F3B24),
                            maxLines = 3,
                            lineHeight = 9.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        EqBars(16, Color(0xFF2F3B24), pb.isPlaying, Modifier.fillMaxWidth().height(14.dp))
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                // botões de borracha
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PagerButton("◀", Color(0xFF3F3F46)) { page = (page + 2) % 3 }
                    PagerButton(if (pb.isPlaying) "❚❚" else "▶", Color(0xFF3F3F46)) { callbacks.onTogglePlayPause() }
                    PagerButton("▶", Color(0xFF3F3F46)) { page = (page + 1) % 3 }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    HardwareKey("PREV", { callbacks.onPrevious() }, Modifier.weight(1f), container = Color(0xFF52525B), contentColor = lime, fontSize = 6, border = Color(0xFF27272A))
                    HardwareKey(if (showLyrics) "LETRA" else "INFO", { showLyrics = !showLyrics }, Modifier.weight(1f), container = if (showLyrics) lime else Color(0xFF52525B), contentColor = if (showLyrics) Color(0xFF1A2E05) else lime, fontSize = 6, border = Color(0xFF27272A))
                    HardwareKey("NEXT", { callbacks.onNext() }, Modifier.weight(1f), container = Color(0xFF52525B), contentColor = lime, fontSize = 6, border = Color(0xFF27272A))
                }
                Spacer(modifier = Modifier.height(5.dp))
                PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFF3F3F46), callbacks.onSeekTo, inactiveColor = Color(0xFFD4D4D8), textColor = Color(0xFF3F3F46), barHeight = 4.dp, showThumb = false)
                RetroVolumeSlider(volume, Color(0xFF3F3F46), { volume = it; callbacks.onSetVolume(it) })
                Spacer(modifier = Modifier.height(5.dp))
                if (showLyrics) {
                    InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, Color(0xFF3F3F46), callbacks.onSeekTo, Modifier.fillMaxWidth().height(150.dp), textColor = Color(0xFF1C1917), mutedColor = Color(0xFF52525B), surface = Color(0xFFD4D4D8), header = "PÁGINA DE LETRAS", square = true)
                } else {
                    QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, Color(0xFF3F3F46), callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(150.dp), textColor = Color(0xFF1C1917), mutedColor = Color(0xFF52525B), surface = Color(0xFFD4D4D8), header = "MENSAGENS", square = true)
                }
            }
        }
    }
}

@Composable
private fun PagerButton(label: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(color)
            .border(2.dp, Color(0xFF18181B), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE4E4E7))
    }
}
