package com.simpwave.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.simpwave.app.data.remote.DemoCatalog
import com.simpwave.app.model.AppUiTheme
import com.simpwave.app.model.Track
import com.simpwave.app.ui.components.AudioFxCallbacks
import com.simpwave.app.ui.components.GoogleLoginRequiredBanner
import com.simpwave.app.ui.screens.AiPlaylistScreen
import com.simpwave.app.ui.screens.EqualizerBottomSheet
import com.simpwave.app.ui.screens.GoogleLoginScreen
import com.simpwave.app.ui.screens.HomeScreen
import com.simpwave.app.ui.screens.LibraryScreen
import com.simpwave.app.ui.screens.NowPlayingScreen
import com.simpwave.app.ui.screens.PlaylistDetailScreen
import com.simpwave.app.ui.screens.SearchScreen
import com.simpwave.app.ui.screens.SettingsScreen
import com.simpwave.app.ui.screens.ThemeSelectorScreen
import com.simpwave.app.ui.theme.LiquidGlassLevel
import kotlinx.coroutines.launch

private enum class TopDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME("home", "Início", Icons.Rounded.Home),
    SEARCH("search", "Buscar", Icons.Rounded.Search),
    AI("ai", "Mix/IA", Icons.Rounded.AutoAwesome),
    LIBRARY("library", "Biblioteca", Icons.Rounded.LibraryMusic),
    UIS("uis", "UIs", Icons.Rounded.Palette)
}

/** Root navigation extraído de MainActivity: bottom bar, mini player, overlays. */
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val engineState by viewModel.themeEngine.state.collectAsStateWithLifecycle()
    val homeState by viewModel.homeState.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val likedTracks by viewModel.likedTracks.collectAsStateWithLifecycle()
    val downloadedTracks by viewModel.downloadedTracks.collectAsStateWithLifecycle()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()

    val playbackState = engineState.playback
    val accentColor = engineState.artworkPalette.vibrant

    var showNowPlaying by remember { mutableStateOf(false) }
    // Tema aplicado imediatamente ao abrir o player, sem esperar o DataStore emitir.
    var playerThemeOverride by remember { mutableStateOf<AppUiTheme?>(null) }
    val playerEngineState = playerThemeOverride
        ?.let { engineState.copy(selectedTheme = it) }
        ?: engineState
    var showEqualizer by remember { mutableStateOf(false) }
    var showGoogleLogin by remember { mutableStateOf(false) }
    var trackForPlaylistSheet by remember { mutableStateOf<Track?>(null) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    // Back hierarchy: overlays -> player -> secondary tabs -> exit.
    BackHandler(enabled = showEqualizer) { showEqualizer = false }
    BackHandler(enabled = trackForPlaylistSheet != null) { trackForPlaylistSheet = null }
    BackHandler(enabled = showGoogleLogin) { showGoogleLogin = false }
    BackHandler(enabled = showNowPlaying && !showEqualizer && !showGoogleLogin && trackForPlaylistSheet == null) {
        playerThemeOverride = null
        showNowPlaying = false
    }
    val isNonHomeTopTab = currentRoute in setOf(
        TopDestination.SEARCH.route,
        TopDestination.LIBRARY.route,
        TopDestination.AI.route,
        TopDestination.UIS.route
    )
    BackHandler(
        enabled = !showNowPlaying && !showEqualizer && !showGoogleLogin &&
            trackForPlaylistSheet == null && isNonHomeTopTab
    ) {
        navController.navigate(TopDestination.HOME.route) {
            popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
            launchSingleTop = true
        }
    }

    LaunchedEffect(playbackState.errorMessage) {
        val err = playbackState.errorMessage
        if (!err.isNullOrBlank()) {
            snackbarHostState.showSnackbar(err)
            viewModel.themeEngine.dismissError()
        }
    }

    val triggerDownload: (Track) -> Unit = { track ->
        coroutineScope.launch { snackbarHostState.showSnackbar("Baixando \"${track.title}\"...") }
        viewModel.downloadTrack(track) { res ->
            coroutineScope.launch {
                val msg = if (res.isSuccess) "Salva offline: ${track.title}"
                else "Falha no download: ${res.exceptionOrNull()?.message ?: "erro"}"
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                Column {
                    if (playbackState.requiresGoogleLogin && !showNowPlaying && !showGoogleLogin) {
                        GoogleLoginRequiredBanner(onConnectGoogle = { showGoogleLogin = true })
                    }
                    if (playbackState.currentTrack != null && !showNowPlaying && !showGoogleLogin) {
                        androidx.compose.material3.Surface(
                            modifier = Modifier.padding(horizontal = 4.dp),
                            color = Color.Transparent
                        ) {
                            // O Surface inteiro abre o player; Play/Next consomem o próprio clique.
                            com.simpwave.app.ui.components.AdaptiveMiniPlayerBar(
                                uiTheme = engineState.selectedTheme,
                                playbackState = playbackState,
                                palette = engineState.artworkPalette,
                                glassLevel = engineState.liquidGlassLevel,
                                onExpand = {
                                    playerThemeOverride = engineState.selectedTheme
                                    showNowPlaying = true
                                },
                                onTogglePlayPause = viewModel.themeEngine::togglePlayPause,
                                onNext = viewModel.themeEngine::skipToNext
                            )
                        }
                    }
                    val navBase = if (engineState.selectedTheme == AppUiTheme.SIMPMUSIC_FLOW) {
                        Color.Black
                    } else {
                        Color(0xFF121218)
                    }
                    val navAlpha = when (engineState.liquidGlassLevel) {
                        LiquidGlassLevel.OFF -> 0.98f
                        LiquidGlassLevel.SUBTLE -> 0.92f
                        LiquidGlassLevel.MEDIUM -> 0.82f
                        LiquidGlassLevel.INTENSE -> 0.68f
                        LiquidGlassLevel.ULTRA -> 0.52f
                    }
                    NavigationBar(containerColor = navBase.copy(alpha = navAlpha)) {
                        TopDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = {
                                    Text(
                                        text = dest.label,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = TopDestination.HOME.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(TopDestination.HOME.route) {
                    HomeScreen(
                        uiTheme = engineState.selectedTheme,
                        palette = engineState.artworkPalette,
                        homeState = homeState,
                        recentlyPlayed = recentlyPlayed,
                        currentTrackId = playbackState.currentTrack?.id,
                        likedTrackIds = engineState.likedTrackIds,
                        downloadProgress = engineState.downloadProgress,
                        isGoogleLoggedIn = settings.isGoogleLoggedIn,
                        requiresGoogleLogin = playbackState.requiresGoogleLogin,
                        onRefresh = viewModel::refreshHome,
                        onOpenSettings = { navController.navigate("settings") },
                        onOpenEqualizer = { showEqualizer = true },
                        onOpenGoogleLogin = { showGoogleLogin = true },
                        onMoodClick = { mood ->
                            viewModel.executeSearch(mood)
                            navController.navigate(TopDestination.SEARCH.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                            }
                        },
                        onPlayTrack = viewModel.themeEngine::playTrack,
                        onToggleLike = viewModel.themeEngine::toggleLike,
                        onPlayNext = { track ->
                            viewModel.themeEngine.playNextInQueue(track)
                            coroutineScope.launch { snackbarHostState.showSnackbar("Tocará em seguida: ${track.title}") }
                        },
                        onAddToQueue = { track ->
                            viewModel.themeEngine.addToQueue(track)
                            coroutineScope.launch { snackbarHostState.showSnackbar("Adicionada à fila: ${track.title}") }
                        },
                        onAddToPlaylist = { track -> trackForPlaylistSheet = track },
                        onDownloadTrack = triggerDownload,
                        onRemoveDownload = viewModel::removeDownload
                    )
                }

                composable(TopDestination.SEARCH.route) {
                    SearchScreen(
                        searchState = searchState,
                        searchHistory = searchHistory,
                        currentTrackId = playbackState.currentTrack?.id,
                        likedTrackIds = engineState.likedTrackIds,
                        downloadProgress = engineState.downloadProgress,
                        accentColor = accentColor,
                        onQueryChange = viewModel::onSearchQueryChange,
                        onExecuteSearch = { q -> viewModel.executeSearch(q) },
                        onSelectFilter = viewModel::selectSearchFilter,
                        onDeleteHistoryItem = viewModel::deleteSearchHistoryItem,
                        onClearHistory = viewModel::clearSearchHistory,
                        onPlayTrack = viewModel.themeEngine::playTrack,
                        onToggleLike = viewModel.themeEngine::toggleLike,
                        onPlayNext = viewModel.themeEngine::playNextInQueue,
                        onAddToQueue = viewModel.themeEngine::addToQueue,
                        onAddToPlaylist = { track -> trackForPlaylistSheet = track },
                        onDownloadTrack = triggerDownload,
                        onRemoveDownload = viewModel::removeDownload
                    )
                }

                composable(TopDestination.AI.route) {
                    AiPlaylistScreen(
                        aiState = aiState,
                        hasGeminiKey = settings.geminiApiKey.isNotBlank(),
                        currentTrackId = playbackState.currentTrack?.id,
                        likedTrackIds = engineState.likedTrackIds,
                        downloadProgress = engineState.downloadProgress,
                        accentColor = accentColor,
                        onPromptChange = viewModel::onAiPromptChange,
                        onGenerate = viewModel::generateAiPlaylist,
                        onSaveToRoom = viewModel::saveGeneratedAiPlaylist,
                        onPlayTrack = viewModel.themeEngine::playTrack,
                        onToggleLike = viewModel.themeEngine::toggleLike,
                        onPlayNext = viewModel.themeEngine::playNextInQueue,
                        onAddToQueue = viewModel.themeEngine::addToQueue,
                        onAddToPlaylist = { track -> trackForPlaylistSheet = track },
                        onDownloadTrack = triggerDownload
                    )
                }

                composable(TopDestination.LIBRARY.route) {
                    LibraryScreen(
                        likedTracks = likedTracks,
                        downloadedTracks = downloadedTracks,
                        playlists = playlists,
                        currentTrackId = playbackState.currentTrack?.id,
                        likedTrackIds = engineState.likedTrackIds,
                        downloadProgress = engineState.downloadProgress,
                        accentColor = accentColor,
                        onOpenSettings = { navController.navigate("settings") },
                        onCreatePlaylist = { name -> viewModel.createPlaylist(name) },
                        onRenamePlaylist = viewModel::renamePlaylist,
                        onDeletePlaylist = viewModel::deletePlaylist,
                        onOpenPlaylist = { id -> navController.navigate("playlist/$id") },
                        onPlayTrack = viewModel.themeEngine::playTrack,
                        onToggleLike = viewModel.themeEngine::toggleLike,
                        onPlayNext = viewModel.themeEngine::playNextInQueue,
                        onAddToQueue = viewModel.themeEngine::addToQueue,
                        onAddToPlaylist = { track -> trackForPlaylistSheet = track },
                        onDownloadTrack = triggerDownload,
                        onRemoveDownload = viewModel::removeDownload
                    )
                }

                composable(TopDestination.UIS.route) {
                    ThemeSelectorScreen(
                        selectedTheme = engineState.selectedTheme,
                        hasActiveTrack = playbackState.currentTrack != null,
                        onSelectTheme = { theme ->
                            playerThemeOverride = theme
                            viewModel.themeEngine.selectUiTheme(theme)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Interface ativa: ${theme.displayName}")
                            }
                        },
                        onPlayDemo = {
                            viewModel.themeEngine.playTrack(DemoCatalog.tracks.first(), DemoCatalog.tracks)
                        },
                        onOpenNowPlaying = {
                            playerThemeOverride = playerThemeOverride ?: engineState.selectedTheme
                            showNowPlaying = true
                        },
                        liquidGlassLevel = engineState.liquidGlassLevel,
                        onSelectLiquidGlass = viewModel.themeEngine::selectLiquidGlassLevel
                    )
                }

                composable(
                    route = "playlist/{playlistId}",
                    arguments = listOf(navArgument("playlistId") { type = NavType.StringType })
                ) { entry ->
                    val playlistId = entry.arguments?.getString("playlistId").orEmpty()
                    val playlist by viewModel.observePlaylist(playlistId)
                        .collectAsStateWithLifecycle(initialValue = null)

                    PlaylistDetailScreen(
                        playlist = playlist,
                        currentTrackId = playbackState.currentTrack?.id,
                        likedTrackIds = engineState.likedTrackIds,
                        downloadProgress = engineState.downloadProgress,
                        accentColor = accentColor,
                        onBack = { navController.popBackStack() },
                        onPlayTrack = viewModel.themeEngine::playTrack,
                        onShufflePlay = { tracks ->
                            val shuffled = tracks.shuffled()
                            shuffled.firstOrNull()?.let { viewModel.themeEngine.playTrack(it, shuffled) }
                        },
                        onToggleLike = viewModel.themeEngine::toggleLike,
                        onPlayNext = viewModel.themeEngine::playNextInQueue,
                        onAddToQueue = viewModel.themeEngine::addToQueue,
                        onAddToPlaylist = { track -> trackForPlaylistSheet = track },
                        onDownloadTrack = triggerDownload,
                        onRemoveDownload = viewModel::removeDownload,
                        onRemoveFromPlaylist = { trackId ->
                            viewModel.removeTrackFromPlaylist(playlistId, trackId)
                        }
                    )
                }

                composable("settings") {
                    SettingsScreen(
                        settings = settings,
                        onBack = { navController.popBackStack() },
                        onOpenGoogleLogin = { showGoogleLogin = true },
                        onLogoutGoogle = {
                            viewModel.logoutGoogle()
                            coroutineScope.launch { snackbarHostState.showSnackbar("Conta Google desconectada") }
                        },
                        onOpenUiGallery = {
                            navController.navigate(TopDestination.UIS.route) { launchSingleTop = true }
                        },
                        onOpenEqualizer = { showEqualizer = true },
                        onSetAmoledBlack = viewModel::setAmoledBlack,
                        onSetDynamicColor = viewModel::setDynamicColor,
                        onSetAudioQuality = viewModel::setAudioQuality,
                        onSetSkipSilence = viewModel::setSkipSilence,
                        onSetShowLyricsByDefault = viewModel::setShowLyricsByDefault,
                        onSaveYoutubeApiKey = { key ->
                            viewModel.setYoutubeApiKey(key)
                            coroutineScope.launch { snackbarHostState.showSnackbar("Chaves opcionais salvas") }
                        },
                        onSaveGeminiApiKey = viewModel::setGeminiApiKey,
                        onClearSearchHistory = {
                            viewModel.clearSearchHistory()
                            coroutineScope.launch { snackbarHostState.showSnackbar("Histórico limpo") }
                        }
                    )
                }
            }
        }

        // Full-screen Now Playing com as 45 UIs estruturais.
        AnimatedVisibility(
            visible = showNowPlaying && playbackState.currentTrack != null && !showGoogleLogin,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            val engine = viewModel.themeEngine
            val fx = viewModel.audioEffectsManager
            NowPlayingScreen(
                engineState = playerEngineState,
                audioQuality = settings.audioQuality,
                onDismiss = {
                    playerThemeOverride = null
                    showNowPlaying = false
                },
                onTogglePlayPause = engine::togglePlayPause,
                onNext = engine::skipToNext,
                onPrevious = engine::skipToPrevious,
                onSeekTo = engine::seekTo,
                onToggleShuffle = engine::toggleShuffle,
                onCycleRepeat = engine::cycleRepeatMode,
                onToggleLike = engine::toggleLike,
                onAddToPlaylist = { track -> trackForPlaylistSheet = track },
                onSkipToQueueIndex = engine::skipToQueueIndex,
                onRemoveFromQueue = engine::removeFromQueue,
                onSetSleepTimer = engine::setSleepTimer,
                onAdjustLyricsOffset = engine::adjustLyricsOffset,
                onResetLyricsOffset = engine::resetLyricsOffset,
                onSetVolume = engine::setVolume,
                audioFxCallbacks = AudioFxCallbacks(
                    onSetReverbPreset = engine::setReverbPreset,
                    onSetReverbLevel = engine::setReverbLevel,
                    onSetDelayMs = engine::setDelayMs,
                    onSetDelayMix = engine::setDelayMix,
                    onSetCrossfadeSeconds = engine::setCrossfadeSeconds,
                    onToggleEightD = engine::setEightDEnabled,
                    onSetVirtualizerStrength = engine::setVirtualizerStrength,
                    onSetLiquidGlassLevel = engine::selectLiquidGlassLevel
                ),
                onOpenGoogleLogin = { showGoogleLogin = true }
            )
            // equalizer clássico (5 bandas) permanece disponível via Home/Settings
            // e também é acessível pelo botão FX dos players.
        }

        AnimatedVisibility(
            visible = showGoogleLogin,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            GoogleLoginScreen(
                onCaptureSession = { cookie, visitorData ->
                    val res = viewModel.saveGoogleWebSession(cookie, visitorData)
                    showGoogleLogin = false
                    coroutineScope.launch {
                        val msg = res.getOrElse { "Falha ao salvar sessão Google" }
                        snackbarHostState.showSnackbar("Conectado: $msg")
                    }
                },
                onBack = { showGoogleLogin = false }
            )
        }
    }

    if (showEqualizer) {
        EqualizerBottomSheet(
            eqState = engineState.equalizer,
            onDismiss = { showEqualizer = false },
            onToggleEnabled = viewModel.audioEffectsManager::setEnabled,
            onBandLevelChange = viewModel.audioEffectsManager::setBandLevel,
            onSelectPreset = viewModel.audioEffectsManager::applyPreset,
            onBassBoostChange = viewModel.audioEffectsManager::setBassBoostStrength
        )
    }

    trackForPlaylistSheet?.let { track ->
        com.simpwave.app.ui.components.AddToPlaylistSheet(
            track = track,
            playlists = playlists,
            onDismiss = { trackForPlaylistSheet = null },
            onSelectPlaylist = { playlist ->
                viewModel.addTrackToPlaylist(playlist.id, track)
                coroutineScope.launch { snackbarHostState.showSnackbar("Adicionada em \"${playlist.name}\"") }
            },
            onCreatePlaylist = { name -> viewModel.createPlaylist(name) }
        )
    }
}
