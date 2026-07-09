package com.anitrack.app.ui.details

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage

@Composable
fun DetailsScreen(
    onPlayEpisode: (episode: Int) -> Unit,
    onBack: () -> Unit,
    viewModel: DetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    when {
        state.isLoading -> CircularProgressIndicator(modifier = Modifier.padding(24.dp))
        state.anime == null -> Text("Not found", modifier = Modifier.padding(24.dp))
        else -> {
            val anime = state.anime!!
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    AsyncImage(
                        model = anime.bannerImageUrl ?: anime.coverImageUrl,
                        contentDescription = anime.displayTitle,
                        modifier = Modifier.fillMaxWidth().height(180.dp)
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(anime.displayTitle, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            anime.genres.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "${anime.status ?: ""} • ${anime.episodes?.let { "$it episodes" } ?: "? episodes"} • ${anime.averageScore?.let { "$it%" } ?: ""}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Text(
                            text = anime.description.orEmpty().replace(Regex("<[^>]*>"), ""),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 6,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 12.dp)
                        )

                        Row(modifier = Modifier.padding(top = 16.dp)) {
                            if (state.inWatchlist) {
                                OutlinedButton(onClick = { viewModel.toggleWatchlist() }) {
                                    Text("Remove from Watchlist")
                                }
                            } else {
                                Button(onClick = { viewModel.toggleWatchlist() }) {
                                    Text("Add to Watchlist")
                                }
                            }
                        }
                    }
                }

                val episodeCount = anime.episodes ?: 0
                if (episodeCount > 0) {
                    items((1..episodeCount).toList()) { ep ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("Episode $ep", modifier = Modifier.padding(end = 12.dp))
                            OutlinedButton(onClick = { onPlayEpisode(ep) }) {
                                Text("Play")
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            "Episode count unknown yet — check back once AniList lists it.",
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}
