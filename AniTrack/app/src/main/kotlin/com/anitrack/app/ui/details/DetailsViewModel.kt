package com.anitrack.app.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anitrack.app.data.local.WatchlistDao
import com.anitrack.app.data.local.WatchlistEntity
import com.anitrack.app.data.model.Anime
import com.anitrack.app.data.repository.AniListRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetailsUiState(
    val isLoading: Boolean = true,
    val anime: Anime? = null,
    val inWatchlist: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val repository: AniListRepository,
    private val watchlistDao: WatchlistDao,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val animeId: Int = checkNotNull(savedStateHandle["animeId"])

    private val _uiState = MutableStateFlow(DetailsUiState())
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            try {
                val anime = repository.details(animeId)
                val savedEntry = watchlistDao.get(animeId)
                _uiState.value = DetailsUiState(
                    isLoading = false,
                    anime = anime,
                    inWatchlist = savedEntry != null
                )
            } catch (t: Throwable) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = t.message)
            }
        }
    }

    fun toggleWatchlist() {
        val anime = _uiState.value.anime ?: return
        viewModelScope.launch {
            if (_uiState.value.inWatchlist) {
                watchlistDao.remove(anime.id)
                _uiState.value = _uiState.value.copy(inWatchlist = false)
            } else {
                watchlistDao.upsert(
                    WatchlistEntity(
                        animeId = anime.id,
                        title = anime.displayTitle,
                        coverImageUrl = anime.coverImageUrl,
                        addedAtEpochMillis = System.currentTimeMillis()
                    )
                )
                _uiState.value = _uiState.value.copy(inWatchlist = true)
            }
        }
    }
}
