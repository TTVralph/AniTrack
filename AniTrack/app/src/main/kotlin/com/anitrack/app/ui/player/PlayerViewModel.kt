package com.anitrack.app.ui.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anitrack.app.data.repository.AniListRepository
import com.anitrack.app.provider.ProviderRegistry
import com.anitrack.app.provider.VideoSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface PlayerUiState {
    data object Loading : PlayerUiState
    data class Ready(val title: String, val episode: Int, val source: VideoSource) : PlayerUiState
    data object NoProviderConfigured : PlayerUiState
    data class Error(val message: String) : PlayerUiState
}

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val repository: AniListRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val animeId: Int = checkNotNull(savedStateHandle["animeId"])
    private val episode: Int = checkNotNull(savedStateHandle["episode"])

    private val _uiState = MutableStateFlow<PlayerUiState>(PlayerUiState.Loading)
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val provider = ProviderRegistry.current()
            if (provider == null) {
                _uiState.value = PlayerUiState.NoProviderConfigured
                return@launch
            }
            try {
                val anime = repository.details(animeId)
                val title = anime?.displayTitle ?: "Episode $episode"
                val seriesId = provider.resolveSeriesId(animeId, title)
                    ?: return@launch run { _uiState.value = PlayerUiState.Error("Provider could not resolve this series") }
                val sources = provider.getEpisodeSources(seriesId, episode)
                val best = sources.firstOrNull()
                    ?: return@launch run { _uiState.value = PlayerUiState.Error("No sources returned for episode $episode") }
                _uiState.value = PlayerUiState.Ready(title = title, episode = episode, source = best)
            } catch (t: Throwable) {
                _uiState.value = PlayerUiState.Error(t.message ?: "Playback failed")
            }
        }
    }
}
