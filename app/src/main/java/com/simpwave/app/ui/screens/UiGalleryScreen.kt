package com.simpwave.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.simpwave.app.model.AppUiTheme
import com.simpwave.app.model.UiCategory
import kotlin.math.sin

/**
 * 23-UI Gallery organized into 3 tabs:
 * - Moderno (3)
 * - Retrô 60 FPS (10)
 * - Estilo iPod (10)
 * Switching any UI is instantaneous without pausing audio.
 */
@Composable
fun UiGalleryScreen(
    selectedTheme: AppUiTheme,
    hasActiveTrack: Boolean,
    onSelectTheme: (AppUiTheme) -> Unit,
    onOpenNowPlaying: () -> Unit
) {
    val categories = UiCategory.entries
    var selectedCategory by remember { mutableStateOf(selectedTheme.category) }
    val selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0)

    val themesInTab = remember(selectedCategory) {
        AppUiTheme.entries.filter { it.category == selectedCategory }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Galeria de UIs (${AppUiTheme.entries.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Estruturas únicas a 60 FPS sem pausar o áudio",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (hasActiveTrack) {
                Button(onClick = onOpenNowPlaying) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Abrir")
                }
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            edgePadding = 12.dp
        ) {
            categories.forEach { category ->
                val count = AppUiTheme.entries.count { it.category == category }
                Tab(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    text = { Text("${category.label} ($count)") }
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp, 14.dp, 14.dp, 132.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(themesInTab, key = { it.id }) { theme ->
                UiThemePreviewCard(
                    theme = theme,
                    isSelected = theme == selectedTheme,
                    onClick = { onSelectTheme(theme) }
                )
            }
        }
    }
}

@Composable
private fun UiThemePreviewCard(
    theme: AppUiTheme,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = if (isSelected) {
            BorderStroke(2.dp, theme.previewPrimary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        }
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                theme.previewPrimary.copy(alpha = 0.35f),
                                theme.previewBackground
                            )
                        )
                    )
                    .padding(10.dp)
            ) {
                when (theme.category) {
                    UiCategory.IPOD -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(theme.previewSecondary.copy(alpha = 0.35f))
                            )
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(theme.previewPrimary.copy(alpha = 0.85f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(theme.previewBackground)
                                )
                            }
                        }
                    }

                    UiCategory.RETRO -> {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            when (theme) {
                                AppUiTheme.VINYL_TURNTABLE -> {
                                    drawCircle(Color.Black, radius = 38f, center = center)
                                    drawCircle(theme.previewPrimary, radius = 14f, center = center)
                                }
                                AppUiTheme.CRT_OSCILLOSCOPE -> {
                                    val p = Path().apply {
                                        moveTo(0f, size.height / 2f)
                                        var x = 0f
                                        while (x <= size.width) {
                                            lineTo(x, size.height / 2f + sin(x * 0.1f) * 24f)
                                            x += 6f
                                        }
                                    }
                                    drawPath(p, theme.previewPrimary, style = Stroke(3f))
                                }
                                else -> {
                                    drawCircle(theme.previewPrimary, radius = 16f, center = Offset(size.width * 0.28f, size.height * 0.36f), style = Stroke(4f))
                                    drawCircle(theme.previewSecondary, radius = 16f, center = Offset(size.width * 0.72f, size.height * 0.36f), style = Stroke(4f))
                                }
                            }
                        }
                    }

                    UiCategory.MODERNO -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(theme.previewPrimary, theme.previewSecondary))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(20.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.16f))
                            )
                        }
                    }
                }

                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selecionada",
                        tint = theme.previewPrimary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = theme.displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = theme.subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
