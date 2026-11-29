package com.simpwave.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpwave.app.model.AudioQuality
import com.simpwave.app.model.Track
import com.simpwave.app.model.UiCategory
import com.simpwave.app.ui.components.ArtworkThumbnail
import com.simpwave.app.ui.components.AudioFxCallbacks
import com.simpwave.app.ui.components.AudioFxSheet
import com.simpwave.app.ui.components.PlayerCallbacks
import com.simpwave.app.ui.components.SpicyLyricsView
import com.simpwave.app.ui.screens.players.IpodPlayerDispatcher
import com.simpwave.app.ui.screens.players.ModernPlayerDispatcher
import com.simpwave.app.ui.screens.players.RetroPlayerDispatcher
import com.simpwave.app.ui.theme.LiquidGlassLevel
import com.simpwave.app.ui.theme.ThemeEngineState

/**
 * Full-screen player: 45 estruturas distintas (8 iPod / 20 retrô / 17 modernas)
 * com transição morph, botão global de minimizar, letras spicy e Audio FX nativo.
 */
@OptIn(ExperimentalMaterial3Api::class)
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
    if (pb.currentTrack == null) return

    var showQueueSheet by remember { mutableStateOf(false) }
    var showLyricsSheet by remember { mutableStateOf(false) }
    var showFxSheet by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }

    val callbacks = remember(
        onDismiss,
        onTogglePlayPause,
        onNext,
        onPrevious,
        onSeekTo,
        onSkipToQueueIndex,
        onToggleShuffle,
        onCycleRepeat,
        onToggleLike,
        onAddToPlaylist,
        onAdjustLyricsOffset,
        onResetLyricsOffset,
        onSetVolume
    ) {
        PlayerCallbacks(
            onDismiss = onDismiss,
            onTogglePlayPause = onTogglePlayPause,
            onNext = onNext,
            onPrevious = onPrevious,
            onSeekTo = onSeekTo,
            onSkipToQueueIndex = onSkipToQueueIndex,
            onToggleShuffle = onToggleShuffle,
            onCycleRepeat = onCycleRepeat,
            onToggleLike = onToggleLike,
            onAddToPlaylist = onAddToPlaylist,
            onOpenQueue = { showQueueSheet = true },
            onOpenLyrics = { showLyricsSheet = true },
            onOpenEqualizer = { showFxSheet = true },
            onOpenSleepTimer = { showSleepTimerDialog = true },
            onOpenGoogleLogin = onOpenGoogleLogin,
            onAdjustLyricsOffset = onAdjustLyricsOffset,
            onResetLyricsOffset = onResetLyricsOffset,
            onSetVolume = onSetVolume
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .background(Color.Black)
    ) {
        // Nenhum fallback genérico: cada categoria usa seu dispatcher estrutural.
        AnimatedContent(
            targetState = engineState.selectedTheme,
            transitionSpec = {
                (fadeIn(tween(340)) + scaleIn(initialScale = 0.92f, animationSpec = tween(360)))
                    .togetherWith(fadeOut(tween(240)) + scaleOut(targetScale = 1.05f, animationSpec = tween(260)))
            },
            label = "uiThemeMorph45"
        ) { activeTheme ->
            when (activeTheme.category) {
                UiCategory.IPOD -> IpodPlayerDispatcher(activeTheme, engineState, callbacks)
                UiCategory.RETRO -> RetroPlayerDispatcher(activeTheme, engineState, callbacks)
                UiCategory.MODERNO -> ModernPlayerDispatcher(activeTheme, engineState, callbacks)
            }
        }

        // Botão global de minimizar — sempre visível, independente do chrome do player.
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 4.dp, start = 6.dp)
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Minimizar player",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }

        // Seletor rápido de Liquid Glass (0 = Desligado … 4 = Ultra) na barra superior.
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 4.dp, end = 6.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.38f))
                .padding(horizontal = 3.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassLevel.entries.forEach { level ->
                val active = level == engineState.liquidGlassLevel
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) engineState.artworkPalette.vibrant else Color.White.copy(alpha = 0.08f)
                        )
                        .border(
                            1.dp,
                            if (active) Color.White.copy(alpha = 0.7f) else Color.Transparent,
                            CircleShape
                        )
                        .clickable { audioFxCallbacks.onSetLiquidGlassLevel(level) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        level.ordinal.toString(),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.Black else Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }

    if (showLyricsSheet) {
        ModalBottomSheet(onDismissRequest = { showLyricsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.86f)
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 18.dp)
            ) {
                Text(
                    text = "Letras Sincronizadas · Spicy",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
                SpicyLyricsView(
                    lyricsState = engineState.lyricsState,
                    positionMs = pb.positionMs,
                    lyricsOffsetMs = engineState.lyricsOffsetMs,
                    accentColor = engineState.artworkPalette.vibrant,
                    onSeekTo = onSeekTo,
                    onAdjustOffset = onAdjustLyricsOffset,
                    onResetOffset = onResetLyricsOffset,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )
            }
        }
    }

    if (showFxSheet) {
        AudioFxSheet(
            state = engineState.audioFx,
            liquidGlassLevel = engineState.liquidGlassLevel,
            accent = engineState.artworkPalette.vibrant,
            callbacks = audioFxCallbacks,
            onDismiss = { showFxSheet = false }
        )
    }

    if (showQueueSheet) {
        ModalBottomSheet(onDismissRequest = { showQueueSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Fila de reprodução (${pb.queue.size})",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(pb.queue) { index, item ->
                        val isCurrent = index == pb.currentIndex
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSkipToQueueIndex(index) },
                            color = if (isCurrent) {
                                engineState.artworkPalette.vibrant.copy(alpha = 0.22f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ArtworkThumbnail(
                                    url = item.thumbnailUrl,
                                    contentDescription = item.title,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.artist,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (!isCurrent) {
                                    IconButton(onClick = { onRemoveFromQueue(index) }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Remover")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSleepTimerDialog) {
        AlertDialog(
            onDismissRequest = { showSleepTimerDialog = false },
            title = { Text("Sleep Timer") },
            text = {
                Column {
                    listOf(15, 30, 45, 60).forEach { mins ->
                        TextButton(
                            onClick = {
                                onSetSleepTimer(mins)
                                showSleepTimerDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Pausar em $mins minutos")
                        }
                    }
                    if (pb.sleepTimerRemainingMs != null) {
                        TextButton(
                            onClick = {
                                onSetSleepTimer(null)
                                showSleepTimerDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Desativar timer", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSleepTimerDialog = false }) { Text("Fechar") }
            }
        )
    }
}
