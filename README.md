# SimpWave

Aplicativo Android **100% nativo** inspirado no SimpMusic, construído com **Kotlin + Jetpack Compose + Material 3 + AndroidX Media3 (ExoPlayer)** e **zero WebView**.

## Arquitetura

- **UI (100% Jetpack Compose + Material 3)**: Telas de Início, Busca, Biblioteca, Detalhes da Playlist, Ajustes, MiniPlayer persistente e Player em tela cheia com letras sincronizadas e fila de reprodução.
- **Motor de Áudio (`AndroidX Media3`)**: `SimpWavePlaybackService` (`MediaSessionService`) com `ExoPlayer`, `OkHttpDataSource`, `ResolvingDataSource` para resolução sob demanda de streams, controles de notificação/tela de bloqueio e suporte a pular silêncios.
- **Descoberta & Letras (100% HTTP/JSON Nativo)**:
  - `InnerTubeClient` + `InnerTubeParser` (YouTube Music InnerTube API via OkHttp + Kotlinx Serialization, com fallback de catálogo aberto para testes imediatos).
  - `LyricsClient` integrado ao **LRCLIB** para letras sincronizadas (`.lrc`) e simples.
- **Persistência Local (`Room`)**: Músicas curtidas, playlists personalizadas, reproduzidas recentemente e histórico de buscas.

## Compilação local no Termux ARM64

O projeto já está pré-configurado para Termux ARM64:
- `local.properties` aponta para `sdk.dir=/data/data/com.termux/files/home/android-sdk`.
- `gradle.properties` define `android.aapt2FromMavenOverride=/data/data/com.termux/files/usr/bin/aapt2` (usando o binário `aapt2` nativo ARM64 do Termux).

### Comandos

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

O APK de debug será gerado em:
`app/build/outputs/apk/debug/app-debug.apk`
