package com.simpwave.app.ui.screens

import android.os.Build
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.simpwave.app.BuildConfig
import com.simpwave.app.data.local.UserSettings
import com.simpwave.app.model.AudioQuality

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onBack: () -> Unit,
    onOpenGoogleLogin: () -> Unit,
    onLogoutGoogle: () -> Unit,
    onOpenUiGallery: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onSetAmoledBlack: (Boolean) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetAudioQuality: (AudioQuality) -> Unit,
    onSetSkipSilence: (Boolean) -> Unit,
    onSetShowLyricsByDefault: (Boolean) -> Unit,
    onSaveYoutubeApiKey: (String) -> Unit,
    onSaveGeminiApiKey: (String) -> Unit,
    onClearSearchHistory: () -> Unit
) {
    var showQualityDialog by remember { mutableStateOf(false) }
    var ytKeyInput by remember(settings.youtubeApiKey) { mutableStateOf(settings.youtubeApiKey) }
    var geminiKeyInput by remember(settings.geminiApiKey) { mutableStateOf(settings.geminiApiKey) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajustes") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 8.dp, bottom = 132.dp, start = 16.dp, end = 16.dp)
        ) {
            item {
                SettingsGroupTitle("Conta Google / YouTube Music (Estilo SimpMusic)")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AccountCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (settings.isGoogleLoggedIn) settings.googleAccountName else "Modo anônimo ativo",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (settings.isGoogleLoggedIn) {
                                        "Sessão SAPISIDHASH ativa para áudio e recomendações."
                                    } else {
                                        "Funciona sem API Key. Conecte sua conta Google se o YouTube exigir login."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onOpenGoogleLogin) {
                                Text(if (settings.isGoogleLoggedIn) "Reconectar conta" else "Conectar conta Google")
                            }
                            if (settings.isGoogleLoggedIn) {
                                OutlinedButton(onClick = onLogoutGoogle) {
                                    Text("Sair")
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                SettingsGroupTitle("Aparência e 23 UIs")
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenUiGallery),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = null)
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text("Galeria de UIs (23 interfaces)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Atual: ${settings.selectedUiTheme.displayName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    title = "Preto AMOLED puro",
                    subtitle = "Fundo #000000 para economizar bateria em telas OLED",
                    checked = settings.amoledBlack,
                    onCheckedChange = onSetAmoledBlack
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsSwitchRow(
                        title = "Material You (Cores dinâmicas)",
                        subtitle = "Usar paleta baseada no papel de parede do Android",
                        checked = settings.dynamicColor,
                        onCheckedChange = onSetDynamicColor
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                SettingsGroupTitle("Áudio e Equalizador")
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenEqualizer),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Equalizer, contentDescription = null)
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text("Equalizador 5 Bandas & Bass Boost", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (settings.equalizerEnabled) "Ativado" else "Desativado",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showQualityDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Qualidade de streaming", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = settings.audioQuality.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    title = "Pular silêncios",
                    subtitle = "Remove trechos silenciosos via AndroidX Media3 ExoPlayer",
                    checked = settings.skipSilence,
                    onCheckedChange = onSetSkipSilence
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    title = "Mostrar letras ao abrir player",
                    subtitle = "Exibe letras sincronizadas por padrão",
                    checked = settings.showLyricsByDefault,
                    onCheckedChange = onSetShowLyricsByDefault
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                SettingsGroupTitle("Chaves Opcionais (Não obrigatórias)")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "O SimpWave funciona 100% sem chaves via InnerTube. Preencha abaixo apenas se quiser usar cotas próprias.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = ytKeyInput,
                            onValueChange = { ytKeyInput = it },
                            label = { Text("YouTube Data API v3 Key (opcional)") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = geminiKeyInput,
                            onValueChange = { geminiKeyInput = it },
                            label = { Text("Gemini API Key (opcional — senão usa Rádio InnerTube)") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Button(
                                onClick = {
                                    onSaveYoutubeApiKey(ytKeyInput)
                                    onSaveGeminiApiKey(geminiKeyInput)
                                }
                            ) {
                                Text("Salvar opcionais")
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                SettingsGroupTitle("Dados e Privacidade")
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onClearSearchHistory),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Limpar histórico de buscas", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Remove todas as pesquisas salvas localmente no Room",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                SettingsGroupTitle("Sobre")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "SimpWave v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Player nativo Kotlin + Jetpack Compose + Material 3 + Media3 + 23 UIs autorais a 60 FPS.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showQualityDialog) {
        AlertDialog(
            onDismissRequest = { showQualityDialog = false },
            title = { Text("Qualidade de streaming") },
            text = {
                Column {
                    AudioQuality.entries.forEach { quality ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetAudioQuality(quality)
                                    showQualityDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.audioQuality == quality,
                                onClick = {
                                    onSetAudioQuality(quality)
                                    showQualityDialog = false
                                }
                            )
                            Text(text = quality.label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQualityDialog = false }) { Text("Fechar") }
            }
        )
    }
}

@Composable
private fun SettingsGroupTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(vertical = 6.dp)
    )
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
