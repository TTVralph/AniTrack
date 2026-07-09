package com.anitrack.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anitrack.app.data.model.Anime
import com.anitrack.app.data.repository.AniListRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val trending: List<Anime> = emptyList(),
    val seasonal: List<Anime> = emptyList(),
    val topRated: List<Anime> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: AniListRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val (season, year) = currentSeason()
                val trending = repository.trending()
                val seasonal = repository.seasonal(season, year)
                val topRated = repository.topRated()
                _uiState.value = HomeUiState(
                    isLoading = false,
                    trending = trending,
                    seasonal = seasonal,
                    topRated = topRated
                )
            } catch (t: Throwable) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = t.message ?: "Failed to load")
            }
        }
    }

    private fun currentSeason(): Pair<String, Int> {
        val now = LocalDate.now()
        val season = when (now.monthValue) {
            in 1..3 -> "WINTER"
            in 4..6 -> "SPRING"
            in 7..9 -> "SUMMER"
            else -> "FALL"
        }
        return season to now.year
    }
}
