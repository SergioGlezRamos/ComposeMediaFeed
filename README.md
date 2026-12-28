# ComposeMediaFeed

A short-video Android app built with Jetpack Compose. It runs entirely on the device: there is no server, and likes, comments, saved videos and recorded clips are stored locally.

![Feed, creator profile, comments and publishing a video](docs/capturas.jpg)

## Features

- Vertical "For you" and "Following" feeds, with preloading of neighbouring videos, double tap to like, and pause.
- Comments, creator profiles, search and following.
- Recording of clips up to one minute long with CameraX, published to your own profile.
- Profile with published, saved and liked videos.
- Light, dark or system theme, and playback settings.

Sign-in is simulated: it validates the input and creates a local profile, without sending or storing the password. Inbox notifications, creators and initial comments are demo content. The app's interface is in Spanish.

## Tech stack

Kotlin 2.5 · Compose and Material 3 · Navigation 3 · Media3 · CameraX · Room 3 · DataStore · Hilt · Coil 3 · Coroutines and Flow · Gradle with a version catalog and convention plugins.

## Structure

| Module | Contents |
|---|---|
| `app` | Activity, bottom bar and wiring between screens |
| `build-logic` | Gradle convention plugins |
| `core:model` | Models and number/date formatting, with no Android dependencies |
| `core:database` · `core:data` | Room, DataStore, repositories and demo content |
| `core:player` | Video pager, reusable players and profile grid |
| `core:navigation` | Destinations and one navigation stack per tab |
| `core:designsystem` | Theme and shared components |
| `core:testing` | Fake repositories and test utilities |
| `feature:*` | One screen or flow per module. They do not depend on each other |

Each screen follows a unidirectional flow: the repository exposes a `Flow`, the `ViewModel` turns it into a `StateFlow` of UI state, and the UI sends events back.

The player shares three ExoPlayer instances between the visible page and its neighbours (`SlotPool`), so moving forward one video only loads one new one.

## Build

Requires JDK 17 or later and Android SDK 37. The app runs on Android 8 (API 26) and above.

```bash
./gradlew :app:installDebug
```

## Tests

```bash
./gradlew testDebugUnitTest :core:model:test   # unit tests
./gradlew connectedDebugAndroidTest            # database and end-to-end tests, requires an emulator
./gradlew :app:lintDebug
```

## Branches

The project uses GitFlow: `main` holds the released versions, `develop` is the integration branch, and work happens in `feature/*` and `release/*` branches.
