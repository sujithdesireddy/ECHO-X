# EchoX — Project Brief

> Listen freely. Organize beautifully. Experience music differently.

## Vision
EchoX is an independent music player for Android and Windows. It combines a polished local music library with reliable playback, selected online sources, and integrations that respect each provider's official rules. It takes inspiration from the clarity of modern music apps while keeping its own identity and implementation.

## Product principles
- **Local-first:** browse and play personal music without an account or internet connection.
- **Lightweight:** fast startup, efficient memory use, bounded artwork caching, and minimal background work.
- **Reliable audio:** queue behavior, interruptions, seeking, and recovery take priority over visual gimmicks.
- **Honest integrations:** distinguish playable audio, catalogue metadata, playlist access, radio streams, and external playback.
- **Privacy by default:** keep library data on-device unless the user explicitly enables sync.
- **Accessible:** readable typography, keyboard support on Windows, and touch-friendly controls on Android.
- **Maintainable:** clear boundaries, tests, documented decisions, and no premature complexity.

## Platforms
- **Android:** modern Android support with special attention to entry-level devices and limited memory.
- **Windows:** Windows 10 and later, with a desktop experience suited to keyboard and mouse.

## Core experience
### Library
- Scan user-authorized music locations.
- Browse songs, albums, artists, and genres.
- Search, sort, filter, favourite, and manage playlists.
- Read supported metadata and artwork; handle missing files gracefully.

### Playback
- Play, pause, seek, next, previous, volume, and queue management.
- Shuffle, repeat, and playback history.
- Android background playback and system media controls.
- Windows keyboard shortcuts and media-key support where available.
- Advanced audio features only when verified on the selected engine.

### Online and personalization
- Legitimate radio and stream sources.
- Provider catalogue search and account integrations where officially permitted.
- Lawful, reliable lyrics sources.
- Dark/light themes and useful playback preferences.
- Optional listening statistics and backup/sync with clear user control.

## Integration reality
An integration does not automatically grant the right to play a service's entire catalogue inside EchoX. A provider may permit account linking, search, metadata, playlist import, or playback control while restricting audio playback to its own app, subscription tier, or approved SDK. Use official APIs/SDKs only. Do not scrape protected services, extract streams, or bypass DRM.

## First release
The first useful release should focus on Android and Windows local scanning, persistent library browsing, dependable local playback, queue, favourites, basic playlists, local search, themes, tests, and documentation.

## Not in the first release
No hosted copyrighted catalogue, DRM circumvention, custom streaming infrastructure, AI recommendations, social feed, or custom DSP engine without a demonstrated need.

## Current implementation stage
An Android/Windows Kotlin Multiplatform project exists. The shared app shell and queue logic compile; CI currently passes the Windows desktop compile/shared tests and Android debug APK build. Android has an initial MediaStore scanner and basic Media3 play/pause path. Windows has folder scanning, metadata extraction, and a provisional LibVLC/JNA local-file play/pause adapter. Persistent library data, full playback controls, artwork, playlists/favourites, physical-device validation, and release packaging remain unfinished.

## Success criteria
A user can install EchoX, select their own music, build a persistent library, and play it reliably on either platform—with low resource usage and no mandatory account.
