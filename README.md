# Afterglow

Afterglow is an Android music-player prototype built with Kotlin, Jetpack Compose and Media3.

## Current features
- Dark music-player interface
- Search and stream tracks surfaced by the Audius discovery API
- In-app saved-track list
- Basic playback controls

## Important limitations
- The current Downloads tab is a saved-track list, not true offline audio downloads.
- Offline downloads must only be added for tracks whose provider terms permit them.
- The app does not include Spotify's licensed commercial catalog.
- Background playback, persistent library storage, playlists and lock-screen controls are not implemented yet.

## Build
GitHub Actions builds a debug APK on each push to `main`. Download the `Afterglow-debug-apk` artifact from the Actions run.
