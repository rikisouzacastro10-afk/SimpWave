package com.simpwave.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.simpwave.app.model.Track
import com.simpwave.app.ui.AiPlaylistUiState
import com.simpwave.app.ui.components.TrackRow

private val SamplePrompts = listOf(
    "Rock melancólico para dirigir à noite",
    "Treino pesado estilo phonk",
    "Lo-fi chuvoso para programar",
    "MPB acústico pôr do sol",
    "Synthwave retrô anos 80"
)

/**
 * Playlist Generator using Gemini 2.5 Flash if a Gemini key is set,
 * or InnerTube's native Mixes/Radios automatically with zero API key required.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiPlaylistScreen(
    aiState: AiPlaylistUiState,
    hasGeminiKey: Boolean,
    currentTrackId: String?,
    likedTrackIds: Set<String>,
    downloadProgress: Map<String, Float>,
    accentColor: Color,
    onPromptChange: (String) -> Unit,
    onGenerate: (String) -> Unit,
    onSaveToRoom: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onPlayNext: (Track) -> Unit,
    onAddToQueue: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 132.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accentColor
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (hasGeminiKey) "Playlists por IA (Gemini 2.5)" else "Gerador de Mixes & Rádios",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (hasGeminiKey) {
                        "Descreva o clima e o Gemini 2.5 Flash monta e busca cada música automaticamente."
                    } else {
                        "Sem API Key? Sem problemas! Descreva o clima e geramos um Mix nativo automático via Rádio InnerTube."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = aiState.prompt,
                    onValueChange = onPromptChange,
                    label = { Text("Ex: rock melancólico para dirigir à noite") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SamplePrompts) { sample ->
                        AssistChip(
                            onClick = { onGenerate(sample) },
                            label = { Text(sample) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { onGenerate(aiState.prompt) },
                    enabled = !aiState.isGenerating && aiState.prompt.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (aiState.isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(20.dp).width(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gerando playlist...")
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gerar Playlist")
                    }
                }
            }
        }

        aiState.errorMessage?.let { error ->
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        aiState.savedMessage?.let { msg ->
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = accentColor.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = msg,
                        color = accentColor,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        aiState.generated?.let { generated ->
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = generated.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (generated.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = generated.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    generated.tracks.firstOrNull()?.let {
                                        onPlayTrack(it, generated.tracks)
                                    }
                                },
                                enabled = generated.tracks.isNotEmpty()
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tocar tudo")
                            }
                            FilledTonalButton(onClick = onSaveToRoom) {
                                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Salvar no Room")
                            }
                        }
                    }
                }
            }

            items(generated.tracks, key = { "ai_${it.id}" }) { track ->
                TrackRow(
                    track = track,
                    isCurrent = track.id == currentTrackId,
                    isLiked = likedTrackIds.contains(track.id),
                    downloadProgress = downloadProgress[track.id],
                    accentColor = accentColor,
                    onPlay = { onPlayTrack(track, generated.tracks) },
                    onToggleLike = { onToggleLike(track) },
                    onPlayNext = { onPlayNext(track) },
                    onAddToQueue = { onAddToQueue(track) },
                    onAddToPlaylist = { onAddToPlaylist(track) },
                    onDownloadClick = { onDownloadTrack(track) },
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}
