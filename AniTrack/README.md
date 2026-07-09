# AniTrack

A native Android (Kotlin + Jetpack Compose) anime discovery and tracking app, built around
the public [AniList GraphQL API](https://anilist.co/graphiql).

## What's included

- **Home** — trending, this season, and top-rated rows, all sourced from AniList.
- **Search** — debounced live search against AniList.
- **Details** — synopsis, genres, score, episode list, add/remove from watchlist.
- **Watchlist** — persisted locally with Room.
- **Player** — a Media3 (ExoPlayer) screen wired to a **pluggable `VideoProvider` interface**.

## Why the player needs a "provider"

AniList only gives metadata (titles, art, scores, episode counts) — it has no video. AniTrack
deliberately ships with **no built-in video source**. `provider/VideoProvider.kt` defines the
contract; `provider/ProviderRegistry.kt` is where you register an implementation at runtime.
Until one is registered, the Player screen shows a clear "No video provider is configured"
message instead of failing silently.

A `MockProvider` (see `provider/samples/MockProvider.kt`) is included purely so you can smoke-test
navigation → details → player with a freely licensed public test stream (Apple's bip-bop HLS
sample). Register it like this in `MainActivity.onCreate` (or `AniTrackApp.onCreate`) while
developing:

```kotlin
ProviderRegistry.register(MockProvider())
```

To actually play episodes, implement `VideoProvider` against a source you have the rights to
use — e.g. your own media server, a licensed streaming API, or local files — and register that
instead.

## Architecture

- **MVVM** — `ViewModel` + `StateFlow` per screen, no business logic in Composables.
- **Hilt** for dependency injection (`di/NetworkModule.kt`, `di/DatabaseModule.kt`).
- **Retrofit + kotlinx.serialization** for the AniList GraphQL client (`data/remote/`).
- **Room** for the local watchlist (`data/local/`).
- **Navigation Compose** with a bottom nav bar (`ui/navigation/`).
- **Coil** for image loading, **Media3** for playback.

## Building

Open in Android Studio (Koala+) or run:

```
./gradlew :app:assembleDebug
```

(This scaffold omits the Gradle wrapper jar — run `gradle wrapper` once inside the project,
or open it in Android Studio which will generate one automatically.)
