package com.anitrack.app.provider.samples

import com.anitrack.app.provider.VideoProvider
import com.anitrack.app.provider.VideoSource

/**
 * Example VideoProvider implementation, wired to a freely-licensed public test stream so you
 * can exercise the whole app (details -> episode list -> player) end to end before plugging
 * in a real source. Register it in [com.anitrack.app.AniTrackApp] or [com.anitrack.app.MainActivity]:
 *
 *   ProviderRegistry.register(MockProvider())
 *
 * Replace this with your own VideoProvider implementation pointed at content you actually
 * have the rights to stream.
 */
class MockProvider : VideoProvider {
    override val name: String = "Mock (Big Buck Bunny test stream)"

    override suspend fun resolveSeriesId(aniListId: Int, title: String): String = "mock-$aniListId"

    override suspend fun getEpisodeSources(seriesId: String, episodeNumber: Int): List<VideoSource> {
        // Publicly hosted, freely licensed (Creative Commons) sample HLS stream from
        // Apple's own test asset library, used only to demonstrate the player wiring.
        return listOf(
            VideoSource(
                url = "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_16x9/bipbop_16x9_variant.m3u8",
                quality = "Auto (test stream)",
                isHls = true
            )
        )
    }
}
