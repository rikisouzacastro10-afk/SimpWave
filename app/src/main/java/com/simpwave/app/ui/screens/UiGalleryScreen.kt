package com.simpwave.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.simpwave.app.model.AppUiTheme
import com.simpwave.app.ui.theme.LiquidGlassLevel

/**
 * Compatibilidade: a aba "UIs" usa [ThemeSelectorScreen].
 * Mantido como fachada para chamadas antigas.
 */
@Composable
fun UiGalleryScreen(
    selectedTheme: AppUiTheme,
    hasActiveTrack: Boolean,
    onSelectTheme: (AppUiTheme) -> Unit,
    onPlayDemo: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier,
    liquidGlassLevel: LiquidGlassLevel = LiquidGlassLevel.MEDIUM,
    onSelectLiquidGlass: (LiquidGlassLevel) -> Unit = {}
) {
    ThemeSelectorScreen(
        selectedTheme = selectedTheme,
        hasActiveTrack = hasActiveTrack,
        onSelectTheme = onSelectTheme,
        onPlayDemo = onPlayDemo,
        onOpenNowPlaying = onOpenNowPlaying,
        modifier = modifier,
        liquidGlassLevel = liquidGlassLevel,
        onSelectLiquidGlass = onSelectLiquidGlass
    )
}
