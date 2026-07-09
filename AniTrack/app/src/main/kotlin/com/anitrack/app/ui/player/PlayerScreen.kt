package com.anitrack.app.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

@Composable
fun PlayerScreen(viewModel: PlayerViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        when (val s = state) {
            is PlayerUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

            is PlayerUiState.NoProviderConfigured -> Column(
                modifier = Modifier.align(Alignment.Center).padding(24.dp)
            ) {
                Text(
                    "No video provider is configured",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "AniTrack only ships with AniList metadata and tracking. To play this episode, " +
                        "implement VideoProvider with a source you have the rights to stream and register " +
                        "it with ProviderRegistry.register(...) in your app startup code.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            is PlayerUiState.Error -> Text(
                "Playback error: ${s.message}",
                modifier = Modifier.align(Alignment.Center).padding(24.dp)
            )

            is PlayerUiState.Ready -> {
                val context = LocalContext.current
                val exoPlayer = remember(s.source.url) {
                    ExoPlayer.Builder(context).build().apply {
                        setMediaItem(MediaItem.fromUri(s.source.url))
                        prepare()
                        playWhenReady = true
                    }
                }
                DisposableEffect(exoPlayer) {
                    onDispose { exoPlayer.release() }
                }
                AndroidView(
                    factory = { PlayerView(it).apply { player = exoPlayer } },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
