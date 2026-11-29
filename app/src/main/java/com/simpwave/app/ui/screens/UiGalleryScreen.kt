package com.simpwave.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.simpwave.app.model.AppUiTheme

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
    modifier: Modifier = Modifier
) {
    ThemeSelectorScreen(
        selectedTheme = selectedTheme,
        hasActiveTrack = hasActiveTrack,
        onSelectTheme = onSelectTheme,
        onPlayDemo = onPlayDemo,
        onOpenNowPlaying = onOpenNowPlaying,
        modifier = modifier
    )
}
