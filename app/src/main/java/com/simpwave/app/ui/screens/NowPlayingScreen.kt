package com.simpwave.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpwave.app.model.AudioQuality
import com.simpwave.app.model.Track
import com.simpwave.app.ui.components.ArtworkThumbnail
import com.simpwave.app.ui.components.AudioFxCallbacks
import com.simpwave.app.ui.components.formatMillis
import com.simpwave.app.ui.theme.ThemeEngineState

/**
 * PLAYER LIMPO E ÚNICO (temporário).
 *
 * O roteamento entre os 45 temas foi pausado de propósito: aqui existe apenas uma tela
 * nativa, direta e sem animações caras, priorizando reprodução estável. A assinatura é a
 * mesma usada pelo MainScreen para que a retomada dos temas seja só trocar o corpo depois.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun NowPlayingScreen(
    engineState: ThemeEngineState,
    audioQuality: AudioQuality,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLike: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onSkipToQueueIndex: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onSetSleepTimer: (Int?) -> Unit,
    onAdjustLyricsOffset: (Long) -> Unit,
    onResetLyricsOffset: () -> Unit,
    onSetVolume: (Float) -> Unit,
    audioFxCallbacks: AudioFxCallbacks,
    onOpenGoogleLogin: () -> Unit
) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val accent = engineState.artworkPalette.vibrant.takeIf { it.alpha > 0f }
        ?: Color(0xFF7C4DFF)

    // Valor em 0..1 enquanto o dedo arrasta; null = segue a posição real do player.
    var dragFraction by remember { mutableStateOf<Float?>(null) }
    LaunchedEffect(track.id) { dragFraction = null }

    val durationMs = pb.durationMs.takeIf { it > 0L }
        ?: (track.durationSeconds * 1000L).coerceAtLeast(0L)
    val safeDuration = durationMs.coerceAtLeast(1L)
    val liveFraction = (pb.positionMs.toFloat() / safeDuration).coerceIn(0f, 1f)
    val sliderValue = dragFraction ?: liveFraction
    val displayedPositionMs =
        if (dragFraction != null) (dragFraction!! * safeDuration).toLong() else pb.positionMs

    val isLoading = pb.isResolvingStream || (pb.isBuffering && !pb.isPlaying)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF17171E), Color(0xFF0A0A0D), Color.Black)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Barra superior mínima: minimizar + rótulo.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Minimizar player",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "REPRODUZINDO AGORA",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(44.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // A capa ocupa todo o espaço vertical restante (sem estourar telas pequenas).
            ArtworkThumbnail(
                url = track.thumbnailUrl,
                contentDescription = track.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(26.dp)),
                cornerRadius = 26
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = track.title,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = track.artist.ifBlank { "Artista desconhecido" },
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Slider com estado local: não pula enquanto arrasta; seekTo só no fim.
            Slider(
                value = sliderValue,
                onValueChange = { dragFraction = it },
                onValueChangeFinished = {
                    val target = dragFraction
                    if (target != null && durationMs > 0L) {
                        onSeekTo((target * durationMs).toLong())
                    }
                    dragFraction = null
                },
                valueRange = 0f..1f,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatMillis(displayedPositionMs),
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = formatMillis(durationMs),
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevious, modifier = Modifier.size(58.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Faixa anterior",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.width(26.dp))
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(30.dp),
                            color = Color.White,
                            strokeWidth = 3.dp
                        )
                    } else {
                        IconButton(
                            onClick = onTogglePlayPause,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = if (pb.isPlaying) Icons.Rounded.Pause
                                else Icons.Rounded.PlayArrow,
                                contentDescription = if (pb.isPlaying) "Pausar" else "Reproduzir",
                                tint = Color.White,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(26.dp))
                IconButton(onClick = onNext, modifier = Modifier.size(58.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Próxima faixa",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Selo de diagnóstico: estado real da reprodução ou erro HTTP/ExoPlayer exato.
            val errorDetail = pb.lastErrorDetail?.takeIf { it.isNotBlank() }
                ?: pb.errorMessage?.takeIf { it.isNotBlank() }
            val diagnostic = when {
                errorDetail != null -> errorDetail
                pb.isResolvingStream -> "Resolvendo stream..."
                isLoading -> "Carregando áudio..."
                pb.isPlaying -> buildString {
                    append("Tocando via ")
                    append(pb.streamClientLabel ?: "STREAM")
                    if (pb.streamBitrateKbps > 0) append(" • ${pb.streamBitrateKbps}kbps")
                    if (pb.streamMimeLabel.isNotBlank()) append(" ${pb.streamMimeLabel}")
                }
                else -> buildString {
                    append("Pausado via ")
                    append(pb.streamClientLabel ?: "STREAM")
                    if (pb.streamBitrateKbps > 0) append(" • ${pb.streamBitrateKbps}kbps")
                }
            }

            Text(
                text = diagnostic,
                color = if (errorDetail == null) {
                    Color.White.copy(alpha = 0.62f)
                } else {
                    Color(0xFFFF8A80)
                },
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )

            if (pb.requiresGoogleLogin) {
                TextButton(onClick = onOpenGoogleLogin) {
                    Text("Conectar conta Google", color = accent)
                }
            }
        }
    }
}
