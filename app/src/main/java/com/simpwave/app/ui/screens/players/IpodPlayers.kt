package com.simpwave.app.ui.screens.players

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpwave.app.model.AppUiTheme
import com.simpwave.app.model.Track
import com.simpwave.app.ui.components.PlayerCallbacks
import com.simpwave.app.ui.theme.ThemeEngineState
import com.simpwave.app.ui.theme.brushedMetalBrush
import com.simpwave.app.ui.theme.chromeMetalBrush
import com.simpwave.app.ui.theme.goldMetalBrush
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private enum class IpodScreen { HOME, NOW_PLAYING, QUEUE, LYRICS, SETTINGS }

private enum class IpodLayout {
    CLASSIC, NANO, EINK, ATOMIC, STEALTH, GOLD, STRAWBERRY, CLOUD
}

private data class IpodSkin(
    val layout: IpodLayout,
    val page: Brush,
    val shell: Brush,
    val shellBorder: Color,
    val shellShape: Shape,
    val screenBg: Brush,
    val screenBorder: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val wheel: Brush,
    val wheelBorder: Color,
    val wheelCenter: Brush,
    val wheelLabel: Color,
    val statusBg: Color,
    val font: FontFamily,
    val wheelSize: Dp,
    val shellPadding: Dp,
    val screenHeight: Dp = 236.dp
)

private data class IpodMenuItem(
    val label: String,
    val value: String? = null,
    val action: () -> Unit
)

@Composable
fun IpodPlayerDispatcher(
    theme: AppUiTheme,
    engineState: ThemeEngineState,
    callbacks: PlayerCallbacks
) {
    when (theme) {
        AppUiTheme.IPOD_CLASSIC -> IpodClassicOS(engineState, callbacks)
        AppUiTheme.IPOD_NANO_CHROMA -> IpodNanoChromaOS(engineState, callbacks)
        AppUiTheme.IPOD_MINI_EINK -> IpodMiniEinkOS(engineState, callbacks)
        AppUiTheme.IPOD_ATOMIC_CLEAR -> IpodAtomicClearOS(engineState, callbacks)
        AppUiTheme.IPOD_CYBER_STEALTH -> IpodCyberStealthOS(engineState, callbacks)
        AppUiTheme.IPOD_GOLD_ATELIER -> IpodGoldAtelierOS(engineState, callbacks)
        AppUiTheme.IPOD_KAWAII_STRAWBERRY -> IpodStrawberryOS(engineState, callbacks)
        AppUiTheme.IPOD_KAWAII_CLOUD -> IpodCloudDreamOS(engineState, callbacks)
        else -> IpodClassicOS(engineState, callbacks)
    }
}

// ============================== 8 iPods ==============================

@Composable
private fun IpodClassicOS(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    IpodDevice(
        skin = IpodSkin(
            layout = IpodLayout.CLASSIC,
            page = Brush.verticalGradient(listOf(Color(0xFF09090B), Color(0xFF18181B), Color(0xFF09090B))),
            shell = Brush.verticalGradient(listOf(Color(0xFF3F3F46), Color(0xFF27272A), Color(0xFF18181B), Color(0xFF09090B))),
            shellBorder = Color(0xFF52525B),
            shellShape = RoundedCornerShape(36.dp),
            screenBg = Brush.verticalGradient(listOf(Color(0xFF09090B), Color(0xFF18181B))),
            screenBorder = Color(0xFF27272A),
            text = Color(0xFFF4F4F5),
            muted = Color(0xFFA1A1AA),
            accent = Color(0xFF3B82F6),
            wheel = Brush.radialGradient(listOf(Color(0xFF27272A), Color(0xFF18181B), Color(0xFF09090B))),
            wheelBorder = Color(0xFF3F3F46),
            wheelCenter = Brush.verticalGradient(listOf(Color(0xFF3F3F46), Color(0xFF27272A))),
            wheelLabel = Color(0xFFD4D4D8),
            statusBg = Color(0xFF18181B),
            font = FontFamily.SansSerif,
            wheelSize = 208.dp,
            shellPadding = 18.dp
        ),
        engineState = engineState,
        callbacks = callbacks
    )
}

@Composable
private fun IpodNanoChromaOS(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    IpodDevice(
        skin = IpodSkin(
            layout = IpodLayout.NANO,
            page = Brush.verticalGradient(listOf(Color(0xFF09090B), Color(0xFF1C1917))),
            shell = Brush.verticalGradient(
                listOf(Color(0xFFFB923C), Color(0xFFEA580C), Color(0xFFB45309), Color(0xFF7C2D12))
            ),
            shellBorder = Color(0xFFFDBA74).copy(alpha = 0.5f),
            shellShape = RoundedCornerShape(42.dp),
            screenBg = Brush.verticalGradient(listOf(Color(0xFF09090B), Color(0xFF18181B))),
            screenBorder = Color(0xFF27272A),
            text = Color(0xFFFAFAFA),
            muted = Color(0xFFA1A1AA),
            accent = Color(0xFFFB923C),
            wheel = Brush.radialGradient(listOf(Color(0xFF27272A), Color(0xFF18181B), Color(0xFF09090B))),
            wheelBorder = Color(0xFFFB923C).copy(alpha = 0.3f),
            wheelCenter = Brush.linearGradient(listOf(Color(0xFFFB923C), Color(0xFFEA580C))),
            wheelLabel = Color(0xFFFED7AA),
            statusBg = Color(0xFF18181B).copy(alpha = 0.65f),
            font = FontFamily.SansSerif,
            wheelSize = 176.dp,
            shellPadding = 16.dp,
            screenHeight = 286.dp
        ),
        engineState = engineState,
        callbacks = callbacks
    )
}

@Composable
private fun IpodMiniEinkOS(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    IpodDevice(
        skin = IpodSkin(
            layout = IpodLayout.EINK,
            page = Brush.verticalGradient(listOf(Color(0xFF121316), Color(0xFF1D1F23))),
            shell = Brush.verticalGradient(listOf(Color(0xFF2A2C31), Color(0xFF1D1F23), Color(0xFF18191D))),
            shellBorder = Color(0xFF78716C),
            shellShape = RoundedCornerShape(0.dp),
            screenBg = Brush.verticalGradient(listOf(Color(0xFF111215), Color(0xFF181A1E))),
            screenBorder = Color(0xFF78716C),
            text = Color(0xFFE7E5E4),
            muted = Color(0xFFA8A29E),
            accent = Color(0xFFE7E5E4),
            wheel = Brush.radialGradient(listOf(Color(0xFF2A2C31), Color(0xFF1D1F23))),
            wheelBorder = Color(0xFF78716C),
            wheelCenter = Brush.verticalGradient(listOf(Color(0xFF26282E), Color(0xFF111215))),
            wheelLabel = Color(0xFFD6D3D1),
            statusBg = Color(0xFF111215),
            font = FontFamily.Serif,
            wheelSize = 200.dp,
            shellPadding = 18.dp
        ),
        engineState = engineState,
        callbacks = callbacks
    )
}

@Composable
private fun IpodAtomicClearOS(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    IpodDevice(
        skin = IpodSkin(
            layout = IpodLayout.ATOMIC,
            page = Brush.verticalGradient(listOf(Color(0xFF0F151F), Color(0xFF1E293B), Color(0xFF0F151F))),
            shell = Brush.verticalGradient(
                listOf(Color(0xFF334155).copy(alpha = 0.75f), Color(0xFF1E293B).copy(alpha = 0.82f), Color(0xFF0F172A).copy(alpha = 0.9f))
            ),
            shellBorder = Color(0xFF94A3B8).copy(alpha = 0.55f),
            shellShape = RoundedCornerShape(34.dp),
            screenBg = Brush.verticalGradient(listOf(Color(0xFF2B1B05), Color(0xFF3B2506))),
            screenBorder = Color(0xFFF59E0B).copy(alpha = 0.55f),
            text = Color(0xFFFDE68A),
            muted = Color(0xFFD97706),
            accent = Color(0xFFF59E0B),
            wheel = Brush.radialGradient(listOf(Color(0xFF334155), Color(0xFF1E293B))),
            wheelBorder = Color(0xFFCBD5E1).copy(alpha = 0.4f),
            wheelCenter = Brush.radialGradient(listOf(Color(0xFFF59E0B).copy(alpha = 0.45f), Color(0xFF78350F))),
            wheelLabel = Color(0xFFFDE68A),
            statusBg = Color(0xFFF59E0B).copy(alpha = 0.14f),
            font = FontFamily.Monospace,
            wheelSize = 204.dp,
            shellPadding = 18.dp
        ),
        engineState = engineState,
        callbacks = callbacks
    )
}

@Composable
private fun IpodCyberStealthOS(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    IpodDevice(
        skin = IpodSkin(
            layout = IpodLayout.STEALTH,
            page = Brush.verticalGradient(listOf(Color(0xFF070709), Color(0xFF111216), Color(0xFF070709))),
            shell = Brush.verticalGradient(listOf(Color(0xFF18191E), Color(0xFF111216), Color(0xFF0A0A0C))),
            shellBorder = Color(0xFF3F3F46),
            shellShape = RoundedCornerShape(36.dp),
            screenBg = Brush.verticalGradient(listOf(Color(0xFF050506), Color(0xFF0B0B0D))),
            screenBorder = Color(0xFF3F3F46),
            text = Color(0xFFF4F4F5),
            muted = Color(0xFF71717A),
            accent = Color(0xFFDC2626),
            wheel = Brush.linearGradient(listOf(Color(0xFFDC2626), Color(0xFF991B1B), Color(0xFF7F1D1D))),
            wheelBorder = Color(0xFFF87171).copy(alpha = 0.4f),
            wheelCenter = Brush.radialGradient(listOf(Color(0xFF27272A), Color(0xFF09090B))),
            wheelLabel = Color(0xFFFEE2E2),
            statusBg = Color(0xFF18181B),
            font = FontFamily.Monospace,
            wheelSize = 206.dp,
            shellPadding = 18.dp
        ),
        engineState = engineState,
        callbacks = callbacks
    )
}

@Composable
private fun IpodGoldAtelierOS(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    IpodDevice(
        skin = IpodSkin(
            layout = IpodLayout.GOLD,
            page = Brush.verticalGradient(listOf(Color(0xFF1C140F), Color(0xFF2A1D14), Color(0xFF1C140F))),
            shell = Brush.verticalGradient(listOf(Color(0xFF3A2618), Color(0xFF24160D), Color(0xFF1A0F08))),
            shellBorder = Color(0xFFD4AF37).copy(alpha = 0.7f),
            shellShape = RoundedCornerShape(30.dp),
            screenBg = Brush.verticalGradient(listOf(Color(0xFF17110B), Color(0xFF21180F))),
            screenBorder = Color(0xFF92400E),
            text = Color(0xFFFEF3C7),
            muted = Color(0xFFD6B48A),
            accent = Color(0xFFF59E0B),
            wheel = Brush.linearGradient(
                listOf(Color(0xFFE5C158), Color(0xFFC99B2B), Color(0xFF9A7116), Color(0xFFE5C158))
            ),
            wheelBorder = Color(0xFFFDE68A).copy(alpha = 0.65f),
            wheelCenter = Brush.radialGradient(listOf(Color(0xFF3A2618), Color(0xFF1A0F08))),
            wheelLabel = Color(0xFF1C140F),
            statusBg = Color(0xFF261B12),
            font = FontFamily.Serif,
            wheelSize = 204.dp,
            shellPadding = 20.dp
        ),
        engineState = engineState,
        callbacks = callbacks
    )
}

@Composable
private fun IpodStrawberryOS(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    IpodDevice(
        skin = IpodSkin(
            layout = IpodLayout.STRAWBERRY,
            page = Brush.verticalGradient(listOf(Color(0xFF1F0F19), Color(0xFF2A1322), Color(0xFF190B14))),
            shell = Brush.verticalGradient(listOf(Color(0xFF3A192E), Color(0xFF2B1222), Color(0xFF200C19))),
            shellBorder = Color(0xFFFB7185).copy(alpha = 0.45f),
            shellShape = RoundedCornerShape(42.dp),
            screenBg = Brush.verticalGradient(listOf(Color(0xFF180A13), Color(0xFF240E1B))),
            screenBorder = Color(0xFFF43F5E).copy(alpha = 0.45f),
            text = Color(0xFFFFE4E6),
            muted = Color(0xFFFB7185),
            accent = Color(0xFFFB7185),
            wheel = Brush.radialGradient(listOf(Color(0xFF3A192E), Color(0xFF200C19))),
            wheelBorder = Color(0xFFFB7185).copy(alpha = 0.45f),
            wheelCenter = Brush.linearGradient(listOf(Color(0xFFFB7185), Color(0xFFE11D48))),
            wheelLabel = Color(0xFFFECDD3),
            statusBg = Color(0xFF3A192E),
            font = FontFamily.SansSerif,
            wheelSize = 200.dp,
            shellPadding = 18.dp
        ),
        engineState = engineState,
        callbacks = callbacks
    )
}

@Composable
private fun IpodCloudDreamOS(engineState: ThemeEngineState, callbacks: PlayerCallbacks) {
    IpodDevice(
        skin = IpodSkin(
            layout = IpodLayout.CLOUD,
            page = Brush.verticalGradient(listOf(Color(0xFF0B1224), Color(0xFF131936), Color(0xFF1D1533))),
            shell = Brush.verticalGradient(listOf(Color(0xFF162040), Color(0xFF1E254D), Color(0xFF26204E))),
            shellBorder = Color(0xFF38BDF8).copy(alpha = 0.4f),
            shellShape = RoundedCornerShape(44.dp),
            screenBg = Brush.verticalGradient(listOf(Color(0xFF0E152E), Color(0xFF17183B))),
            screenBorder = Color(0xFF0EA5E9).copy(alpha = 0.45f),
            text = Color(0xFFE0F2FE),
            muted = Color(0xFF7DD3FC),
            accent = Color(0xFF38BDF8),
            wheel = Brush.radialGradient(listOf(Color(0xFF1E254D), Color(0xFF0B1224))),
            wheelBorder = Color(0xFF38BDF8).copy(alpha = 0.45f),
            wheelCenter = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF8B5CF6))),
            wheelLabel = Color(0xFFBAE6FD),
            statusBg = Color(0xFF0E152E),
            font = FontFamily.SansSerif,
            wheelSize = 198.dp,
            shellPadding = 18.dp
        ),
        engineState = engineState,
        callbacks = callbacks
    )
}

// ============================== Shared iPod OS ==============================

@Composable
private fun IpodDevice(
    skin: IpodSkin,
    engineState: ThemeEngineState,
    callbacks: PlayerCallbacks
) {
    val pb = engineState.playback
    val track = pb.currentTrack ?: return
    val queue = pb.queue.ifEmpty { listOf(track) }
    val haptic = LocalHapticFeedback.current

    var screen by remember { mutableStateOf(IpodScreen.NOW_PLAYING) }
    val stack = remember { mutableStateListOf<IpodScreen>() }
    var menuIndex by remember { mutableIntStateOf(0) }
    var volume by remember { mutableFloatStateOf(0.82f) }
    var wheelMode by remember { mutableStateOf("Volume") }
    var showArtworkGlow by remember { mutableStateOf(true) }
    var smoothFade by remember { mutableStateOf(true) }

    fun push(target: IpodScreen) {
        stack.add(screen)
        screen = target
        menuIndex = 0
    }

    fun pop() {
        screen = stack.removeLastOrNull() ?: IpodScreen.HOME
        menuIndex = 0
    }

    val homeItems = listOf(
        IpodMenuItem("Tocando Agora") { push(IpodScreen.NOW_PLAYING) },
        IpodMenuItem("Fila de Reprodução", "${queue.size}") { push(IpodScreen.QUEUE) },
        IpodMenuItem("Letras Sincronizadas") { push(IpodScreen.LYRICS) },
        IpodMenuItem(
            if (pb.shuffleEnabled) "Aleatório: Ligado" else "Aleatório: Desligado",
            if (pb.shuffleEnabled) "ON" else "OFF"
        ) { callbacks.onToggleShuffle() },
        IpodMenuItem(
            when (pb.repeatMode.name) {
                "ONE" -> "Repetir: Uma"
                "ALL" -> "Repetir: Tudo"
                else -> "Repetir: Desligado"
            }
        ) { callbacks.onCycleRepeat() },
        IpodMenuItem("Favoritar Faixa", if (engineState.likedTrackIds.contains(track.id)) "♥" else "♡") {
            callbacks.onToggleLike(track)
        },
        IpodMenuItem("Sleep Timer") { callbacks.onOpenSleepTimer() },
        IpodMenuItem("Ajustes") { push(IpodScreen.SETTINGS) }
    )

    val settingsItems = listOf(
        IpodMenuItem("Modo da Roda", wheelMode) {
            wheelMode = if (wheelMode == "Volume") "Menu" else "Volume"
        },
        IpodMenuItem("Brilho da Capa", if (showArtworkGlow) "ON" else "OFF") {
            showArtworkGlow = !showArtworkGlow
        },
        IpodMenuItem("Fade Suave", if (smoothFade) "ON" else "OFF") {
            smoothFade = !smoothFade
        },
        IpodMenuItem("Aleatório", if (pb.shuffleEnabled) "ON" else "OFF") { callbacks.onToggleShuffle() },
        IpodMenuItem("Repetir", pb.repeatMode.name) { callbacks.onCycleRepeat() },
        IpodMenuItem("Equalizador / FX") { callbacks.onOpenEqualizer() },
        IpodMenuItem("Sleep Timer") { callbacks.onOpenSleepTimer() },
        IpodMenuItem("Voltar") { pop() }
    )

    val menuItems = when (screen) {
        IpodScreen.HOME -> homeItems
        IpodScreen.SETTINGS -> settingsItems
        else -> emptyList()
    }

    fun activateSelected() {
        when (screen) {
            IpodScreen.HOME, IpodScreen.SETTINGS -> menuItems.getOrNull(menuIndex)?.action?.invoke()
            IpodScreen.QUEUE -> {
                val index = menuIndex.coerceIn(0, queue.lastIndex.coerceAtLeast(0))
                callbacks.onSkipToQueueIndex(index)
            }
            IpodScreen.NOW_PLAYING -> push(IpodScreen.LYRICS)
            IpodScreen.LYRICS -> pop()
        }
    }

    fun rotateStep(direction: Int) {
        when (screen) {
            IpodScreen.NOW_PLAYING -> {
                volume = (volume + direction * 0.05f).coerceIn(0f, 1f)
                callbacks.onSetVolume(volume)
            }
            IpodScreen.LYRICS -> {
                val delta = direction * 3_000L
                val target = (pb.positionMs + delta).coerceIn(0L, pb.durationMs.coerceAtLeast(0L))
                callbacks.onSeekTo(target)
            }
            else -> {
                if (menuItems.isNotEmpty()) {
                    menuIndex = (menuIndex + direction).coerceIn(0, menuItems.lastIndex)
                } else if (screen == IpodScreen.QUEUE && queue.isNotEmpty()) {
                    menuIndex = (menuIndex + direction).coerceIn(0, queue.lastIndex)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(skin.page),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            if (skin.layout == IpodLayout.STRAWBERRY) {
                CatEars(skin)
                Spacer(modifier = Modifier.height(2.dp))
            }

            Box(
                modifier = Modifier
                    .widthIn(max = if (skin.layout == IpodLayout.NANO) 312.dp else 386.dp)
                    .fillMaxWidth(0.94f)
            ) {
                if (skin.layout == IpodLayout.EINK) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(skin.screenHeight + skin.wheelSize + 130.dp)
                            .graphicsLayer { translationX = 12f * density; translationY = 12f * density }
                            .background(Color(0xFF09090B))
                    )
                }
                if (skin.layout == IpodLayout.GOLD) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(34.dp))
                            .background(goldMetalBrush())
                            .padding(7.dp)
                    ) {
                        IpodShellBody(
                            skin = skin,
                            track = track,
                            pb = pb,
                            queue = queue,
                            screen = screen,
                            menuItems = menuItems,
                            menuIndex = menuIndex,
                            volume = volume,
                            wheelMode = wheelMode,
                            engineState = engineState,
                            callbacks = callbacks,
                            showArtworkGlow = showArtworkGlow,
                            onMenu = { if (screen == IpodScreen.NOW_PLAYING) pop() else pop() },
                            onPrev = callbacks.onPrevious,
                            onNext = callbacks.onNext,
                            onPlayPause = callbacks.onTogglePlayPause,
                            onSelect = ::activateSelected,
                            onWheelStep = ::rotateStep,
                            onMenuIndex = { menuIndex = it }
                        )
                    }
                } else {
                    IpodShellBody(
                        skin = skin,
                        track = track,
                        pb = pb,
                        queue = queue,
                        screen = screen,
                        menuItems = menuItems,
                        menuIndex = menuIndex,
                        volume = volume,
                        wheelMode = wheelMode,
                        engineState = engineState,
                        callbacks = callbacks,
                        showArtworkGlow = showArtworkGlow,
                        onMenu = { if (screen == IpodScreen.NOW_PLAYING) pop() else pop() },
                        onPrev = callbacks.onPrevious,
                        onNext = callbacks.onNext,
                        onPlayPause = callbacks.onTogglePlayPause,
                        onSelect = ::activateSelected,
                        onWheelStep = ::rotateStep,
                        onMenuIndex = { menuIndex = it }
                    )
                }
            }
        }
    }
}

@Composable
private fun IpodShellBody(
    skin: IpodSkin,
    track: Track,
    pb: com.simpwave.app.model.PlaybackState,
    queue: List<Track>,
    screen: IpodScreen,
    menuItems: List<IpodMenuItem>,
    menuIndex: Int,
    volume: Float,
    wheelMode: String,
    engineState: ThemeEngineState,
    callbacks: PlayerCallbacks,
    showArtworkGlow: Boolean,
    onMenu: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onPlayPause: () -> Unit,
    onSelect: () -> Unit,
    onWheelStep: (Int) -> Unit,
    onMenuIndex: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(24.dp, skin.shellShape)
            .clip(skin.shellShape)
            .background(skin.shell)
            .border(2.dp, skin.shellBorder, skin.shellShape)
    ) {
        IpodShellDecoration(skin)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(skin.shellPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (skin.layout == IpodLayout.NANO) {
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF09090B).copy(alpha = 0.35f))
                )
            }
            IpodStatusBar(skin, screen, pb, volume, wheelMode)
            IpodLcd(
                skin = skin,
                screen = screen,
                track = track,
                pb = pb,
                queue = queue,
                menuItems = menuItems,
                menuIndex = menuIndex,
                engineState = engineState,
                callbacks = callbacks,
                showArtworkGlow = showArtworkGlow,
                onMenuIndex = onMenuIndex,
                onOpenLyrics = { callbacks.onOpenLyrics() }
            )
            IpodClickWheel(
                skin = skin,
                onWheelStep = onWheelStep,
                onMenu = onMenu,
                onPrev = onPrev,
                onNext = onNext,
                onPlayPause = onPlayPause,
                onSelect = onSelect
            )
            if (skin.layout == IpodLayout.CLOUD) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Cloud, contentDescription = null, tint = skin.accent.copy(alpha = 0.7f), modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("DreamOS · 60 FPS", fontFamily = skin.font, fontSize = 8.sp, color = skin.muted)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(11.dp))
                }
            }
        }
    }
}

@Composable
private fun IpodStatusBar(
    skin: IpodSkin,
    screen: IpodScreen,
    pb: com.simpwave.app.model.PlaybackState,
    volume: Float,
    wheelMode: String
) {
    val label = when (screen) {
        IpodScreen.HOME -> "SonicPod OS"
        IpodScreen.NOW_PLAYING -> "Tocando Agora"
        IpodScreen.QUEUE -> "Biblioteca"
        IpodScreen.LYRICS -> "Letras"
        IpodScreen.SETTINGS -> "Ajustes"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(5.dp))
            .background(skin.statusBg)
            .border(1.dp, skin.screenBorder.copy(alpha = 0.55f), RoundedCornerShape(5.dp))
            .padding(horizontal = 7.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (skin.layout == IpodLayout.ATOMIC) {
            Icon(Icons.Rounded.Memory, contentDescription = null, tint = skin.accent, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
        }
        if (skin.layout == IpodLayout.STRAWBERRY) {
            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = skin.accent, modifier = Modifier.size(11.dp))
            Spacer(modifier = Modifier.width(4.dp))
        }
        if (skin.layout == IpodLayout.CLOUD) {
            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(11.dp))
            Spacer(modifier = Modifier.width(4.dp))
        }
        StatusDot(active = pb.isPlaying, color = skin.accent)
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = if (skin.layout == IpodLayout.STEALTH) "${label.uppercase()} // ${wheelMode.uppercase()}" else label,
            fontFamily = skin.font,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = skin.text,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (wheelMode == "Volume") skin.accent else skin.screenBorder.copy(alpha = 0.5f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = "${(volume * 100).toInt()}%",
                fontFamily = FontFamily.Monospace,
                fontSize = 7.sp,
                fontWeight = FontWeight.Bold,
                color = if (wheelMode == "Volume") Color(0xFF09090B) else skin.text
            )
        }
        Spacer(modifier = Modifier.width(5.dp))
        Icon(Icons.Rounded.Wifi, contentDescription = null, tint = skin.accent, modifier = Modifier.size(11.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(12.dp))
    }
}

@Composable
private fun IpodLcd(
    skin: IpodSkin,
    screen: IpodScreen,
    track: Track,
    pb: com.simpwave.app.model.PlaybackState,
    queue: List<Track>,
    menuItems: List<IpodMenuItem>,
    menuIndex: Int,
    engineState: ThemeEngineState,
    callbacks: PlayerCallbacks,
    showArtworkGlow: Boolean,
    onMenuIndex: (Int) -> Unit,
    onOpenLyrics: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(skin.screenHeight)
            .clip(if (skin.layout == IpodLayout.EINK) RoundedCornerShape(0.dp) else RoundedCornerShape(10.dp))
            .background(skin.screenBg)
            .border(
                if (skin.layout == IpodLayout.CLASSIC) 4.dp else 2.dp,
                skin.screenBorder,
                if (skin.layout == IpodLayout.EINK) RoundedCornerShape(0.dp) else RoundedCornerShape(10.dp)
            )
    ) {
        when (screen) {
            IpodScreen.NOW_PLAYING -> IpodNowPlaying(
                skin, track, pb, engineState, callbacks, showArtworkGlow, onOpenLyrics
            )
            IpodScreen.QUEUE -> IpodQueue(skin, queue, pb.currentIndex, callbacks, menuIndex, onMenuIndex)
            IpodScreen.LYRICS -> InlineLyricsPanel(
                lyricsState = engineState.lyricsState,
                positionMs = pb.positionMs,
                offsetMs = engineState.lyricsOffsetMs,
                accent = skin.accent,
                onSeekTo = callbacks.onSeekTo,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                textColor = skin.text,
                mutedColor = skin.muted,
                surface = Color.Transparent,
                square = skin.layout == IpodLayout.EINK,
                header = "LETRAS · SPICY"
            )
            IpodScreen.HOME, IpodScreen.SETTINGS -> IpodMenu(
                skin, menuItems, menuIndex, track, pb, showArtworkGlow, onMenuIndex
            )
        }
    }
}

@Composable
private fun IpodNowPlaying(
    skin: IpodSkin,
    track: Track,
    pb: com.simpwave.app.model.PlaybackState,
    engineState: ThemeEngineState,
    callbacks: PlayerCallbacks,
    showArtworkGlow: Boolean,
    onOpenLyrics: () -> Unit
) {
    val layout = skin.layout
    if (layout == IpodLayout.NANO) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (showArtworkGlow) {
                    Box(
                        modifier = Modifier
                            .size(124.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.radialGradient(
                                    listOf(skin.accent.copy(alpha = 0.30f), Color.Transparent)
                                )
                            )
                    )
                }
                PlayerAlbumArt(track, 104.dp, cornerRadius = 12, borderColor = skin.accent.copy(alpha = 0.35f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(track.title, fontFamily = skin.font, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = skin.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, fontFamily = skin.font, fontSize = 10.sp, color = skin.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(4.dp))
            EqBars(14, skin.accent, pb.isPlaying, Modifier.fillMaxWidth(0.75f).height(22.dp))
            Spacer(modifier = Modifier.height(4.dp))
            PlayerSeekBar(
                positionMs = pb.positionMs,
                durationMs = pb.durationMs,
                accent = skin.accent,
                onSeekTo = callbacks.onSeekTo,
                inactiveColor = skin.screenBorder.copy(alpha = 0.5f),
                textColor = skin.muted,
                barHeight = 3.dp
            )
        }
        return
    }

    if (layout == IpodLayout.CLOUD) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Cloud, contentDescription = null, tint = skin.accent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pronto para sonhar", fontFamily = skin.font, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = skin.text, modifier = Modifier.weight(1f))
                Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(14.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            PlayerAlbumArt(track, 104.dp, cornerRadius = 20, borderColor = skin.accent.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(8.dp))
            Text(track.title, fontFamily = skin.font, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = skin.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, fontFamily = skin.font, fontSize = 11.sp, color = skin.accent, maxLines = 1)
            Spacer(modifier = Modifier.height(6.dp))
            PlayerSeekBar(pb.positionMs, pb.durationMs, skin.accent, callbacks.onSeekTo, inactiveColor = skin.screenBorder.copy(alpha = 0.55f), textColor = skin.muted, barHeight = 4.dp)
        }
        return
    }

    if (layout == IpodLayout.STRAWBERRY) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                PlayerAlbumArt(track, 92.dp, cornerRadius = 18, borderColor = skin.accent.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(7.dp))
                Text(track.title, fontFamily = skin.font, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = skin.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track.artist, fontFamily = skin.font, fontSize = 10.sp, color = skin.accent, maxLines = 1)
                Spacer(modifier = Modifier.height(5.dp))
                PlayerSeekBar(pb.positionMs, pb.durationMs, skin.accent, callbacks.onSeekTo, inactiveColor = skin.screenBorder.copy(alpha = 0.5f), textColor = skin.muted, barHeight = 4.dp)
            }
            KazooFace(accent = skin.accent, isPlaying = pb.isPlaying, modifier = Modifier.size(78.dp))
        }
        return
    }

    if (layout == IpodLayout.EINK) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            PlayerAlbumArt(track, 88.dp, cornerRadius = 0, borderColor = skin.text)
            Spacer(modifier = Modifier.height(8.dp))
            Text(track.title, fontFamily = FontFamily.Serif, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = skin.text, maxLines = 2, lineHeight = 18.sp, overflow = TextOverflow.Ellipsis)
            Text(track.artist, fontFamily = FontFamily.Serif, fontSize = 11.sp, color = skin.muted, maxLines = 1)
            Spacer(modifier = Modifier.height(6.dp))
            PlayerSeekBar(pb.positionMs, pb.durationMs, skin.text, callbacks.onSeekTo, inactiveColor = skin.screenBorder.copy(alpha = 0.55f), textColor = skin.muted, barHeight = 5.dp, square = true, showThumb = false)
        }
        return
    }

    if (layout == IpodLayout.GOLD) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PlayerAlbumArt(track, 94.dp, cornerRadius = 8, borderColor = Color(0xFFB45309).copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))
            Text(track.title, fontFamily = FontFamily.Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = skin.text, maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center, lineHeight = 17.sp, overflow = TextOverflow.Ellipsis)
            Text(track.artist, fontFamily = FontFamily.Serif, fontSize = 11.sp, color = skin.muted, maxLines = 1)
            Spacer(modifier = Modifier.height(6.dp))
            PlayerSeekBar(pb.positionMs, pb.durationMs, skin.accent, callbacks.onSeekTo, inactiveColor = skin.screenBorder.copy(alpha = 0.5f), textColor = skin.muted, barHeight = 4.dp)
        }
        return
    }

    // CLASSIC / ATOMIC / STEALTH
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlayerAlbumArt(
            track,
            86.dp,
            cornerRadius = if (layout == IpodLayout.STEALTH) 8 else 6,
            borderColor = skin.accent.copy(alpha = 0.45f)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                fontFamily = skin.font,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = skin.text,
                maxLines = 2,
                lineHeight = 15.sp,
                overflow = TextOverflow.Ellipsis
            )
            Text(track.artist, fontFamily = skin.font, fontSize = 10.sp, color = if (layout == IpodLayout.STEALTH) skin.accent else skin.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            track.album?.let {
                Text(it, fontFamily = skin.font, fontSize = 9.sp, color = skin.muted.copy(alpha = 0.7f), maxLines = 1)
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (layout != IpodLayout.STEALTH) {
                EqBars(18, skin.accent, pb.isPlaying, Modifier.fillMaxWidth().height(16.dp))
                Spacer(modifier = Modifier.height(5.dp))
            } else {
                LedMeter(12, skin.accent, pb.isPlaying, Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(5.dp))
            }
            PlayerSeekBar(
                positionMs = pb.positionMs,
                durationMs = pb.durationMs,
                accent = skin.accent,
                onSeekTo = callbacks.onSeekTo,
                inactiveColor = skin.screenBorder.copy(alpha = 0.55f),
                textColor = skin.muted,
                barHeight = 4.dp
            )
        }
    }
}

@Composable
private fun IpodMenu(
    skin: IpodSkin,
    items: List<IpodMenuItem>,
    selected: Int,
    track: Track,
    pb: com.simpwave.app.model.PlaybackState,
    showArtworkGlow: Boolean,
    onMenuIndex: (Int) -> Unit
) {
    val split = skin.layout == IpodLayout.CLASSIC
    val buddyPane = skin.layout == IpodLayout.STRAWBERRY
    Row(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(if (split) 0.62f else if (buddyPane) 0.72f else 1f)
                .fillMaxSize()
                .padding(vertical = 4.dp)
        ) {
            items.forEachIndexed { index, item ->
                val active = index == selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(if (skin.layout == IpodLayout.EINK) RoundedCornerShape(0.dp) else RoundedCornerShape(4.dp))
                        .background(
                            when {
                                active && skin.layout == IpodLayout.STEALTH -> skin.accent
                                active -> skin.accent.copy(alpha = if (skin.layout == IpodLayout.GOLD) 0.85f else 0.95f)
                                else -> Color.Transparent
                            }
                        )
                        .clickable { onMenuIndex(index) }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.label,
                        fontFamily = skin.font,
                        fontSize = if (skin.layout == IpodLayout.EINK) 11.sp else 10.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        color = when {
                            active && skin.layout == IpodLayout.GOLD -> Color(0xFFFFFBEB)
                            active && skin.layout == IpodLayout.STEALTH -> Color.White
                            active -> Color(0xFF09090B)
                            skin.layout == IpodLayout.STEALTH -> Color(0xFFD4D4D8)
                            skin.layout == IpodLayout.GOLD -> skin.text
                            else -> skin.text.copy(alpha = 0.9f)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    item.value?.let {
                        Text(
                            text = it,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.sp,
                            color = if (active) Color(0xFF09090B) else skin.muted
                        )
                    }
                    if (active) {
                        Text(
                            text = if (skin.layout == IpodLayout.STEALTH) "▸" else "›",
                            fontFamily = skin.font,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (skin.layout == IpodLayout.GOLD) Color(0xFFFFFBEB) else Color(0xFF09090B),
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }
        }
        if (split) {
            Column(
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxSize()
                    .border(1.dp, skin.screenBorder.copy(alpha = 0.5f))
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                PlayerAlbumArt(track, 82.dp, cornerRadius = 5, borderColor = skin.accent.copy(alpha = 0.35f))
                Spacer(modifier = Modifier.height(5.dp))
                Text(track.title, fontFamily = skin.font, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = skin.text, maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center, overflow = TextOverflow.Ellipsis)
                Text(track.artist, fontFamily = skin.font, fontSize = 8.sp, color = skin.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (buddyPane) {
            Column(
                modifier = Modifier
                    .weight(0.28f)
                    .fillMaxSize()
                    .border(1.dp, skin.screenBorder.copy(alpha = 0.5f)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                KazooFace(accent = skin.accent, isPlaying = pb.isPlaying, modifier = Modifier.size(54.dp))
                Text(if (pb.isPlaying) "Ouvindo ♪" else "Descansando", fontFamily = skin.font, fontSize = 7.sp, color = skin.muted)
            }
        }
    }
}

@Composable
private fun IpodQueue(
    skin: IpodSkin,
    queue: List<Track>,
    currentIndex: Int,
    callbacks: PlayerCallbacks,
    selected: Int,
    onMenuIndex: (Int) -> Unit
) {
    QueuePanel(
        queue = queue,
        currentIndex = currentIndex,
        accent = skin.accent,
        onSkipToIndex = { callbacks.onSkipToQueueIndex(it); onMenuIndex(it) },
        modifier = Modifier
            .fillMaxSize()
            .padding(6.dp),
        textColor = skin.text,
        mutedColor = skin.muted,
        surface = Color.Transparent,
        header = "FILA",
        square = skin.layout == IpodLayout.EINK,
        showIndex = true
    )
}

@Composable
private fun IpodShellDecoration(skin: IpodSkin) {
    when (skin.layout) {
        IpodLayout.ATOMIC -> Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 24.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(Color(0xFF94A3B8).copy(alpha = 0.20f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            val dots = listOf(
                Offset(size.width * 0.22f, size.height * 0.82f),
                Offset(size.width * 0.78f, size.height * 0.76f),
                Offset(size.width * 0.16f, size.height * 0.14f),
                Offset(size.width * 0.84f, size.height * 0.14f)
            )
            dots.forEachIndexed { i, p ->
                drawCircle(
                    color = if (i < 2) Color(0xFFF59E0B).copy(alpha = 0.7f) else Color(0xFF38BDF8).copy(alpha = 0.6f),
                    radius = 2.5.dp.toPx(),
                    center = p
                )
            }
        }
        IpodLayout.STEALTH -> Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 12.dp.toPx()
            var x = -size.height
            while (x < size.width) {
                drawLine(Color.White.copy(alpha = 0.035f), Offset(x, 0f), Offset(x + size.height, size.height), strokeWidth = 2f)
                x += step
            }
        }
        IpodLayout.STRAWBERRY -> Canvas(modifier = Modifier.fillMaxSize()) {
            val phase = sin(0.8f) * 0.5f + 0.5f
            drawCircle(Color(0xFFFB7185).copy(alpha = 0.10f + phase * 0.08f), radius = size.width * 0.22f, center = Offset(size.width * 0.9f, size.height * 0.12f))
        }
        IpodLayout.CLOUD -> Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.10f), radius = size.width * 0.24f, center = Offset(size.width * 0.1f, size.height * 0.88f))
            drawCircle(Color(0xFF8B5CF6).copy(alpha = 0.10f), radius = size.width * 0.20f, center = Offset(size.width * 0.92f, size.height * 0.32f))
        }
        IpodLayout.GOLD -> Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.06f), Color.Transparent),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
            )
        }
        else -> Unit
    }
}

@Composable
private fun CatEars(skin: IpodSkin) {
    Row(
        modifier = Modifier.fillMaxWidth(0.72f),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(width = 48.dp, height = 42.dp)
                .graphicsLayer { rotationZ = -12f }
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 14.dp, bottomEnd = 10.dp, bottomStart = 10.dp))
                .background(skin.shell)
                .border(2.dp, skin.shellBorder, RoundedCornerShape(topStart = 26.dp, topEnd = 14.dp, bottomEnd = 10.dp, bottomStart = 10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFB7185).copy(alpha = 0.45f))
            )
        }
        Box(
            modifier = Modifier
                .size(width = 48.dp, height = 42.dp)
                .graphicsLayer { rotationZ = 12f }
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 26.dp, bottomEnd = 10.dp, bottomStart = 10.dp))
                .background(skin.shell)
                .border(2.dp, skin.shellBorder, RoundedCornerShape(topStart = 14.dp, topEnd = 26.dp, bottomEnd = 10.dp, bottomStart = 10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFB7185).copy(alpha = 0.45f))
            )
        }
    }
}

/**
 * Click Wheel real com atan2, acumulador de 15° e tick háptico de 8 ms.
 */
@Composable
private fun IpodClickWheel(
    skin: IpodSkin,
    onWheelStep: (Int) -> Unit,
    onMenu: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onPlayPause: () -> Unit,
    onSelect: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var lastAngle by remember { mutableStateOf<Float?>(null) }
    var accumulated by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .size(skin.wheelSize)
            .shadow(14.dp, CircleShape)
            .clip(CircleShape)
            .background(skin.wheel)
            .border(2.dp, skin.wheelBorder, CircleShape)
            .pointerInput(Unit) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                detectDragGestures(
                    onDragStart = { offset ->
                        lastAngle = atan2(offset.y - cy, offset.x - cx)
                        accumulated = 0f
                    },
                    onDragEnd = { lastAngle = null },
                    onDragCancel = { lastAngle = null },
                    onDrag = { change, _ ->
                        val angle = atan2(change.position.y - cy, change.position.x - cx)
                        val previous = lastAngle
                        if (previous != null) {
                            var delta = angle - previous
                            if (delta > PI) delta -= (2f * PI.toFloat())
                            if (delta < -PI) delta += (2f * PI.toFloat())
                            accumulated += delta
                            val threshold = (15f * PI.toFloat() / 180f)
                            while (accumulated >= threshold) {
                                accumulated -= threshold
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onWheelStep(1)
                            }
                            while (accumulated <= -threshold) {
                                accumulated += threshold
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onWheelStep(-1)
                            }
                        }
                        lastAngle = angle
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "MENU",
            fontFamily = skin.font,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = skin.wheelLabel,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .clickable(onClick = onMenu)
                .padding(top = 12.dp, start = 20.dp, end = 20.dp, bottom = 8.dp)
        )
        IconButton(
            onClick = onPrev,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 4.dp)
        ) {
            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = skin.wheelLabel, modifier = Modifier.size(22.dp))
        }
        IconButton(
            onClick = onNext,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 4.dp)
        ) {
            Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = skin.wheelLabel, modifier = Modifier.size(22.dp))
        }
        IconButton(
            onClick = onPlayPause,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp)
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = "Reproduzir", tint = skin.wheelLabel, modifier = Modifier.size(20.dp))
        }
        Box(
            modifier = Modifier
                .size(skin.wheelSize * 0.36f)
                .clip(CircleShape)
                .background(skin.wheelCenter)
                .border(1.5.dp, skin.wheelBorder, CircleShape)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelect()
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(10.dp)) {
                drawCircle(Color.White.copy(alpha = 0.55f), radius = size.minDimension / 2f)
            }
        }
    }
}
