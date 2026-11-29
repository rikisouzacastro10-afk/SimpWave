package com.simpwave.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpwave.app.ui.theme.LyricsState

/**
 * Letra sincronizada "spicy": linha ativa em destaque, linhas distantes desfocadas,
 * destaque animado e controles de atraso em -100ms/+100ms/-0.5s/+0.5s e reset.
 */
@Composable
fun SpicyLyricsView(
    lyricsState: LyricsState,
    positionMs: Long,
    lyricsOffsetMs: Long,
    accentColor: Color,
    onSeekTo: (Long) -> Unit,
    onAdjustOffset: (Long) -> Unit,
    onResetOffset: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White
) {
    val lines = remember(lyricsState.lyrics) {
        lyricsState.lyrics?.lines.orEmpty()
    }
    val activeIndex by remember(lines, positionMs, lyricsOffsetMs) {
        derivedStateOf {
            val effective = positionMs - lyricsOffsetMs
            lines.indexOfLast { (it.timestampMs ?: 0L) <= effective }
        }
    }
    val listState = rememberLazyListState()

    LaunchedEffect(activeIndex) {
        if (activeIndex in lines.indices) {
            listState.animateScrollToItem(
                index = activeIndex,
                scrollOffset = -180
            )
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                "-0.5s" to -500L,
                "-100ms" to -100L,
                "+100ms" to 100L,
                "+0.5s" to 500L
            ).forEach { (label, delta) ->
                DelayButton(label, accentColor) { onAdjustOffset(delta) }
                Spacer(modifier = Modifier.width(6.dp))
            }
            DelayButton("RESET", accentColor, onResetOffset)
        }
        Text(
            text = "Atraso atual: ${if (lyricsOffsetMs >= 0) "+" else ""}${lyricsOffsetMs} ms",
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            fontSize = 9.sp,
            color = Color.White.copy(alpha = 0.45f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            textAlign = TextAlign.Center
        )

        when {
            lyricsState.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Buscando letra sincronizada no LRCLIB...", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                }
            }
            lines.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("♪", fontSize = 34.sp, color = accentColor.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            if (lyricsState.notFound) "Sem letra para esta faixa" else "Letra indisponível",
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp, 80.dp, 0.dp, 220.dp)
                ) {
                    itemsIndexed(lines) { index, line ->
                        val distance = kotlin.math.abs(index - activeIndex)
                        val isActive = index == activeIndex
                        val opacity = when (distance) {
                            0 -> 1f
                            1 -> 0.78f
                            2 -> 0.55f
                            else -> 0.34f
                        }
                        val tint by animateColorAsState(
                            targetValue = if (isActive) accentColor.copy(alpha = 0.16f) else Color.Transparent,
                            animationSpec = tween(320),
                            label = "lyricHighlight"
                        )
                        Text(
                            text = line.text.ifBlank { "♪" },
                            fontSize = if (isActive) 21.sp else 15.sp,
                            lineHeight = if (isActive) 25.sp else 19.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                            color = if (isActive) textColor else textColor.copy(alpha = opacity),
                            textAlign = TextAlign.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(tint)
                                .graphicsLayer {
                                    alpha = opacity
                                    scaleX = if (isActive) 1.02f else 1f
                                    scaleY = if (isActive) 1.02f else 1f
                                }
                                .then(if (distance > 2) Modifier.blur(1.2.dp) else Modifier)
                                .clickable {
                                    line.timestampMs?.let { ts ->
                                        onSeekTo((ts + lyricsOffsetMs).coerceAtLeast(0L))
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DelayButton(label: String, accent: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, accent.copy(alpha = 0.38f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            label,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = accent
        )
    }
}
