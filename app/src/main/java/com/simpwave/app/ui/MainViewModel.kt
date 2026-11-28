package com.simpwave.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.simpwave.app.AppContainer
import com.simpwave.app.data.local.UserSettings
import com.simpwave.app.data.remote.GeneratedAiPlaylist
import com.simpwave.app.model.AudioQuality
import com.simpwave.app.model.HomeSection
import com.simpwave.app.model.Playlist
import com.simpwave.app.model.SearchFilter
import com.simpwave.app.model.SearchResults
import com.simpwave.app.model.Track
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val sections: List<HomeSection> = emptyList(),
    val isLoading: Boolean = true,
    val isFallback: Boolean = false,
    val errorMessage: String? = null
)

data class SearchUiState(
    val query: String = "",
    val filter: SearchFilter = SearchFilter.ALL,
    val results: SearchResults = SearchResults(),
    val isSearching: Boolean = false,
    val hasSearched: Boolean = false
)

data class AiPlaylistUiState(
    val prompt: String = "",
    val isGenerating: Boolean = false,
    val generated: GeneratedAiPlaylist? = null,
    val errorMessage: String? = null,
    val savedMessage: String? = null
)

class MainViewModel(private val container: AppContainer) : ViewModel() {

    private val repository = container.musicRepository
    private val settingsStore = container.settingsStore
    private val googleAuthManager = container.googleAuthManager
    val audioEffectsManager = container.audioEffectsManager
    val themeEngine = container.themeEngine
    val imageLoader = container.imageLoader

    private val _homeState = MutableStateFlow(HomeUiState())
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    private val _searchState = MutableStateFlow(SearchUiState())
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    private val _aiState = MutableStateFlow(AiPlaylistUiState())
    val aiState: StateFlow<AiPlaylistUiState> = _aiState.asStateFlow()

    val settings: StateFlow<UserSettings> = settingsStore.settings

    val likedTracks: StateFlow<List<Track>> = repository.observeLikedTracks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val downloadedTracks: StateFlow<List<Track>> = repository.observeDownloadedTracks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val recentlyPlayed: StateFlow<List<Track>> = repository.observeRecentlyPlayed()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val playlists: StateFlow<List<Playlist>> = repository.observePlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val searchHistory: StateFlow<List<String>> = repository.observeSearchHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var searchJob: Job? = null

    init {
        refreshHome()
    }

    fun refreshHome() {
        viewModelScope.launch {
            _homeState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.loadHomeFeed()
            _homeState.update {
                HomeUiState(
                    sections = result.sections,
                    isLoading = false,
                    isFallback = result.isFallback,
                    errorMessage = result.errorMessage
                )
            }
        }
    }

    fun saveGoogleWebSession(cookie: String, visitorData: String): Result<String> {
        val result = googleAuthManager.saveWebSession(cookie, visitorData)
        if (result.isSuccess) {
            refreshHome()
            if (themeEngine.state.value.playback.requiresGoogleLogin) {
                container.playbackController.retryCurrentTrack()
            }
        }
        return result
    }

    fun logoutGoogle() {
        googleAuthManager.logout()
        refreshHome()
    }

    fun onSearchQueryChange(query: String) {
        _searchState.update { it.copy(query = query) }
        if (query.isBlank()) {
            _searchState.update { it.copy(results = SearchResults(), hasSearched = false, isSearching = false) }
        }
    }

    fun selectSearchFilter(filter: SearchFilter) {
        _searchState.update { it.copy(filter = filter) }
        val currentQuery = _searchState.value.query
        if (currentQuery.isNotBlank()) {
            executeSearch(currentQuery, filter)
        }
    }

    fun executeSearch(
        query: String = _searchState.value.query,
        filter: SearchFilter = _searchState.value.filter
    ) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _searchState.update {
                it.copy(query = trimmed, filter = filter, isSearching = true, hasSearched = true)
            }
            val results = repository.search(trimmed, filter)
            _searchState.update { it.copy(results = results, isSearching = false) }
        }
    }

    // --- AI / Native Radio Playlist Generator ---
    fun onAiPromptChange(prompt: String) {
        _aiState.update { it.copy(prompt = prompt, errorMessage = null, savedMessage = null) }
    }

    fun generateAiPlaylist(prompt: String = _aiState.value.prompt) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return

        viewModelScope.launch {
            _aiState.update {
                it.copy(
                    prompt = trimmed,
                    isGenerating = true,
                    errorMessage = null,
                    savedMessage = null
                )
            }
            val result = repository.generateAiPlaylist(trimmed)
            result.onSuccess { generated ->
                _aiState.update { it.copy(isGenerating = false, generated = generated) }
            }.onFailure { err ->
                _aiState.update {
                    it.copy(
                        isGenerating = false,
                        errorMessage = err.message ?: "Falha ao gerar playlist"
                    )
                }
            }
        }
    }

    fun saveGeneratedAiPlaylist() {
        val generated = _aiState.value.generated ?: return
        viewModelScope.launch {
            repository.saveGeneratedPlaylist(generated)
            _aiState.update { it.copy(savedMessage = "Playlist \"${generated.name}\" salva na Biblioteca!") }
        }
    }

    // --- Offline Downloads ---
    fun downloadTrack(track: Track, onComplete: (Result<String>) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.downloadTrackForOffline(track)
            onComplete(result)
        }
    }

    fun removeDownload(trackId: String) {
        viewModelScope.launch {
            repository.removeOfflineDownload(trackId)
        }
    }

    // --- Library & Playlists ---
    fun observePlaylist(playlistId: String): Flow<Playlist?> = repository.observePlaylist(playlistId)

    fun createPlaylist(name: String, description: String = "") {
        if (name.isBlank()) return
        viewModelScope.launch { repository.createPlaylist(name, description) }
    }

    fun renamePlaylist(playlistId: String, newName: String) {
        viewModelScope.launch { repository.renamePlaylist(playlistId, newName) }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch { repository.deletePlaylist(playlistId) }
    }

    fun addTrackToPlaylist(playlistId: String, track: Track) {
        viewModelScope.launch { repository.addTrackToPlaylist(playlistId, track) }
    }

    fun removeTrackFromPlaylist(playlistId: String, trackId: String) {
        viewModelScope.launch { repository.removeTrackFromPlaylist(playlistId, trackId) }
    }

    fun deleteSearchHistoryItem(query: String) {
        viewModelScope.launch { repository.deleteSearchHistoryItem(query) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { repository.clearSearchHistory() }
    }

    // --- Settings ---
    fun setAmoledBlack(enabled: Boolean) = settingsStore.setAmoledBlack(enabled)
    fun setDynamicColor(enabled: Boolean) = settingsStore.setDynamicColor(enabled)
    fun setAudioQuality(quality: AudioQuality) = settingsStore.setAudioQuality(quality)
    fun setSkipSilence(enabled: Boolean) = settingsStore.setSkipSilence(enabled)
    fun setShowLyricsByDefault(enabled: Boolean) = settingsStore.setShowLyricsByDefault(enabled)
    fun setYoutubeApiKey(key: String) = settingsStore.setYoutubeApiKey(key)
    fun setGeminiApiKey(key: String) = settingsStore.setGeminiApiKey(key)

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(container) as T
        }
    }
}
