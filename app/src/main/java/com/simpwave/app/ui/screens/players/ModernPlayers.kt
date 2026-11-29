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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpwave.app.model.AppUiTheme
import com.simpwave.app.model.PlaybackState
import com.simpwave.app.model.Track
import com.simpwave.app.ui.components.ArtworkThumbnail
import com.simpwave.app.ui.components.PlayerCallbacks
import com.simpwave.app.ui.components.formatMillis
import com.simpwave.app.ui.theme.AlbumAura
import com.simpwave.app.ui.theme.DynamicAlbumBackground
import com.simpwave.app.ui.theme.GlassMarquee
import com.simpwave.app.ui.theme.GlassPill
import com.simpwave.app.ui.theme.LedDot
import com.simpwave.app.ui.theme.LiquidGlassLevel
import com.simpwave.app.ui.theme.LiquidGlassSurface
import com.simpwave.app.ui.theme.LiquidWaveBackdrop
import com.simpwave.app.ui.theme.ThemeEngineState
import com.simpwave.app.ui.theme.VuMeter
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun ModernPlayerDispatcher(
    theme: AppUiTheme,
    engineState: ThemeEngineState,
    callbacks: PlayerCallbacks
) {
    when (theme) {
        AppUiTheme.SIMPMUSIC_FLOW -> ModernSimpMusicFlow(engineState, callbacks)
        AppUiTheme.EDITORIAL_BROADSHEET -> ModernEditorial(engineState, callbacks)
        AppUiTheme.BENTO_STUDIO -> ModernBento(engineState, callbacks)
        AppUiTheme.SPATIAL_VINYL_SHELF -> ModernVinylShelf(engineState, callbacks)
        AppUiTheme.BRUTALIST_ZINE -> ModernBrutalist(engineState, callbacks)
        AppUiTheme.KARAOKE_STAGE -> ModernKaraoke(engineState, callbacks)
        AppUiTheme.CAR_HUD -> ModernCarHud(engineState, callbacks)
        AppUiTheme.ZEN_MINIMAL -> ModernZen(engineState, callbacks)
        AppUiTheme.CYBER_SAMPLER -> ModernCyberSampler(engineState, callbacks)
        AppUiTheme.VINYL_LINER -> ModernVinylLiner(engineState, callbacks)
        AppUiTheme.SPATIAL_GLASS -> ModernSpatialGlass(engineState, callbacks)
        AppUiTheme.WAVEFORM_TIMELINE -> ModernWaveformTimeline(engineState, callbacks)
        AppUiTheme.FM_CONSOLE -> ModernFmConsole(engineState, callbacks)
        AppUiTheme.KINETIC_POSTER -> ModernKineticPoster(engineState, callbacks)
        AppUiTheme.AMBIENT_CINEMA -> ModernAmbientCinema(engineState, callbacks)
        AppUiTheme.TACTILE_SCULPTED -> ModernTactile(engineState, callbacks)
        AppUiTheme.NORDIC_CATALOG -> ModernNordic(engineState, callbacks)
        else -> ModernSimpMusicFlow(engineState, callbacks)
    }
}

private fun fractionOf(pb: PlaybackState): Float =
    (pb.positionMs.toFloat() / pb.durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

private fun activeLyricIndex(engineState: ThemeEngineState, positionMs: Long): Int {
    val lines = engineState.lyricsState.lyrics?.lines.orEmpty()
    val effective = positionMs - engineState.lyricsOffsetMs
    return lines.indexOfLast { (it.timestampMs ?: 0L) <= effective }
}

// ============================== 1. SIMPMUSIC FLOW ==============================

@Composable
private fun ModernSimpMusicFlow(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val palette = engineState.artworkPalette
    val accent = palette.vibrant

    DynamicAlbumBackground(
        thumbnailUrl = track.thumbnailUrl,
        palette = palette,
        isPlaying = pb.isPlaying,
        modifier = Modifier.fillMaxSize(),
        liquidLevel = engineState.liquidGlassLevel,
        dim = 0.66f,
        showScanlines = false
    ) {
        LiquidWaveBackdrop(palette = palette, isPlaying = pb.isPlaying, modifier = Modifier.fillMaxSize(), alpha = 0.26f)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PlayerTopBar("SIMPMUSIC FLOW", accent, callbacks, titleColor = Color.White)
            PlayerStatusBanner(pb, callbacks)
            Spacer(modifier = Modifier.height(4.dp))
            Box(contentAlignment = Alignment.Center) {
                AlbumAura(palette = palette, isPlaying = pb.isPlaying, modifier = Modifier.size(300.dp))
                PlayerAlbumArt(track, 216.dp, cornerRadius = 26, borderColor = Color.White.copy(alpha = 0.28f))
            }
            Spacer(modifier = Modifier.height(12.dp))
            GlassPill(text = if (pb.isPlaying) "LIQUID GLASS · 60 FPS" else "PAUSADO · LIQUID GLASS", accent = accent)
            Spacer(modifier = Modifier.height(8.dp))
            Text(track.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center, maxLines = 2, lineHeight = 25.sp)
            Text(track.artist, fontSize = 13.sp, color = Color.White.copy(alpha = 0.62f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(10.dp))
            PlayerSeekBar(pb.positionMs, pb.durationMs, accent, callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.14f), textColor = Color.White.copy(alpha = 0.55f), barHeight = 5.dp)
            Spacer(modifier = Modifier.height(4.dp))
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                level = engineState.liquidGlassLevel,
                shape = RoundedCornerShape(30.dp),
                accent = accent,
                tint = Color(0xFF080B12),
                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 8.dp)
            ) {
                PlayerTransport(
                    callbacks = callbacks,
                    isPlaying = pb.isPlaying,
                    accent = accent,
                    container = Color.White.copy(alpha = 0.10f),
                    playContainer = accent,
                    playIconTint = Color.Black,
                    shuffleEnabled = pb.shuffleEnabled,
                    repeatMode = pb.repeatMode
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlayerActionChip("LETRAS", accent, callbacks.onOpenLyrics)
                PlayerActionChip("FILA", accent, callbacks.onOpenQueue)
                PlayerActionChip("AUDIO FX", accent, callbacks.onOpenEqualizer)
                PlayerActionChip(if (engineState.likedTrackIds.contains(track.id)) "♥" else "♡", accent, { callbacks.onToggleLike(track) })
            }
            Spacer(modifier = Modifier.height(10.dp))
            InlineLyricsPanel(
                lyricsState = engineState.lyricsState,
                positionMs = pb.positionMs,
                offsetMs = engineState.lyricsOffsetMs,
                accent = accent,
                onSeekTo = callbacks.onSeekTo,
                modifier = Modifier.fillMaxWidth().height(180.dp),
                textColor = Color.White,
                mutedColor = Color.White.copy(alpha = 0.40f),
                surface = Color.White.copy(alpha = 0.04f),
                header = "LETRAS · SPICY"
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

// ============================== 2. EDITORIAL BROADSHEET ==============================

@Composable
private fun ModernEditorial(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val paper = Color(0xFF141311)
    val ink = Color(0xFFE7E5E4)
    val green = Color(0xFF16A34A)
    var tab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(paper)
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
    ) {
        PlayerTopBar("THE SONIC TIMES", green, callbacks, titleColor = ink)
        PlayerStatusBanner(pb, callbacks)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("EDIÇÃO 04 · SÁBADO", fontFamily = FontFamily.Monospace, fontSize = 7.sp, letterSpacing = 1.4.sp, color = ink.copy(alpha = 0.55f))
            Spacer(modifier = Modifier.weight(1f))
            Text("R$ 0,00 · DIGITAL", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = ink.copy(alpha = 0.55f))
        }
        Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(ink).padding(top = 2.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "O ÁLBUM COMO\nMANIFESTO",
            fontFamily = FontFamily.Serif,
            fontSize = 34.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Black,
            color = ink
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "A faixa que você ouve agora, dissecada em tempo real — capa, créditos, letra e o pulso da reprodução.",
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = ink.copy(alpha = 0.72f)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(1.25f)) {
                PlayerAlbumArt(track, 168.dp, cornerRadius = 0, borderColor = ink.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(4.dp))
                Text("FOTO · CAPA OFICIAL", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = ink.copy(alpha = 0.45f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(track.title, fontFamily = FontFamily.Serif, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = ink, lineHeight = 23.sp)
                Text("por ${track.artist}", fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 12.sp, color = green)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "“${track.album ?: "Single"}” chega como um editorial sonoro: cada compasso é uma linha, cada refrão uma manchete.",
                    fontFamily = FontFamily.Serif,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = ink.copy(alpha = 0.78f)
                )
            }
            Column(modifier = Modifier.weight(0.75f)) {
                Text("ÍNDICE", fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = green)
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ink.copy(alpha = 0.25f)).padding(top = 1.dp))
                Spacer(modifier = Modifier.height(4.dp))
                val queue = pb.queue.ifEmpty { listOf(track) }
                queue.take(6).forEachIndexed { index, item ->
                    val active = index == pb.currentIndex
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { callbacks.onSkipToQueueIndex(index) }
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = (index + 1).toString().padStart(2, '0') + " · " + item.title,
                            fontFamily = FontFamily.Serif,
                            fontSize = 10.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            color = if (active) green else ink.copy(alpha = 0.82f),
                            maxLines = 2,
                            lineHeight = 12.sp
                        )
                        Text(item.artist, fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = ink.copy(alpha = 0.42f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ink.copy(alpha = 0.12f)).padding(top = 1.dp))
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("TEMPO REAL", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = ink.copy(alpha = 0.45f))
                Text("${(fractionOf(pb) * 100).toInt()}% LIDO", fontFamily = FontFamily.Serif, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ink)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(ink))
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PlayerActionChip("MATÉRIA", green, { tab = 0 }, active = tab == 0, square = true)
            PlayerActionChip("LETRAS", green, { tab = 1 }, active = tab == 1, square = true)
            PlayerActionChip("ARQUIVO", green, { tab = 2 }, active = tab == 2, square = true)
        }
        Spacer(modifier = Modifier.height(6.dp))
        if (tab == 1) {
            InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, green, callbacks.onSeekTo, Modifier.fillMaxWidth().height(180.dp), textColor = ink, mutedColor = ink.copy(alpha = 0.42f), surface = Color(0xFF1E1C19), header = "TRANSCRIÇÃO", square = true)
        } else {
            QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, green, callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(180.dp), textColor = ink, mutedColor = ink.copy(alpha = 0.42f), surface = Color(0xFF1E1C19), header = if (tab == 2) "ARQUIVO" else "PAUTA", square = true)
        }
        Spacer(modifier = Modifier.height(8.dp))
        PlayerSeekBar(pb.positionMs, pb.durationMs, green, callbacks.onSeekTo, inactiveColor = ink.copy(alpha = 0.18f), textColor = ink.copy(alpha = 0.5f), barHeight = 3.dp, square = true, showThumb = false)
        PlayerTransport(callbacks, pb.isPlaying, green, container = Color.Transparent, iconTint = ink, playContainer = green, playIconTint = Color(0xFF052E16), shuffleEnabled = pb.shuffleEnabled, repeatMode = pb.repeatMode)
    }
}

// ============================== 3. BENTO STUDIO ==============================

@Composable
private fun ModernBento(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val lime = Color(0xFFA3E635)
    val sky = Color(0xFF38BDF8)
    val level = engineState.liquidGlassLevel

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0B0F13))) {
        AlbumAura(engineState.artworkPalette, pb.isPlaying, Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            PlayerTopBar("BENTO STUDIO · GRID 04", lime, callbacks, titleColor = Color.White)
            PlayerStatusBanner(pb, callbacks)
            Spacer(modifier = Modifier.height(4.dp))
            // card herói
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                level = level,
                shape = RoundedCornerShape(22.dp),
                accent = lime,
                tint = Color(0xFF10161C),
                contentPadding = PaddingValues(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PlayerAlbumArt(track, 112.dp, cornerRadius = 16, borderColor = lime.copy(alpha = 0.45f))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("NOW / 01", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = lime)
                        Text(track.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 2, lineHeight = 20.sp)
                        Text(track.artist, fontSize = 11.sp, color = Color.White.copy(alpha = 0.55f), maxLines = 1)
                        Spacer(modifier = Modifier.height(8.dp))
                        EqBars(16, lime, pb.isPlaying, Modifier.fillMaxWidth().height(22.dp), secondaryColor = sky)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BentoCard("BPM", "124", "SYNC", lime, Modifier.weight(1f))
                BentoCard("TOM", "A min", "KEY", sky, Modifier.weight(1f))
                BentoCard("ENERGIA", "${(fractionOf(pb) * 100).toInt()}%", "LIVE", Color(0xFFF472B6), Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                level = level,
                shape = RoundedCornerShape(18.dp),
                accent = sky,
                tint = Color(0xFF0D1318),
                contentPadding = PaddingValues(10.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("TIMELINE", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = sky)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(formatMillis(pb.positionMs) + " / " + formatMillis(pb.durationMs), fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color.White.copy(alpha = 0.5f))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    WaveformStrip(fractionOf(pb), sky, pb.isPlaying, Modifier.fillMaxWidth().height(46.dp), bars = 44)
                    PlayerSeekBar(pb.positionMs, pb.durationMs, sky, callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.12f), textColor = Color.White.copy(alpha = 0.45f), barHeight = 3.dp, showThumb = false)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassSurface(
                    modifier = Modifier.weight(1.3f).height(190.dp),
                    level = level,
                    shape = RoundedCornerShape(18.dp),
                    accent = lime,
                    tint = Color(0xFF0D1318),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    Column {
                        Text("FILA · ${pb.queue.size}", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = lime)
                        Spacer(modifier = Modifier.height(4.dp))
                        QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, lime, callbacks.onSkipToQueueIndex, Modifier.fillMaxSize(), textColor = Color.White, mutedColor = Color.White.copy(alpha = 0.45f), surface = Color.Transparent, header = "UP NEXT", showIndex = false)
                    }
                }
                LiquidGlassSurface(
                    modifier = Modifier.weight(1f).height(190.dp),
                    level = level,
                    shape = RoundedCornerShape(18.dp),
                    accent = Color(0xFFF472B6),
                    tint = Color(0xFF0D1318),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    Column {
                        Text("LETRA", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFFF472B6))
                        Spacer(modifier = Modifier.height(4.dp))
                        InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, Color(0xFFF472B6), callbacks.onSeekTo, Modifier.fillMaxSize(), textColor = Color.White, mutedColor = Color.White.copy(alpha = 0.4f), surface = Color.Transparent, header = "SYNC")
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                level = level,
                shape = RoundedCornerShape(24.dp),
                accent = lime,
                tint = Color(0xFF10161C),
                contentPadding = PaddingValues(6.dp)
            ) {
                PlayerTransport(callbacks, pb.isPlaying, lime, container = Color.White.copy(alpha = 0.08f), playContainer = lime, playIconTint = Color(0xFF0B0F13), shuffleEnabled = pb.shuffleEnabled, repeatMode = pb.repeatMode)
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun BentoCard(label: String, value: String, sub: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        Text(label, fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = accent)
        Text(value, fontFamily = FontFamily.Monospace, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(sub, fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color.White.copy(alpha = 0.35f))
    }
}

// ============================== 4. SPATIAL VINYL SHELF ==============================

@Composable
private fun ModernVinylShelf(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val queue = pb.queue.ifEmpty { listOf(track) }
    val prev = queue.getOrNull((pb.currentIndex - 1 + queue.size) % queue.size) ?: track
    val next = queue.getOrNull((pb.currentIndex + 1) % queue.size) ?: track
    val cream = Color(0xFFF5E6D3)
    val wood = Color(0xFF8B5E34)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF241B14), Color(0xFF120D09))))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(wood.copy(alpha = 0.16f), radius = size.width * 0.55f, center = Offset(size.width * 0.5f, size.height * 0.32f))
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PlayerTopBar("SPATIAL VINYL SHELF", cream, callbacks, titleColor = cream)
            PlayerStatusBanner(pb, callbacks)
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                contentAlignment = Alignment.Center
            ) {
                ShelfCover(prev, 118.dp, -22f, 0.72f, Color(0xFFB08A63))
                ShelfCover(next, 118.dp, 22f, 0.72f, Color(0xFFB08A63))
                Box(
                    modifier = Modifier
                        .graphicsLayer { rotationZ = -2.5f }
                        .shadow(24.dp, RoundedCornerShape(10.dp))
                ) {
                    PlayerAlbumArt(track, 190.dp, cornerRadius = 8, borderColor = cream.copy(alpha = 0.5f))
                }
                // reflexo
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                        .size(width = 190.dp, height = 26.dp)
                        .graphicsLayer { scaleY = -1f; alpha = 0.20f }
                ) {
                    PlayerAlbumArt(track, 190.dp, cornerRadius = 8)
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF3D2719), wood, Color(0xFF3D2719))))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(track.title, fontFamily = FontFamily.Serif, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = cream, textAlign = TextAlign.Center, maxLines = 2, lineHeight = 24.sp)
            Text("${track.artist} · ${track.album ?: "Single"}", fontFamily = FontFamily.Serif, fontSize = 12.sp, color = cream.copy(alpha = 0.55f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(8.dp))
            PlayerSeekBar(pb.positionMs, pb.durationMs, Color(0xFFD6B48A), callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.10f), textColor = cream.copy(alpha = 0.45f), barHeight = 4.dp)
            PlayerTransport(callbacks, pb.isPlaying, Color(0xFFD6B48A), container = Color.White.copy(alpha = 0.06f), playContainer = cream, playIconTint = Color(0xFF241B14), shuffleEnabled = pb.shuffleEnabled, repeatMode = pb.repeatMode)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlayerActionChip("PRATELEIRA", cream, callbacks.onOpenQueue)
                PlayerActionChip("ENCARTE", cream, callbacks.onOpenLyrics)
                PlayerActionChip("GIRAR 33⅓", cream, {})
            }
            Spacer(modifier = Modifier.height(8.dp))
            QueuePanel(queue, pb.currentIndex, Color(0xFFD6B48A), callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(170.dp), textColor = cream, mutedColor = cream.copy(alpha = 0.45f), surface = Color.White.copy(alpha = 0.04f), header = "LPS NA PRATELEIRA")
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ShelfCover(track: Track, size: androidx.compose.ui.unit.Dp, rotation: Float, alpha: Float, border: Color) {
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                rotationZ = rotation
                this.alpha = alpha
                translationX = if (rotation < 0) -78f * density else 78f * density
                translationY = 16f * density
            }
    ) {
        PlayerAlbumArt(track, size, cornerRadius = 6, borderColor = border.copy(alpha = 0.5f))
    }
}

// ============================== 5. BRUTALIST ZINE ==============================

@Composable
private fun ModernBrutalist(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val paper = Color(0xFFFACC15)
    val ink = Color(0xFF111111)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(paper)
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = callbacks.onDismiss) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Minimizar", tint = ink)
            }
            Box(
                modifier = Modifier
                    .graphicsLayer { rotationZ = -4f }
                    .background(ink)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text("ISSUE 04", fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Black, color = paper)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text("NO FUTURE / NO FILTER", fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = ink)
        }
        PlayerStatusBanner(pb, callbacks)
        Box(modifier = Modifier.fillMaxWidth().height(6.dp).background(ink))
        Text(
            text = track.title.uppercase(),
            fontFamily = FontFamily.SansSerif,
            fontSize = 40.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Black,
            color = ink
        )
        Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(ink))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("BY ${track.artist.uppercase()}", fontFamily = FontFamily.Monospace, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ink)
            Spacer(modifier = Modifier.weight(1f))
            Text(if (pb.isPlaying) "▶ PLAYING" else "❚❚ PAUSED", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = ink)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(4.dp, ink)
                .padding(6.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
                PlayerAlbumArt(track, 210.dp, cornerRadius = 0, borderColor = ink)
                DotMatrixGrid(Modifier.fillMaxSize(), rows = 22, columns = 26, color = Color.Black.copy(alpha = 0.20f))
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .graphicsLayer { rotationZ = 6f }
                        .background(paper)
                        .border(3.dp, ink)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("${(fractionOf(pb) * 100).toInt()}%", fontFamily = FontFamily.Monospace, fontSize = 13.sp, fontWeight = FontWeight.Black, color = ink)
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .background(ink)
                    .clickable(onClick = callbacks.onPrevious),
                contentAlignment = Alignment.Center
            ) { Text("<<", fontFamily = FontFamily.Monospace, fontSize = 18.sp, fontWeight = FontWeight.Black, color = paper) }
            Box(
                modifier = Modifier
                    .weight(1.6f)
                    .height(48.dp)
                    .background(if (pb.isPlaying) Color(0xFFDC2626) else ink)
                    .border(3.dp, ink)
                    .clickable(onClick = callbacks.onTogglePlayPause),
                contentAlignment = Alignment.Center
            ) { Text(if (pb.isPlaying) "STOP" else "PLAY", fontFamily = FontFamily.Monospace, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White) }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .background(ink)
                    .clickable(onClick = callbacks.onNext),
                contentAlignment = Alignment.Center
            ) { Text(">>", fontFamily = FontFamily.Monospace, fontSize = 18.sp, fontWeight = FontWeight.Black, color = paper) }
        }
        Spacer(modifier = Modifier.height(6.dp))
        PlayerSeekBar(pb.positionMs, pb.durationMs, ink, callbacks.onSeekTo, inactiveColor = ink.copy(alpha = 0.18f), textColor = ink, barHeight = 6.dp, square = true, showThumb = false)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            PlayerActionChip("TRACKLIST", ink, callbacks.onOpenQueue, square = true)
            PlayerActionChip("LYRICS", ink, callbacks.onOpenLyrics, square = true)
            PlayerActionChip("EQ", ink, callbacks.onOpenEqualizer, square = true)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(ink))
        Text("XEROX · 1 COLOR · 100 COPIES", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = ink.copy(alpha = 0.65f), modifier = Modifier.padding(vertical = 4.dp))
        QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, ink, callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(160.dp), textColor = ink, mutedColor = ink.copy(alpha = 0.5f), surface = Color(0xFFFFF7CC), header = "SIDE B", square = true)
    }
}

// ============================== 6. KARAOKE STAGE ==============================

@Composable
private fun ModernKaraoke(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val lines = engineState.lyricsState.lyrics?.lines.orEmpty()
    val active = activeLyricIndex(engineState, pb.positionMs)
    val magenta = Color(0xFFE879F9)
    val blue = Color(0xFF60A5FA)
    val transition = rememberInfiniteTransition(label = "spotlights")
    val sweep by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Reverse), label = "sweep")

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF12071A))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val top = Offset(size.width * 0.5f, -size.height * 0.10f)
            drawCircle(
                brush = Brush.radialGradient(listOf(magenta.copy(alpha = 0.30f), Color.Transparent), center = Offset(size.width * (0.2f + sweep * 0.3f), size.height * 0.15f), radius = size.width * 0.7f),
                radius = size.width * 0.7f,
                center = Offset(size.width * (0.2f + sweep * 0.3f), size.height * 0.15f)
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(blue.copy(alpha = 0.24f), Color.Transparent), center = Offset(size.width * (0.8f - sweep * 0.25f), size.height * 0.2f), radius = size.width * 0.6f),
                radius = size.width * 0.6f,
                center = Offset(size.width * (0.8f - sweep * 0.25f), size.height * 0.2f)
            )
            drawLine(Color.White.copy(alpha = 0.05f), top, Offset(size.width * 0.1f, size.height), strokeWidth = 2f)
            drawLine(Color.White.copy(alpha = 0.05f), top, Offset(size.width * 0.9f, size.height), strokeWidth = 2f)
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PlayerTopBar("KARAOKE STAGE", magenta, callbacks, titleColor = Color.White)
            PlayerStatusBanner(pb, callbacks)
            Spacer(modifier = Modifier.height(6.dp))
            Text("NOW SINGING", fontFamily = FontFamily.Monospace, fontSize = 8.sp, letterSpacing = 3.sp, color = magenta)
            Text(track.title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center, maxLines = 2, lineHeight = 21.sp)
            Text(track.artist, fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.Black.copy(alpha = 0.30f))
                    .border(1.dp, magenta.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                if (lines.isEmpty()) {
                    Text("♪ ${track.title} ♪", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color.White, textAlign = TextAlign.Center)
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = lines.getOrNull((active - 1).coerceAtLeast(0))?.text ?: "",
                            fontSize = 15.sp,
                            color = Color.White.copy(alpha = 0.32f),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = lines.getOrNull(active)?.text ?: "♪",
                            fontSize = 30.sp,
                            lineHeight = 33.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(modifier = Modifier.fillMaxWidth(0.6f).height(3.dp).clip(RoundedCornerShape(50)).background(Brush.horizontalGradient(listOf(magenta, blue))))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = lines.getOrNull(active + 1)?.text ?: "",
                            fontSize = 15.sp,
                            color = Color.White.copy(alpha = 0.32f),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlayerActionChip("-100ms", magenta, { callbacks.onAdjustLyricsOffset(-100L) })
                PlayerActionChip("+100ms", magenta, { callbacks.onAdjustLyricsOffset(100L) })
                PlayerActionChip("RESET", magenta, callbacks.onResetLyricsOffset)
            }
            Spacer(modifier = Modifier.height(10.dp))
            PlayerSeekBar(pb.positionMs, pb.durationMs, magenta, callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.12f), textColor = Color.White.copy(alpha = 0.45f), barHeight = 5.dp)
            PlayerTransport(callbacks, pb.isPlaying, magenta, container = Color.White.copy(alpha = 0.06f), playContainer = magenta, playIconTint = Color(0xFF12071A), shuffleEnabled = pb.shuffleEnabled, repeatMode = pb.repeatMode)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlayerActionChip("MIC CHECK", blue, callbacks.onOpenEqualizer)
                PlayerActionChip("FILA", blue, callbacks.onOpenQueue)
                PlayerActionChip("LETRA COMPLETA", blue, callbacks.onOpenLyrics)
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

// ============================== 7. CAR HUD ==============================

@Composable
private fun ModernCarHud(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val cyan = Color(0xFF22D3EE)
    val orange = Color(0xFFFB923C)

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF05080B))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(cyan.copy(alpha = 0.08f), radius = size.width * 0.6f, center = Offset(size.width * 0.85f, size.height * 0.1f))
            drawCircle(orange.copy(alpha = 0.06f), radius = size.width * 0.5f, center = Offset(size.width * 0.1f, size.height * 0.9f))
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            PlayerTopBar("CAR HUD · DRIVE MODE", cyan, callbacks, titleColor = Color.White)
            PlayerStatusBanner(pb, callbacks)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("SPEED", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = cyan)
                Spacer(modifier = Modifier.weight(1f))
                Text("${(fractionOf(pb) * 124).toInt()} BPM", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = orange)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.size(150.dp), contentAlignment = Alignment.Center) {
                    ProgressRing(fractionOf(pb), cyan, Color.White.copy(alpha = 0.10f), Modifier.fillMaxSize(), strokeWidth = 10.dp)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${(fractionOf(pb) * 100).toInt()}", fontFamily = FontFamily.Monospace, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("KM/H", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = cyan)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("DESTINO", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = orange)
                    Text(track.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 2, lineHeight = 22.sp)
                    Text(track.artist, fontSize = 12.sp, color = Color.White.copy(alpha = 0.55f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(6.dp))
                    LedMeter(14, cyan, pb.isPlaying, Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("AUTO · ${if (pb.shuffleEnabled) "SHUFFLE" else "ROTA"} · ${pb.repeatMode.name}", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color.White.copy(alpha = 0.4f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(76.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, cyan.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                        .clickable(onClick = callbacks.onPrevious),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = Color.White, modifier = Modifier.size(36.dp)) }
                Box(
                    modifier = Modifier
                        .weight(1.5f)
                        .height(76.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.horizontalGradient(listOf(cyan, Color(0xFF0EA5E9))))
                        .clickable(onClick = callbacks.onTogglePlayPause),
                    contentAlignment = Alignment.Center
                ) { Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF041014), modifier = Modifier.size(40.dp)) }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(76.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, cyan.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                        .clickable(onClick = callbacks.onNext),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = Color.White, modifier = Modifier.size(36.dp)) }
            }
            Spacer(modifier = Modifier.height(8.dp))
            PlayerSeekBar(pb.positionMs, pb.durationMs, cyan, callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.12f), textColor = Color.White.copy(alpha = 0.5f), barHeight = 6.dp, showThumb = false)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, cyan.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                        .padding(8.dp)
                ) {
                    Text("PRÓXIMAS SAÍDAS", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = cyan)
                    QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, cyan, callbacks.onSkipToQueueIndex, Modifier.fillMaxSize(), textColor = Color.White, mutedColor = Color.White.copy(alpha = 0.4f), surface = Color.Transparent, header = "ROTA", showIndex = false)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, orange.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                        .padding(8.dp)
                ) {
                    Text("LETRA", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = orange)
                    InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, orange, callbacks.onSeekTo, Modifier.fillMaxSize(), textColor = Color.White, mutedColor = Color.White.copy(alpha = 0.4f), surface = Color.Transparent, header = "SYNC")
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

// ============================== 8. ZEN MINIMAL ==============================

@Composable
private fun ModernZen(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val ink = Color(0xFFE2E8F0)
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0B0E14), Color(0xFF07090D))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PlayerTopBar("ZEN", ink.copy(alpha = 0.8f), callbacks, titleColor = ink.copy(alpha = 0.8f))
            PlayerStatusBanner(pb, callbacks)
            Spacer(modifier = Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                contentAlignment = Alignment.Center
            ) {
                // cartões empilhados em parallax
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .graphicsLayer { translationY = 26f * density; scaleX = 0.86f; scaleY = 0.86f; alpha = 0.25f }
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF1E2430))
                )
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .graphicsLayer { translationY = 12f * density; scaleX = 0.94f; scaleY = 0.94f; alpha = 0.5f }
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF262E3C))
                )
                Box(
                    modifier = Modifier
                        .size(232.dp)
                        .shadow(18.dp, RoundedCornerShape(22.dp))
                ) {
                    PlayerAlbumArt(track, 232.dp, cornerRadius = 22, borderColor = Color.White.copy(alpha = 0.12f))
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(track.title, fontSize = 24.sp, fontWeight = FontWeight.Light, color = ink, textAlign = TextAlign.Center, maxLines = 2, lineHeight = 28.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(track.artist.uppercase(), fontFamily = FontFamily.Monospace, fontSize = 9.sp, letterSpacing = 2.sp, color = ink.copy(alpha = 0.45f), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(22.dp))
            PlayerSeekBar(pb.positionMs, pb.durationMs, ink.copy(alpha = 0.85f), callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.08f), textColor = ink.copy(alpha = 0.35f), barHeight = 2.dp, showThumb = false)
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(26.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = callbacks.onPrevious, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = ink.copy(alpha = 0.7f))
                }
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(1.dp, ink.copy(alpha = 0.4f), CircleShape)
                        .clickable(onClick = callbacks.onTogglePlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = ink, modifier = Modifier.size(28.dp))
                }
                IconButton(onClick = callbacks.onNext, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = ink.copy(alpha = 0.7f))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (expanded) "A letra aparece aqui, sem pressa." else "toque para revelar",
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontSize = 12.sp,
                color = ink.copy(alpha = 0.4f),
                modifier = Modifier.clickable { expanded = !expanded }
            )
            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, ink, callbacks.onSeekTo, Modifier.fillMaxWidth().height(200.dp), textColor = ink, mutedColor = ink.copy(alpha = 0.3f), surface = Color.White.copy(alpha = 0.03f), header = "LETRAS")
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PlayerActionChip("FILA", ink, callbacks.onOpenQueue)
                PlayerActionChip("FX", ink, callbacks.onOpenEqualizer)
                PlayerActionChip(if (engineState.likedTrackIds.contains(track.id)) "♥" else "♡", ink, { callbacks.onToggleLike(track) })
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

// ============================== 9. CYBER SAMPLER ==============================

@Composable
private fun ModernCyberSampler(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val lime = Color(0xFFA3E635)
    val purple = Color(0xFFC084FC)
    var pad by remember { mutableIntStateOf(0) }
    val pads = listOf("KICK", "SNR", "HAT", "CLAP", "BASS", "LEAD", "PAD", "FX", "CUT", "RES", "GLD", "ECH", "VIN", "TAP", "SYN", "OUT")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF08080A))
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        PlayerTopBar("CYBER SAMPLER MPC-24", lime, callbacks, titleColor = Color.White)
        PlayerStatusBanner(pb, callbacks)
        Row(verticalAlignment = Alignment.CenterVertically) {
            LedDot(lime, pb.isPlaying, size = 6.dp)
            Spacer(modifier = Modifier.width(5.dp))
            Text("BANK A · 16 PADS · 48KHZ", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = lime)
            Spacer(modifier = Modifier.weight(1f))
            Text("PAD ${(pad + 1).toString().padStart(2, '0')}", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = purple)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .weight(1.15f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF111114))
                    .border(2.dp, Color(0xFF27272A), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlayerAlbumArt(track, 58.dp, cornerRadius = 4, borderColor = lime.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.width(7.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            TitleMarquee(track.title, Color.White, Modifier.fillMaxWidth(), fontSize = 9)
                            Text(track.artist, fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = lime, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    WaveformStrip(fractionOf(pb), lime, pb.isPlaying, Modifier.fillMaxWidth().height(64.dp), bars = 40)
                    Spacer(modifier = Modifier.height(4.dp))
                    PlayerSeekBar(pb.positionMs, pb.durationMs, lime, callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.10f), textColor = Color.White.copy(alpha = 0.4f), barHeight = 3.dp, square = true, showThumb = false)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("◀◀", if (pb.isPlaying) "PAUSE" else "PLAY", "▶▶").forEachIndexed { index, label ->
                            Box(
                                modifier = Modifier
                                    .weight(if (index == 1) 1.4f else 1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (index == 1) lime else Color(0xFF27272A))
                                    .clickable {
                                        when (index) {
                                            0 -> callbacks.onPrevious()
                                            1 -> callbacks.onTogglePlayPause()
                                            else -> callbacks.onNext()
                                        }
                                    }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, fontFamily = FontFamily.Monospace, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = if (index == 1) Color(0xFF08080A) else Color.White)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        PlayerActionChip("LETRA", purple, callbacks.onOpenLyrics, square = true)
                        PlayerActionChip("FILA", purple, callbacks.onOpenQueue, square = true)
                        PlayerActionChip("FX", purple, callbacks.onOpenEqualizer, square = true)
                    }
                }
            }
            Column(modifier = Modifier.weight(0.85f)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF111114))
                        .border(2.dp, Color(0xFF27272A), RoundedCornerShape(10.dp))
                        .padding(6.dp)
                ) {
                    Text("16 PADS", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = purple)
                    Spacer(modifier = Modifier.height(4.dp))
                    for (row in 0 until 4) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(bottom = 4.dp)) {
                            for (col in 0 until 4) {
                                val index = row * 4 + col
                                val active = index == pad
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (active) lime else Color(0xFF1E1E22))
                                        .border(1.dp, if (active) lime else Color(0xFF3F3F46), RoundedCornerShape(5.dp))
                                        .clickable { pad = index },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(pads[index], fontFamily = FontFamily.Monospace, fontSize = 5.sp, fontWeight = FontWeight.Bold, color = if (active) Color(0xFF08080A) else Color(0xFFA1A1AA))
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF111114))
                        .border(2.dp, Color(0xFF27272A), RoundedCornerShape(10.dp))
                        .padding(6.dp)
                ) {
                    Text("LEVEL", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = lime)
                    LedMeter(10, lime, pb.isPlaying, Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("AUX", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = purple)
                    LedMeter(10, purple, pb.isPlaying, Modifier.fillMaxWidth())
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(180.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF111114))
                    .border(1.dp, lime.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    .padding(7.dp)
            ) {
                Text("SEQUENCER", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = lime)
                QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, lime, callbacks.onSkipToQueueIndex, Modifier.fillMaxSize(), textColor = Color.White, mutedColor = Color.White.copy(alpha = 0.4f), surface = Color.Transparent, header = "PATTERN", square = true)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(180.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF111114))
                    .border(1.dp, purple.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    .padding(7.dp)
            ) {
                Text("SAMPLE TEXT", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = purple)
                InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, purple, callbacks.onSeekTo, Modifier.fillMaxSize(), textColor = Color.White, mutedColor = Color.White.copy(alpha = 0.4f), surface = Color.Transparent, square = true, header = "SLICE")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

// ============================== 10. VINYL LINER NOTES ==============================

@Composable
private fun ModernVinylLiner(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val cream = Color(0xFFE7D8C3)
    val brown = Color(0xFF8B5E34)
    var tab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF221A12), Color(0xFF100C08))))
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
    ) {
        PlayerTopBar("VINYL LINER NOTES", cream, callbacks, titleColor = cream)
        PlayerStatusBanner(pb, callbacks)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .shadow(20.dp, RoundedCornerShape(4.dp))
                    .graphicsLayer { rotationZ = -1.5f }
            ) {
                PlayerAlbumArt(track, 186.dp, cornerRadius = 3, borderColor = cream.copy(alpha = 0.35f))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("CATALOG NO.", fontFamily = FontFamily.Monospace, fontSize = 7.sp, letterSpacing = 1.5.sp, color = cream.copy(alpha = 0.45f))
                Text("SM-${(pb.currentIndex + 1).toString().padStart(3, '0')}", fontFamily = FontFamily.Monospace, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = cream)
                Spacer(modifier = Modifier.height(6.dp))
                Text("SIDE A", fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 11.sp, color = brown)
                Text(track.title, fontFamily = FontFamily.Serif, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = cream, lineHeight = 21.sp, maxLines = 3)
                Text(track.artist, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 12.sp, color = cream.copy(alpha = 0.6f), maxLines = 1)
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(cream.copy(alpha = 0.22f)))
                Spacer(modifier = Modifier.height(6.dp))
                LinerCredit("PRODUZIDO POR", track.artist)
                LinerCredit("ÁLBUM", track.album ?: "Single")
                LinerCredit("DURAÇÃO", formatMillis(pb.durationMs))
                LinerCredit("FORMATO", "33⅓ RPM · STEREO")
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "“Esta faixa abre o lado A como uma cortina de linho: textura quente, costura analógica e um refrão que gruda como tinta em papel.”",
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = cream.copy(alpha = 0.72f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PlayerActionChip("LINER", brown, { tab = 0 }, active = tab == 0)
            PlayerActionChip("FAIXAS", brown, { tab = 1 }, active = tab == 1)
            PlayerActionChip("LETRAS", brown, { tab = 2 }, active = tab == 2)
        }
        Spacer(modifier = Modifier.height(6.dp))
        if (tab == 2) {
            InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, brown, callbacks.onSeekTo, Modifier.fillMaxWidth().height(190.dp), textColor = cream, mutedColor = cream.copy(alpha = 0.4f), surface = Color(0xFF1C150E), header = "ENCARTE")
        } else {
            QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, brown, callbacks.onSkipToQueueIndex, Modifier.fillMaxWidth().height(190.dp), textColor = cream, mutedColor = cream.copy(alpha = 0.4f), surface = Color(0xFF1C150E), header = if (tab == 1) "LADO A / B" else "CRÉDITOS")
        }
        Spacer(modifier = Modifier.height(8.dp))
        PlayerSeekBar(pb.positionMs, pb.durationMs, cream, callbacks.onSeekTo, inactiveColor = cream.copy(alpha = 0.14f), textColor = cream.copy(alpha = 0.4f), barHeight = 3.dp, showThumb = false)
        PlayerTransport(callbacks, pb.isPlaying, cream, container = Color.White.copy(alpha = 0.05f), playContainer = cream, playIconTint = Color(0xFF221A12), shuffleEnabled = pb.shuffleEnabled, repeatMode = pb.repeatMode)
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun LinerCredit(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color(0xFFE7D8C3).copy(alpha = 0.4f), modifier = Modifier.width(78.dp))
        Text(value, fontFamily = FontFamily.Serif, fontSize = 9.sp, color = Color(0xFFE7D8C3), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ============================== 11. SPATIAL GLASS ==============================

@Composable
private fun ModernSpatialGlass(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val palette = engineState.artworkPalette
    val sky = Color(0xFF7DD3FC)
    val level = LiquidGlassLevel.ULTRA

    DynamicAlbumBackground(track.thumbnailUrl, palette, pb.isPlaying, Modifier.fillMaxSize(), liquidLevel = level, dim = 0.62f) {
        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            // painel de capa flutuante
            LiquidGlassSurface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth(0.78f)
                    .padding(top = 46.dp),
                level = level,
                shape = RoundedCornerShape(28.dp),
                accent = sky,
                tint = Color(0xFF0B1220),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        AlbumAura(palette, pb.isPlaying, Modifier.size(120.dp))
                        PlayerAlbumArt(track, 104.dp, cornerRadius = 18, borderColor = Color.White.copy(alpha = 0.3f))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("SPATIAL", fontFamily = FontFamily.Monospace, fontSize = 7.sp, letterSpacing = 2.sp, color = sky)
                        Text(track.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 2, lineHeight = 19.sp)
                        Text(track.artist, fontSize = 10.sp, color = Color.White.copy(alpha = 0.55f), maxLines = 1)
                        Spacer(modifier = Modifier.height(6.dp))
                        EqBars(10, sky, pb.isPlaying, Modifier.fillMaxWidth().height(14.dp))
                    }
                }
            }
            // painel lateral de letras
            LiquidGlassSurface(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(148.dp)
                    .height(260.dp)
                    .graphicsLayer { translationY = -10f * density },
                level = level,
                shape = RoundedCornerShape(24.dp),
                accent = Color(0xFFE0E7FF),
                tint = Color(0xFF101A2A),
                contentPadding = PaddingValues(10.dp)
            ) {
                InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, sky, callbacks.onSeekTo, Modifier.fillMaxSize(), textColor = Color.White, mutedColor = Color.White.copy(alpha = 0.4f), surface = Color.Transparent, header = "LYRICS")
            }
            // painel de controles
            LiquidGlassSurface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                level = level,
                shape = RoundedCornerShape(30.dp),
                accent = sky,
                tint = Color(0xFF0B1220),
                contentPadding = PaddingValues(12.dp)
            ) {
                Column {
                    PlayerSeekBar(pb.positionMs, pb.durationMs, sky, callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.12f), textColor = Color.White.copy(alpha = 0.45f), barHeight = 4.dp)
                    PlayerTransport(callbacks, pb.isPlaying, sky, container = Color.White.copy(alpha = 0.08f), playContainer = sky, playIconTint = Color(0xFF06111C), shuffleEnabled = pb.shuffleEnabled, repeatMode = pb.repeatMode)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PlayerActionChip("FILA", sky, callbacks.onOpenQueue)
                        PlayerActionChip("FX", sky, callbacks.onOpenEqualizer)
                        PlayerActionChip(if (engineState.likedTrackIds.contains(track.id)) "♥" else "♡", sky, { callbacks.onToggleLike(track) })
                    }
                }
            }
            PlayerTopBar("VISION GLASS", sky, callbacks, modifier = Modifier.align(Alignment.TopCenter), titleColor = Color.White)
        }
    }
}

// ============================== 12. WAVEFORM TIMELINE ==============================

@Composable
private fun ModernWaveformTimeline(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val sky = Color(0xFF38BDF8)
    val pink = Color(0xFFF472B6)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0B1020), Color(0xFF060913))))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        PlayerTopBar("WAVEFORM TIMELINE", sky, callbacks, titleColor = Color.White)
        PlayerStatusBanner(pb, callbacks)
        Row(verticalAlignment = Alignment.CenterVertically) {
            PlayerAlbumArt(track, 54.dp, cornerRadius = 8, borderColor = sky.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(track.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track.artist, fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f), maxLines = 1)
            }
            Text("${(fractionOf(pb) * 100).toInt()}%", fontFamily = FontFamily.Monospace, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = sky)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.04f))
                .border(1.dp, sky.copy(alpha = 0.20f), RoundedCornerShape(14.dp))
                .pointerInput(pb.durationMs) {
                    detectTapGestures { offset ->
                        val f = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        callbacks.onSeekTo((f * pb.durationMs.coerceAtLeast(1L)).toLong())
                    }
                }
                .padding(10.dp)
        ) {
            WaveformStrip(fractionOf(pb), sky, pb.isPlaying, Modifier.fillMaxSize(), bars = 64)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val x = size.width * fractionOf(pb)
                drawLine(Color.White.copy(alpha = 0.65f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 2f)
                drawCircle(pink, radius = 5f, center = Offset(x, size.height / 2f))
                val markers = pb.queue.indices.take(5)
                markers.forEach { index ->
                    val mx = size.width * (index + 1f) / 6f
                    drawLine(pink.copy(alpha = 0.35f), Offset(mx, 0f), Offset(mx, size.height * 0.12f), strokeWidth = 1.4f)
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("0:00", "25%", "50%", "75%", "FIM").forEach {
                Text(it, fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color.White.copy(alpha = 0.35f))
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        PlayerTransport(callbacks, pb.isPlaying, sky, container = Color.White.copy(alpha = 0.05f), playContainer = sky, playIconTint = Color(0xFF04101A), shuffleEnabled = pb.shuffleEnabled, repeatMode = pb.repeatMode)
        Spacer(modifier = Modifier.height(8.dp))
        PlayerSeekBar(pb.positionMs, pb.durationMs, pink, callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.10f), textColor = Color.White.copy(alpha = 0.4f), barHeight = 3.dp, showThumb = false)
        Spacer(modifier = Modifier.height(10.dp))
        Text("MARCADORES", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = pink)
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            pb.queue.ifEmpty { listOf(track) }.take(4).forEachIndexed { index, item ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (index == pb.currentIndex) sky.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.04f))
                        .border(1.dp, if (index == pb.currentIndex) sky else Color.White.copy(alpha = 0.10f), RoundedCornerShape(10.dp))
                        .clickable { callbacks.onSkipToQueueIndex(index) }
                        .padding(6.dp)
                ) {
                    Text("0${index + 1}", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = sky)
                    Text(item.title, fontSize = 8.sp, color = Color.White, maxLines = 2, lineHeight = 10.sp, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PlayerActionChip("LETRAS", pink, callbacks.onOpenLyrics)
            PlayerActionChip("FILA", pink, callbacks.onOpenQueue)
            PlayerActionChip("FX", pink, callbacks.onOpenEqualizer)
        }
        Spacer(modifier = Modifier.height(10.dp))
        InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, pink, callbacks.onSeekTo, Modifier.fillMaxWidth().height(170.dp), textColor = Color.White, mutedColor = Color.White.copy(alpha = 0.4f), surface = Color.White.copy(alpha = 0.03f), header = "SYNC TRACK")
        Spacer(modifier = Modifier.height(10.dp))
    }
}

// ============================== 13. FM CONSOLE ==============================

@Composable
private fun ModernFmConsole(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val green = Color(0xFF34D399)
    val amber = Color(0xFFFBBF24)
    var master by remember { mutableFloatStateOf(0.82f) }
    val faderValues = listOf(0.72f, 0.58f, 0.80f, 0.44f, 0.66f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF111916), Color(0xFF080D0B))))
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        PlayerTopBar("FM CONSOLE · MIX DESK 08", green, callbacks, titleColor = Color.White)
        PlayerStatusBanner(pb, callbacks)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ON AIR", fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF87171))
            Spacer(modifier = Modifier.width(5.dp))
            LedDot(Color(0xFFF87171), pb.isPlaying, size = 6.dp)
            Spacer(modifier = Modifier.weight(1f))
            Text("98.7 MHz · STEREO", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = green)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF18211D))
                .border(2.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PlayerAlbumArt(track, 58.dp, cornerRadius = 4, borderColor = green.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    TitleMarquee(track.title, Color.White, Modifier.fillMaxWidth(), fontSize = 10)
                    Text(track.artist, fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = green, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF07110C))
                        .border(1.dp, green.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("${(master * 100).toInt()} dB", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = green)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("CH1", "CH2", "CH3", "CH4", "CH5", "MASTER").forEachIndexed { index, label ->
                    val value = if (index == 5) master else faderValues[index]
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(label, fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = if (index == 5) amber else green)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(118.dp)
                                .pointerInput(index) {
                                    detectTapGestures { offset ->
                                        val v = (1f - offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                                        if (index == 5) {
                                            master = v
                                            callbacks.onSetVolume(v)
                                        }
                                    }
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val trackX = size.width / 2f
                                drawLine(Color.White.copy(alpha = 0.10f), Offset(trackX, 0f), Offset(trackX, size.height), strokeWidth = 4f)
                                drawLine(if (index == 5) amber else green, Offset(trackX, size.height * (1f - value)), Offset(trackX, size.height), strokeWidth = 4f)
                                repeat(9) { tick ->
                                    val y = size.height * tick / 8f
                                    drawLine(Color.White.copy(alpha = 0.16f), Offset(trackX - 7f, y), Offset(trackX + 7f, y), strokeWidth = 1f)
                                }
                                drawRoundRect(
                                    color = if (index == 5) amber else Color(0xFFE4E4E7),
                                    topLeft = Offset(trackX - 11f, size.height * (1f - value) - 5f),
                                    size = Size(22f, 10f),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f)
                                )
                            }
                        }
                        Text("${(value * 100).toInt()}", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = Color.White.copy(alpha = 0.5f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VuMeter("L", green, pb.isPlaying, Modifier.weight(1f))
                VuMeter("R", amber, pb.isPlaying, Modifier.weight(1f), alt = true)
            }
            Spacer(modifier = Modifier.height(6.dp))
            PlayerSeekBar(pb.positionMs, pb.durationMs, green, callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.10f), textColor = Color.White.copy(alpha = 0.4f), barHeight = 4.dp)
            PlayerTransport(callbacks, pb.isPlaying, green, container = Color.White.copy(alpha = 0.05f), playContainer = green, playIconTint = Color(0xFF04120C), shuffleEnabled = pb.shuffleEnabled, repeatMode = pb.repeatMode)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("KNobs", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = green)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HardwareKnob("GAIN", green, size = 42.dp, degrees = 22f)
                    HardwareKnob("HI", amber, size = 42.dp, degrees = -14f)
                    HardwareKnob("LOW", Color(0xFF38BDF8), size = 42.dp, degrees = 36f)
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(128.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF07110C))
                    .border(1.dp, green.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    .padding(6.dp)
            ) {
                Text("PLAYLIST / MONITOR", fontFamily = FontFamily.Monospace, fontSize = 6.sp, color = green)
                QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, green, callbacks.onSkipToQueueIndex, Modifier.fillMaxSize(), textColor = Color.White, mutedColor = Color.White.copy(alpha = 0.4f), surface = Color.Transparent, header = "STUDIO", showIndex = false)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, amber, callbacks.onSeekTo, Modifier.fillMaxWidth().height(160.dp), textColor = Color.White, mutedColor = Color.White.copy(alpha = 0.4f), surface = Color.White.copy(alpha = 0.03f), header = "RDS TEXT")
        Spacer(modifier = Modifier.height(8.dp))
    }
}

// ============================== 14. KINETIC POSTER ==============================

@Composable
private fun ModernKineticPoster(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val red = Color(0xFFF43F5E)
    val yellow = Color(0xFFFACC15)
    val transition = rememberInfiniteTransition(label = "kinetic")
    val slide by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Restart),
        label = "slide"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A0A0E))
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        PlayerTopBar("KINETIC POSTER", yellow, callbacks, titleColor = Color.White)
        PlayerStatusBanner(pb, callbacks)
        Box(modifier = Modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(4.dp)).background(yellow)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationX = (slide * 220f - 220f) * density },
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(4) {
                    Text("SIMPWAVE · KINETIC · 2026 · ", fontFamily = FontFamily.Monospace, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF1A0A0E))
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .weight(1.15f)
                    .height(240.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(red)
                    .padding(8.dp)
            ) {
                Column {
                    Text("A1", fontFamily = FontFamily.Monospace, fontSize = 30.sp, fontWeight = FontWeight.Black, color = yellow)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = track.title.uppercase(),
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 26.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(track.artist.uppercase(), fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = yellow, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .graphicsLayer { rotationZ = 12f }
                        .background(yellow)
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text("LIVE", fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Black, color = Color(0xFF1A0A0E))
                }
            }
            Box(
                modifier = Modifier
                    .weight(0.85f)
                    .height(240.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF0B0B0C))
                    .border(2.dp, yellow, RoundedCornerShape(4.dp))
            ) {
                PlayerAlbumArt(track, 220.dp, cornerRadius = 0, borderColor = red)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(red.copy(alpha = 0.85f))
                        .padding(4.dp)
                ) {
                    Text("${(fractionOf(pb) * 100).toInt()}% / 100%", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(yellow)
                    .clickable(onClick = callbacks.onTogglePlayPause),
                contentAlignment = Alignment.Center
            ) {
                Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF1A0A0E), modifier = Modifier.size(34.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                PlayerSeekBar(pb.positionMs, pb.durationMs, yellow, callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.14f), textColor = Color.White.copy(alpha = 0.5f), barHeight = 4.dp, square = true, showThumb = false)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.weight(1f).height(38.dp).background(red).clickable(onClick = callbacks.onPrevious), contentAlignment = Alignment.Center) {
                        Text("PREV", fontFamily = FontFamily.Monospace, fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    Box(modifier = Modifier.weight(1f).height(38.dp).background(Color.White).clickable(onClick = callbacks.onNext), contentAlignment = Alignment.Center) {
                        Text("NEXT", fontFamily = FontFamily.Monospace, fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color(0xFF1A0A0E))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PlayerActionChip("LETRAS", yellow, callbacks.onOpenLyrics, square = true)
            PlayerActionChip("FILA", yellow, callbacks.onOpenQueue, square = true)
            PlayerActionChip("FX", yellow, callbacks.onOpenEqualizer, square = true)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF0B0B0C))
                .border(3.dp, yellow, RoundedCornerShape(4.dp))
                .padding(8.dp)
        ) {
            QueuePanel(pb.queue.ifEmpty { listOf(track) }, pb.currentIndex, red, callbacks.onSkipToQueueIndex, Modifier.fillMaxSize(), textColor = Color.White, mutedColor = Color.White.copy(alpha = 0.4f), surface = Color.Transparent, header = "SETLIST", square = true)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(red)
        ) {
            Text("SIMPWAVE / POSTER SERIES / 04", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color.White, modifier = Modifier.align(Alignment.Center).padding(horizontal = 8.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

// ============================== 15. AMBIENT CINEMA ==============================

@Composable
private fun ModernAmbientCinema(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val lines = engineState.lyricsState.lyrics?.lines.orEmpty()
    val active = activeLyricIndex(engineState, pb.positionMs)
    val teal = Color(0xFF2DD4BF)

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF05080C))) {
        ArtworkThumbnail(track.thumbnailUrl, track.title, Modifier.fillMaxSize(), cornerRadius = 0)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.92f))
                    )
                )
        )
        // letterbox
        Box(modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().height(22.dp).background(Color.Black))
        Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(22.dp).background(Color.Black))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 30.dp, bottom = 30.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = callbacks.onDismiss) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Minimizar", tint = Color.White)
                }
                Text("AMBIENT CINEMA", fontFamily = FontFamily.Monospace, fontSize = 8.sp, letterSpacing = 3.sp, color = teal)
                Spacer(modifier = Modifier.weight(1f))
                Text("4K · HDR", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = Color.White.copy(alpha = 0.5f))
            }
            PlayerStatusBanner(pb, callbacks)
            Spacer(modifier = Modifier.weight(1f))
            Text(track.title, fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White, lineHeight = 32.sp, maxLines = 2)
            Text("${track.artist} · ${track.album ?: "Single"}", fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 13.sp, color = Color.White.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(10.dp))
            // legenda cinematográfica
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Text(
                    text = lines.getOrNull(active)?.text ?: if (pb.isPlaying) "♪ ${track.title} ♪" else "— pausado —",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    lineHeight = 21.sp,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(formatMillis(pb.positionMs), fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                Box(modifier = Modifier.weight(1f)) {
                    PlayerSeekBar(pb.positionMs, pb.durationMs, teal, callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.18f), textColor = Color.Transparent, barHeight = 3.dp, showTimes = false, showThumb = false)
                }
                Text(formatMillis(pb.durationMs), fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = callbacks.onPrevious, modifier = Modifier.size(52.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        .clickable(onClick = callbacks.onTogglePlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                }
                IconButton(onClick = callbacks.onNext, modifier = Modifier.size(52.dp)) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = Color.White, modifier = Modifier.size(30.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = callbacks.onOpenLyrics, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.Lyrics, contentDescription = "Letras", tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(18.dp))
                }
                Text("CC", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color.White.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 6.dp))
                IconButton(onClick = callbacks.onOpenQueue, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Fila", tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = callbacks.onOpenEqualizer, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.Equalizer, contentDescription = "FX", tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// ============================== 16. TACTILE SCULPTED ==============================

@Composable
private fun ModernTactile(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val clay = Color(0xFFF5D0B5)
    val deep = Color(0xFF8B5E4A)
    val bg = Color(0xFF231A17)
    var volume by remember { mutableFloatStateOf(0.8f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF2B211D), bg)))
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PlayerTopBar("TACTILE SCULPTED", clay, callbacks, titleColor = clay)
        PlayerStatusBanner(pb, callbacks)
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(232.dp)
                .shadow(26.dp, RoundedCornerShape(58.dp), ambientColor = deep, spotColor = Color.Black)
                .clip(RoundedCornerShape(58.dp))
                .background(clay)
                .padding(12.dp)
        ) {
            PlayerAlbumArt(track, 208.dp, cornerRadius = 46, borderColor = Color.White.copy(alpha = 0.25f))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(track.title, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = clay, textAlign = TextAlign.Center, maxLines = 2, lineHeight = 24.sp)
        Text(track.artist, fontSize = 12.sp, color = clay.copy(alpha = 0.55f), maxLines = 1)
        Spacer(modifier = Modifier.height(14.dp))
        // botões macios
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            ClayButton(52.dp, Color(0xFF3A2B25), callbacks.onPrevious) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = clay, modifier = Modifier.size(22.dp))
            }
            ClayButton(76.dp, deep, callbacks.onTogglePlayPause) {
                Icon(if (pb.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFFFFF7ED), modifier = Modifier.size(32.dp))
            }
            ClayButton(52.dp, Color(0xFF3A2B25), callbacks.onNext) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = clay, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        PlayerSeekBar(pb.positionMs, pb.durationMs, clay, callbacks.onSeekTo, inactiveColor = Color.White.copy(alpha = 0.10f), textColor = clay.copy(alpha = 0.45f), barHeight = 6.dp)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White.copy(alpha = 0.04f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = clay.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
            Slider(
                value = volume,
                onValueChange = { volume = it; callbacks.onSetVolume(it) },
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp).height(28.dp),
                colors = SliderDefaults.colors(thumbColor = clay, activeTrackColor = deep, inactiveTrackColor = Color.White.copy(alpha = 0.12f))
            )
            Text("${(volume * 100).toInt()}%", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = clay)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ClayChip("LETRAS", callbacks.onOpenLyrics)
            ClayChip("FILA", callbacks.onOpenQueue)
            ClayChip("AUDIO FX", callbacks.onOpenEqualizer)
        }
        Spacer(modifier = Modifier.height(12.dp))
        InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, clay, callbacks.onSeekTo, Modifier.fillMaxWidth().height(180.dp), textColor = clay, mutedColor = clay.copy(alpha = 0.4f), surface = Color.White.copy(alpha = 0.03f), header = "LETRAS")
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ClayButton(size: androidx.compose.ui.unit.Dp, color: Color, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(10.dp, CircleShape, ambientColor = Color(0xFF8B5E4A), spotColor = Color.Black)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.95f), color.copy(alpha = 0.65f))))
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun ClayChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .shadow(6.dp, RoundedCornerShape(50), ambientColor = Color(0xFF8B5E4A), spotColor = Color.Black)
            .clip(RoundedCornerShape(50))
            .background(Brush.verticalGradient(listOf(Color(0xFF4A382F), Color(0xFF33251F))))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(label, fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF5D0B5))
    }
}

// ============================== 17. NORDIC CATALOG ==============================

@Composable
private fun ModernNordic(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val paper = Color(0xFFF1F5F9)
    val ink = Color(0xFF0F172A)
    val blue = Color(0xFF2563EB)
    val line = Color(0xFFCBD5E1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(paper)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        PlayerTopBar("NORDIC CATALOG", ink, callbacks, titleColor = ink)
        PlayerStatusBanner(pb, callbacks)
        Row(verticalAlignment = Alignment.Bottom) {
            Column(modifier = Modifier.weight(1f)) {
                Text("CATÁLOGO", fontFamily = FontFamily.Monospace, fontSize = 7.sp, letterSpacing = 2.sp, color = ink.copy(alpha = 0.45f))
                Text("Arquivo\nSonoro", fontFamily = FontFamily.SansSerif, fontSize = 30.sp, lineHeight = 30.sp, fontWeight = FontWeight.Light, color = ink)
            }
            Text("NO. 017", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = blue)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ink))
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                PlayerAlbumArt(track, 160.dp, cornerRadius = 2, borderColor = line)
                Spacer(modifier = Modifier.height(8.dp))
                Text("FAIXA ATUAL", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = blue)
                Text(track.title, fontFamily = FontFamily.SansSerif, fontSize = 17.sp, fontWeight = FontWeight.Medium, color = ink, lineHeight = 20.sp, maxLines = 3)
                Text(track.artist, fontFamily = FontFamily.SansSerif, fontSize = 11.sp, color = ink.copy(alpha = 0.55f), maxLines = 1)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.weight(1f).height(30.dp).background(blue).clickable(onClick = callbacks.onTogglePlayPause), contentAlignment = Alignment.Center) {
                        Text(if (pb.isPlaying) "PAUSA" else "TOCAR", fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Box(modifier = Modifier.size(30.dp).border(1.dp, ink, RoundedCornerShape(0.dp)).clickable(onClick = callbacks.onPrevious), contentAlignment = Alignment.Center) {
                        Text("‹", fontSize = 15.sp, color = ink)
                    }
                    Box(modifier = Modifier.size(30.dp).border(1.dp, ink, RoundedCornerShape(0.dp)).clickable(onClick = callbacks.onNext), contentAlignment = Alignment.Center) {
                        Text("›", fontSize = 15.sp, color = ink)
                    }
                }
            }
            Column(modifier = Modifier.weight(1.15f)) {
                Text("ÍNDICE · ${pb.queue.size} FAIXAS", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = ink.copy(alpha = 0.45f))
                Spacer(modifier = Modifier.height(4.dp))
                val queue = pb.queue.ifEmpty { listOf(track) }
                queue.take(9).forEachIndexed { index, item ->
                    val active = index == pb.currentIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { callbacks.onSkipToQueueIndex(index) }
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text((index + 1).toString().padStart(2, '0'), fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = if (active) blue else ink.copy(alpha = 0.35f), modifier = Modifier.width(24.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, fontFamily = FontFamily.SansSerif, fontSize = 10.sp, fontWeight = if (active) FontWeight.Medium else FontWeight.Normal, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.artist, fontFamily = FontFamily.SansSerif, fontSize = 8.sp, color = ink.copy(alpha = 0.42f), maxLines = 1)
                        }
                        Text(item.formattedDuration, fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = ink.copy(alpha = 0.4f))
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(line.copy(alpha = 0.6f)))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("DESCRIÇÃO", fontFamily = FontFamily.Monospace, fontSize = 7.sp, color = blue)
                Text(
                    "Uma seleção nórdica de texturas limpas, espaço negativo e azul glacial. O player acompanha o catálogo sem competir com ele.",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    color = ink.copy(alpha = 0.6f)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        PlayerSeekBar(pb.positionMs, pb.durationMs, blue, callbacks.onSeekTo, inactiveColor = line, textColor = ink.copy(alpha = 0.45f), barHeight = 2.dp, showThumb = false)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PlayerActionChip("LETRAS", blue, callbacks.onOpenLyrics, square = true)
            PlayerActionChip("FILA", blue, callbacks.onOpenQueue, square = true)
            PlayerActionChip("FX", blue, callbacks.onOpenEqualizer, square = true)
            Spacer(modifier = Modifier.weight(1f))
            Text("SIM P WAVE", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = ink.copy(alpha = 0.35f))
        }
        Spacer(modifier = Modifier.height(12.dp))
        InlineLyricsPanel(engineState.lyricsState, pb.positionMs, engineState.lyricsOffsetMs, blue, callbacks.onSeekTo, Modifier.fillMaxWidth().height(170.dp), textColor = ink, mutedColor = ink.copy(alpha = 0.4f), surface = Color.White, header = "TRANSCRIÇÃO", square = true)
        Spacer(modifier = Modifier.height(12.dp))
    }
}

