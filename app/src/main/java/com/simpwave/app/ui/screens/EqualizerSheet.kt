package com.simpwave.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.simpwave.app.player.EqualizerState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerBottomSheet(
    eqState: EqualizerState,
    onDismiss: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onBandLevelChange: (Int, Int) -> Unit,
    onSelectPreset: (Int) -> Unit,
    onBassBoostChange: (Int) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Equalizador Nativo (5 Bandas)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (eqState.isSupported) "Acoplado ao audioSessionId do ExoPlayer"
                        else "Inicie uma música para ativar o hardware de áudio",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = eqState.isEnabled,
                    onCheckedChange = onToggleEnabled,
                    enabled = eqState.isSupported
                )
            }

            if (eqState.presets.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(eqState.presets) { idx, presetName ->
                        FilterChip(
                            selected = eqState.selectedPresetIndex == idx,
                            onClick = { onSelectPreset(idx) },
                            label = { Text(presetName) },
                            enabled = eqState.isSupported && eqState.isEnabled
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            eqState.bands.forEach { band ->
                val db = band.levelMb / 100f
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = band.label,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.weight(0.22f)
                    )
                    Slider(
                        value = band.levelMb.toFloat(),
                        onValueChange = { onBandLevelChange(band.index, it.toInt()) },
                        valueRange = eqState.minLevelMb.toFloat()..eqState.maxLevelMb.toFloat(),
                        enabled = eqState.isSupported && eqState.isEnabled,
                        modifier = Modifier.weight(0.60f)
                    )
                    Text(
                        text = "%+.1f dB".format(db),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.weight(0.18f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Bass Boost: ${eqState.bassBoostStrength / 10}%",
                style = MaterialTheme.typography.titleMedium
            )
            Slider(
                value = eqState.bassBoostStrength.toFloat(),
                onValueChange = { onBassBoostChange(it.toInt()) },
                valueRange = 0f..1000f,
                enabled = eqState.isSupported && eqState.isEnabled
            )
        }
    }
}
