package com.simpwave.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpwave.app.player.AudioFxState
import com.simpwave.app.ui.theme.LiquidGlassLevel
import com.simpwave.app.ui.theme.LiquidGlassSurface

/**
 * Callbacks do painel Audio FX. Ligados diretamente ao AudioEffectsManager
 * (PresetReverb, Virtualizer) e ao PlaybackController (crossfade com rampa de volume).
 */
data class AudioFxCallbacks(
    val onSetReverbPreset: (Int) -> Unit = {},
    val onSetReverbLevel: (Int) -> Unit = {},
    val onSetDelayMs: (Int) -> Unit = {},
    val onSetDelayMix: (Int) -> Unit = {},
    val onSetCrossfadeSeconds: (Int) -> Unit = {},
    val onToggleEightD: (Boolean) -> Unit = {},
    val onSetVirtualizerStrength: (Int) -> Unit = {},
    val onSetLiquidGlassLevel: (LiquidGlassLevel) -> Unit = {}
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioFxSheet(
    state: AudioFxState,
    liquidGlassLevel: LiquidGlassLevel,
    accent: Color,
    callbacks: AudioFxCallbacks,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0B0E14),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .padding(bottom = 26.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "ÁUDIO FX",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "Reverb · Delay · Crossfade · 8D · Liquid Glass",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Fechar", tint = Color.White.copy(alpha = 0.7f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            FxSection(title = "REVERB", caption = if (state.isReverbSupported) "PresetReverb nativo" else "Não suportado neste dispositivo") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.reverbPresets.forEachIndexed { index, label ->
                        val active = index == state.selectedReverbPreset
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (active) accent else Color.White.copy(alpha = 0.07f))
                                .border(
                                    1.dp,
                                    if (active) accent else Color.White.copy(alpha = 0.16f),
                                    RoundedCornerShape(50)
                                )
                                .clickable { callbacks.onSetReverbPreset(index) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                label,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                color = if (active) Color.Black else Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                FxSlider(
                    label = "Intensidade da cauda",
                    value = state.reverbLevel,
                    range = 0f..1000f,
                    accent = accent,
                    suffix = ""
                ) { callbacks.onSetReverbLevel(it.toInt()) }
            }

            FxSection(title = "DELAY / ECO", caption = "Cauda modelada no PresetReverb + mix") {
                FxSlider(
                    label = "Tempo",
                    value = state.delayMs,
                    range = 40f..700f,
                    accent = accent,
                    suffix = " ms"
                ) { callbacks.onSetDelayMs(it.toInt()) }
                FxSlider(
                    label = "Mix",
                    value = state.delayMix,
                    range = 0f..1000f,
                    accent = accent,
                    suffix = ""
                ) { callbacks.onSetDelayMix(it.toInt()) }
            }

            FxSection(title = "CROSSFADE", caption = "Rampa de volume entre faixas") {
                FxSlider(
                    label = "Duração",
                    value = state.crossfadeSeconds,
                    range = 0f..12f,
                    accent = accent,
                    suffix = " s"
                ) { callbacks.onSetCrossfadeSeconds(it.toInt()) }
                Text(
                    text = when {
                        state.crossfadeSeconds == 0 -> "Desligado — troca imediata"
                        state.crossfadeSeconds <= 3 -> "Rampa curta · estilo rádio"
                        else -> "Rampa longa · mixagem contínua"
                    },
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.45f)
                )
            }

            FxSection(
                title = "8D AUDIO",
                caption = if (state.isVirtualizerSupported) "Virtualizer estéreo nativo" else "Virtualizer indisponível"
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Áudio espacial 8D", color = Color.White, fontSize = 12.sp)
                        Text(
                            "Move o campo estéreo em torno da cabeça",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            color = Color.White.copy(alpha = 0.45f)
                        )
                    }
                    Switch(
                        checked = state.eightDEnabled,
                        onCheckedChange = callbacks.onToggleEightD,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = accent,
                            uncheckedTrackColor = Color.White.copy(alpha = 0.18f)
                        )
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                FxSlider(
                    label = "Força espacial",
                    value = state.virtualizerStrength,
                    range = 0f..1000f,
                    accent = accent,
                    suffix = ""
                ) { callbacks.onSetVirtualizerStrength(it.toInt()) }
            }

            FxSection(title = "LIQUID GLASS", caption = "Nível de refração/vidro do sistema (4 níveis)") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LiquidGlassLevel.entries.forEach { level ->
                        val active = level == liquidGlassLevel
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) accent else Color.White.copy(alpha = 0.07f))
                                .border(
                                    1.dp,
                                    if (active) accent else Color.White.copy(alpha = 0.14f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { callbacks.onSetLiquidGlassLevel(level) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                level.label,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                color = if (active) Color.Black else Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FxSection(
    title: String,
    caption: String,
    content: @Composable () -> Unit
) {
    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        shape = RoundedCornerShape(18.dp),
        accent = Color(0xFF8B5CF6),
        tint = Color(0xFF111723),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp)
    ) {
        Column {
            Text(
                title,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFC4B5FD),
                letterSpacing = 1.4.sp
            )
            Text(
                caption,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                color = Color.White.copy(alpha = 0.42f),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            content()
        }
    }
}

@Composable
private fun FxSlider(
    label: String,
    value: Number,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    suffix: String,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                label,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                color = Color.White.copy(alpha = 0.72f)
            )
            Text(
                "$value$suffix",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = onChange,
            valueRange = range,
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp),
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.14f)
            )
        )
    }
}
