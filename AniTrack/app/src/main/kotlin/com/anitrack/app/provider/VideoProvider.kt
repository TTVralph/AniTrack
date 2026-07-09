package com.anitrack.app.provider

/**
 * A single playable video stream, plus optional subtitle tracks.
 */
data class VideoSource(
    val url: String,
    val quality: String,
    val isHls: Boolean = true,
    val headers: Map<String, String> = emptyMap(),
    val subtitles: List<SubtitleTrack> = emptyList()
)

data class SubtitleTrack(
    val language: String,
    val url: String
)

/**
 * Contract for anything that can resolve an episode into a playable [VideoSource].
 *
 * AniTrack ships with NO built-in implementation of this interface — the app only knows
 * how to talk to AniList for metadata and tracking. Wiring an actual source (something you
 * have the rights to stream, a personal media server, a licensed API, etc.) is left entirely
 * to you: implement this interface and register it in [ProviderRegistry].
 */
interface VideoProvider {
    val name: String

    /** Look up this provider's internal id for an anime, given its AniList id / title. */
    suspend fun resolveSeriesId(aniListId: Int, title: String): String?

    /** Return the playable source(s) for a given episode, in preferred order. */
    suspend fun getEpisodeSources(seriesId: String, episodeNumber: Int): List<VideoSource>
}

/**
 * Central place the rest of the app asks for "the current provider." Nothing is registered
 * by default — attempting to play an episode without registering one will surface a clear
 * "no provider configured" state in the player UI instead of silently failing.
 */
object ProviderRegistry {
    private var active: VideoProvider? = null

    fun register(provider: VideoProvider) {
        active = provider
    }

    fun current(): VideoProvider? = active
}
