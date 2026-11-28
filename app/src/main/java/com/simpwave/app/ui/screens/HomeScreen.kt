package com.simpwave.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.simpwave.app.model.AppUiTheme
import com.simpwave.app.model.ArtworkPalette
import com.simpwave.app.model.HomeSection
import com.simpwave.app.model.Track
import com.simpwave.app.ui.HomeUiState
import com.simpwave.app.ui.components.ArtworkThumbnail
import com.simpwave.app.ui.components.GoogleLoginRequiredBanner
import com.simpwave.app.ui.components.TrackRow

private val QuickMoods = listOf("Energia", "Lo-Fi", "Foco", "Workout", "Rock", "MPB", "Eletrônica")

@Composable
fun HomeScreen(
    uiTheme: AppUiTheme,
    palette: ArtworkPalette,
    homeState: HomeUiState,
    recentlyPlayed: List<Track>,
    currentTrackId: String?,
    likedTrackIds: Set<String>,
    downloadProgress: Map<String, Float>,
    isGoogleLoggedIn: Boolean,
    requiresGoogleLogin: Boolean,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenGoogleLogin: () -> Unit,
    onMoodClick: (String) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onPlayNext: (Track) -> Unit,
    onAddToQueue: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onRemoveDownload: (String) -> Unit
) {
    val isAmoled = uiTheme == AppUiTheme.SIMPMUSIC_DARK_AMOLED
    val isSpotify = uiTheme == AppUiTheme.SPOTIFY_ADAPTIVE_STUDIO
    val isZen = uiTheme == AppUiTheme.MINIMALIST_ZEN

    val bgColor = when {
        isAmoled -> Color.Black
        isSpotify -> Color(0xFF121212)
        isZen -> Color(0xFF0A0C10)
        else -> MaterialTheme.colorScheme.background
    }
    val accent = when {
        isSpotify -> Color(0xFF1DB954)
        isZen -> Color(0xFFE2E8F0)
        else -> palette.vibrant
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor),
        contentPadding = PaddingValues(bottom = 132.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                if (isZen) Color(0xFF12161F) else palette.darkVibrant.copy(alpha = 0.65f),
                                bgColor
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = if (isZen || isSpotify) Color.Black else Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "SimpWave",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = uiTheme.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent
                            )
                        }
                    }

                    Row {
                        IconButton(onClick = onOpenGoogleLogin) {
                            Icon(
                                Icons.Rounded.AccountCircle,
                                contentDescription = "Conta Google",
                                tint = if (isGoogleLoggedIn) Color(0xFF22C55E) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = onOpenEqualizer) {
                            Icon(Icons.Rounded.Equalizer, contentDescription = "Equalizador")
                        }
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Atualizar")
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Ajustes")
                        }
                    }
                }
            }
        }

        if (requiresGoogleLogin) {
            item {
                GoogleLoginRequiredBanner(onConnectGoogle = onOpenGoogleLogin)
            }
        }

        if (!isZen) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(QuickMoods) { mood ->
                        AssistChip(
                            onClick = { onMoodClick(mood) },
                            label = { Text(mood) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isAmoled) Color(0xFF111116) else MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }
                }
            }
        }

        if (isSpotify && recentlyPlayed.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(
                        text = "Atalhos rápidos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    recentlyPlayed.take(4).chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { track ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onPlayTrack(track, recentlyPlayed) },
                                    color = Color(0xFF212126)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ArtworkThumbnail(
                                            url = track.thumbnailUrl,
                                            contentDescription = track.title,
                                            modifier = Modifier.size(50.dp),
                                            cornerRadius = 6
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = track.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(end = 6.dp)
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        if (homeState.isFallback && !homeState.isLoading) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isAmoled) Color(0xFF101014) else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Modo demonstração ativo",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Catálogo local aberto pronto para testar Media3, Equalizador e as 23 UIs.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = onRefresh) {
                            Text("Tentar", color = accent)
                        }
                    }
                }
            }
        }

        if (!isSpotify && recentlyPlayed.isNotEmpty()) {
            item {
                SectionHeader(title = "Ouvidas recentemente")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentlyPlayed, key = { "recent_${it.id}" }) { track ->
                        SquareTrackCard(
                            track = track,
                            isCurrent = track.id == currentTrackId,
                            accentColor = accent,
                            onClick = { onPlayTrack(track, recentlyPlayed) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        if (homeState.isLoading && homeState.sections.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = accent)
                }
            }
        }

        homeState.sections.forEach { section ->
            item(key = section.id) {
                HomeSectionBlock(
                    section = section,
                    preferCarousels = isAmoled && !section.id.contains("quick"),
                    accentColor = accent,
                    currentTrackId = currentTrackId,
                    likedTrackIds = likedTrackIds,
                    downloadProgress = downloadProgress,
                    onPlayTrack = onPlayTrack,
                    onToggleLike = onToggleLike,
                    onPlayNext = onPlayNext,
                    onAddToQueue = onAddToQueue,
                    onAddToPlaylist = onAddToPlaylist,
                    onDownloadTrack = onDownloadTrack,
                    onRemoveDownload = onRemoveDownload
                )
            }
        }
    }
}

@Composable
private fun HomeSectionBlock(
    section: HomeSection,
    preferCarousels: Boolean,
    accentColor: Color,
    currentTrackId: String?,
    likedTrackIds: Set<String>,
    downloadProgress: Map<String, Float>,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onPlayNext: (Track) -> Unit,
    onAddToQueue: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onRemoveDownload: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(title = section.title, subtitle = section.subtitle)

        if (section.tracks.isNotEmpty()) {
            if (!preferCarousels && (section.tracks.size <= 6 || section.id.contains("quick") || section.id.endsWith("_0"))) {
                section.tracks.take(8).forEach { track ->
                    TrackRow(
                        track = track,
                        isCurrent = track.id == currentTrackId,
                        isLiked = likedTrackIds.contains(track.id),
                        downloadProgress = downloadProgress[track.id],
                        accentColor = accentColor,
                        onPlay = { onPlayTrack(track, section.tracks) },
                        onToggleLike = { onToggleLike(track) },
                        onPlayNext = { onPlayNext(track) },
                        onAddToQueue = { onAddToQueue(track) },
                        onAddToPlaylist = { onAddToPlaylist(track) },
                        onDownloadClick = { onDownloadTrack(track) },
                        onRemoveDownloadClick = { onRemoveDownload(track.id) },
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(section.tracks, key = { "${section.id}_${it.id}" }) { track ->
                        SquareTrackCard(
                            track = track,
                            isCurrent = track.id == currentTrackId,
                            accentColor = accentColor,
                            onClick = { onPlayTrack(track, section.tracks) }
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SquareTrackCard(
    track: Track,
    isCurrent: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(142.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box {
            ArtworkThumbnail(
                url = track.thumbnailUrl,
                contentDescription = track.title,
                modifier = Modifier.size(142.dp),
                cornerRadius = 14
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(34.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isCurrent) accentColor else Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCurrent) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                    contentDescription = "Tocar",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = track.title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = if (isCurrent) accentColor else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = track.artist,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
