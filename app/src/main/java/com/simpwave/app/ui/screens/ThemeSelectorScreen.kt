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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpwave.app.model.AppUiTheme
import com.simpwave.app.model.UiCategory
import com.simpwave.app.ui.theme.LiquidGlassLevel
import kotlin.math.sin

/**
 * Aba "UIs": 45 interfaces organizadas em 3 categorias.
 * Tocar em qualquer tema seleciona no ThemeEngine e abre imediatamente o
 * NowPlaying em tela cheia. Se não houver faixa, uma faixa demo é iniciada.
 */
@Composable
fun ThemeSelectorScreen(
    selectedTheme: AppUiTheme,
    hasActiveTrack: Boolean,
    onSelectTheme: (AppUiTheme) -> Unit,
    onPlayDemo: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier,
    liquidGlassLevel: LiquidGlassLevel = LiquidGlassLevel.MEDIUM,
    onSelectLiquidGlass: (LiquidGlassLevel) -> Unit = {}
) {
    val categories = UiCategory.entries
    var selectedCategory by remember { mutableStateOf(selectedTheme.category) }
    val selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0)
    val themesInTab = remember(selectedCategory) {
        AppUiTheme.entries.filter { it.category == selectedCategory }
    }

    // Garante que sempre exista uma faixa para abrir o player estrutural.
    LaunchedEffect(hasActiveTrack) {
        if (!hasActiveTrack) onPlayDemo()
    }

    fun openTheme(theme: AppUiTheme) {
        onSelectTheme(theme)
        if (!hasActiveTrack) onPlayDemo()
        onOpenNowPlaying()
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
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
                    text = "Toque em qualquer card: abre a interface em tela cheia sem pausar o áudio",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            if (hasActiveTrack) {
                Button(onClick = onOpenNowPlaying, colors = ButtonDefaults.buttonColors(containerColor = selectedTheme.previewPrimary)) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Abrir UI")
                }
            }
        }

        LiquidGlassSelector(
            level = liquidGlassLevel,
            onSelect = onSelectLiquidGlass,
            accent = selectedTheme.previewPrimary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
        )

        ScrollableTabRow(selectedTabIndex = selectedTabIndex, edgePadding = 12.dp) {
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
                ThemeCard(
                    theme = theme,
                    isSelected = theme == selectedTheme,
                    glassLevel = liquidGlassLevel,
                    onClick = { openTheme(theme) }
                )
            }
        }
    }
}

/**
 * Seletor visível de Liquid Glass (0 = Desligado … 4 = Ultra) com prévia imediata.
 * Fica no topo fixo da aba UIs, acima da grade de temas.
 */
@Composable
private fun LiquidGlassSelector(
    level: LiquidGlassLevel,
    onSelect: (LiquidGlassLevel) -> Unit,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "LIQUID GLASS",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "${level.ordinal} · ${level.label}",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LiquidGlassLevel.entries.forEach { entry ->
                val active = entry == level
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (active) accent else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .border(
                            width = if (active) 2.dp else 1.dp,
                            color = if (active) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelect(entry) }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            entry.ordinal.toString(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.Black else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            entry.label,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            color = if (active) Color.Black.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        // Pré-visualização imediata do nível selecionado.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.10f + level.tintAlpha * 0.25f))
                .border(
                    width = (0.5f + level.borderAlpha * 2.5f).dp,
                    color = Color.White.copy(alpha = 0.10f + level.borderAlpha),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                "Pré-visualização · ${level.label}",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun ThemeCard(
    theme: AppUiTheme,
    isSelected: Boolean,
    glassLevel: LiquidGlassLevel = LiquidGlassLevel.MEDIUM,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(
            alpha = if (glassLevel == LiquidGlassLevel.OFF) 1f else 0.70f + glassLevel.tintAlpha * 0.25f
        ),
        border = if (isSelected) {
            BorderStroke(2.dp, theme.previewPrimary)
        } else {
            BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f + glassLevel.borderAlpha)
            )
        },
        shadowElevation = if (glassLevel == LiquidGlassLevel.OFF) 0.dp else glassLevel.shadowElevation / 2
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(theme.previewPrimary.copy(alpha = 0.38f), theme.previewBackground)
                        )
                    )
                    .padding(8.dp)
            ) {
                ThemeMiniature(theme)
                if (isSelected) {
                    // Selo "ATIVA" persistente: o tema salvo no DataStore fica marcado.
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .clip(RoundedCornerShape(50))
                            .background(theme.previewPrimary)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            "ATIVA",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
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
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(theme.previewPrimary.copy(alpha = 0.18f))
                    .border(1.dp, theme.previewPrimary.copy(alpha = 0.55f), RoundedCornerShape(50))
                    .clickable(onClick = onClick)
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "ABRIR UI",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.previewPrimary
                )
            }
        }
    }
}

@Composable
private fun ThemeMiniature(theme: AppUiTheme) {
    when (theme.category) {
        UiCategory.IPOD -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(theme.previewSecondary.copy(alpha = 0.35f))
                )
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(theme.previewPrimary.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(theme.previewBackground)
                    )
                }
            }
        }

        UiCategory.RETRO -> {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(theme.previewPrimary, radius = 15f, center = Offset(size.width * 0.28f, size.height * 0.38f))
                drawCircle(
                    theme.previewSecondary,
                    radius = 15f,
                    center = Offset(size.width * 0.72f, size.height * 0.38f)
                )
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(0f, size.height * 0.78f)
                    var x = 0f
                    while (x <= size.width) {
                        lineTo(x, size.height * 0.78f + sin(x * 0.09f) * 9f)
                        x += 5f
                    }
                }
                drawPath(
                    path,
                    theme.previewPrimary,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(2f)
                )
            }
        }

        UiCategory.MODERNO -> {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(theme.previewPrimary, theme.previewSecondary))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.22f)))
                    Box(modifier = Modifier.fillMaxWidth(0.7f).height(10.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.14f)))
                    Box(modifier = Modifier.fillMaxWidth(0.9f).height(10.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.10f)))
                }
            }
        }
    }
}
