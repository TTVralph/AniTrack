package com.anitrack.app.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.anitrack.app.data.model.Anime

@Composable
fun HomeScreen(
    onAnimeClick: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            state.isLoading -> CircularProgressIndicator(modifier = Modifier.Companion.align(Alignment.Center))
            state.error != null -> Text(
                text = "Couldn't load: ${state.error}",
                modifier = Modifier.align(Alignment.Center).padding(24.dp)
            )
            else -> Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                AnimeRow(title = "Trending Now", items = state.trending, onAnimeClick = onAnimeClick)
                AnimeRow(title = "This Season", items = state.seasonal, onAnimeClick = onAnimeClick)
                AnimeRow(title = "Top Rated", items = state.topRated, onAnimeClick = onAnimeClick)
            }
        }
    }
}

@Composable
private fun AnimeRow(title: String, items: List<Anime>, onAnimeClick: (Int) -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items) { anime ->
                AnimePoster(anime = anime, onClick = { onAnimeClick(anime.id) })
            }
        }
    }
}

@Composable
private fun AnimePoster(anime: Anime, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .size(width = 120.dp, height = 200.dp)
            .clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = anime.coverImageUrl,
            contentDescription = anime.displayTitle,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 4.dp)
        )
    }
}
