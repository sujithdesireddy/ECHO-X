# EchoX — Architecture

## 1. Goals
Share product logic across Android and Windows where practical; isolate platform APIs; keep local playback independent of online services; make provider integrations replaceable and policy-compliant; and keep the codebase understandable for a small team.

Use pragmatic Clean Architecture. Separate presentation, domain, data, and platform implementations without creating a module for every small class.

## 2. Conceptual flow

```text
Compose UI (Android / Windows)
          |
       ViewModels
          |
    Domain / Use cases
          |
    Repository contracts
       /          \
  Local data    Provider adapters
      |                |
  SQLDelight       Ktor / official SDKs
      |
 Platform services
      |
 PlaybackEngine interface
    /                 \
Android Media3     Windows backend
```

This is a conceptual boundary map, not a mandate to create every Gradle module immediately.

## 3. Layers
### Presentation
Compose Multiplatform screens, navigation, reusable components, and ViewModels. Expose screen state through StateFlow. ViewModels coordinate use cases; they do not contain SQL, HTTP, or native player code.

### Domain
Platform-independent entities, value objects, use cases, repository contracts, and playback abstractions. No Android, Windows, database, or network dependencies.

### Data
Repository implementations, SQLDelight queries, metadata mapping, local artwork lookup, network clients, and provider adapters. Represent permission, file, network, and provider errors explicitly.

### Platform
Android media access, permissions, background playback, audio focus, notifications, and media sessions. Windows file access, media keys, window lifecycle, playback integration, and packaging.

## 4. Starting contracts

```kotlin
interface PlaybackEngine {
    val state: StateFlow<PlaybackState>
    suspend fun setQueue(items: List<PlayableItem>, startIndex: Int = 0)
    fun play()
    fun pause()
    fun seekTo(positionMs: Long)
    fun skipNext()
    fun skipPrevious()
    fun release()
}
```

```kotlin
interface MusicRepository {
    fun observeLibrary(): Flow<LibrarySnapshot>
    suspend fun scan(source: MusicSource): ScanResult
    suspend fun search(query: String): List<Track>
    suspend fun getTrack(id: TrackId): Track?
}
```

```kotlin
interface MusicProvider {
    val providerId: String
    suspend fun search(query: String): ProviderSearchResult
    suspend fun getTrack(trackId: String): ProviderTrack?
    // Playback exists only when the provider officially permits it.
}
```

These are sketches to guide implementation, not frozen APIs. Provider search results must not automatically be treated as playable tracks. Model capabilities explicitly: metadata, playlist operations, external playback, or in-app playback. The initial shared `QueueController` now implements queue selection, repeat-one/all/off, and shuffle selection without depending on a platform audio engine. It is intentionally not a player: platform adapters must consume its selected items and report actual playback state.

## 5. Playback
- **Android:** use AndroidX Media3 / ExoPlayer. The app now has a MediaSessionService, MediaStore scanner, runtime audio permission handling, and a basic UI play/pause path through MediaController. Validate background playback, audio focus, interruptions, noisy-output events, and lifecycle on real devices.
- **Windows:** the initial adapter calls the LibVLC C API directly through JNA and currently expects a separately installed 64-bit VLC desktop application. It avoids the GPLv3 vlcj wrapper; LibVLC itself is LGPL-2.1. Physical playback validation, installer bundling, plugin packaging, and license review remain open. Revisit Windows Media Foundation if the external VLC requirement is not acceptable.
- **Shared rules:** queue semantics, shuffle/repeat state, and playback models belong in common code. Decoding, buffering, output, and OS integration belong in platform adapters.
- Missing files and stream failures must not crash the queue. Do not claim bit-perfect or gapless output until verified per backend.

## 6. Local library and storage
SQLDelight is the proposed multiplatform persistence layer. Store stable track IDs, metadata, source locations, playlists, favourites, history, and preferences. Keep artwork in a bounded cache rather than duplicating large blobs in database rows.

Scanning should be cancellable and incremental: obtain user-authorized access, enumerate supported audio files, read metadata off the UI thread, upsert changes, handle removed/inaccessible items, and report progress. Android now has an initial MediaStore scanner that returns content URIs and core metadata; persistence, incremental scan reconciliation, artwork, and user-selected folder access remain to be implemented. Windows now has a folder picker, recursive audio-file discovery, and metadata/duration extraction through Jaudiotagger; database persistence, incremental reconciliation, and artwork caching remain open. On Android, use supported media APIs and the Storage Access Framework as appropriate; do not assume unrestricted filesystem access.

## 7. Providers and security
Each provider is an isolated adapter that declares its capabilities and authentication requirements. Use official APIs/SDKs, respect subscription, territory, licensing, rate limits, and developer policies. Store credentials in platform-secure storage. Never commit tokens, log secrets, or store credentials in plaintext preferences.

## 8. Quality and tests
- Domain tests: queue transitions, shuffle, repeat, playlists, and use cases.
- Data tests: database migrations, repository queries, and provider mapping.
- Platform tests: actual playback, permissions, interruptions, and media controls.
- UI tests: navigation, empty states, errors, and accessibility.
- Performance: startup, large-library scanning, artwork cache, memory, and scrolling.

## 9. Logical repository layout

```text
EchoX/
├── composeApp/src/{commonMain,androidMain,desktopMain}/
├── core/{domain,data,database,design-system}/
├── playback/{common,android,desktop}/
├── providers/{local,radio,integrations}/
├── docs/decisions/
├── gradle/
├── PROJECT_BRIEF.md
├── ARCHITECTURE.md
├── ROADMAP.md
└── TECH_STACK.md
```

Treat this as a target organization. Start from the official Kotlin Multiplatform template and introduce modules only when they provide real value.

## 10. Decisions to validate
1. Compose Multiplatform build and packaging on target Windows and Android environments.
2. Android Media3 background playback and media access.
3. Windows playback backend, supported formats, licensing, and installer footprint.
4. SQLDelight migrations and scan performance on a large library.
5. Memory and app size on a low-memory Android device.
