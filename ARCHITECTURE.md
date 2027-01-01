# EchoX — Architecture

## 1. Goals
Share product logic across Android and Windows where practical; isolate platform APIs; keep local playback independent from online services; make provider integrations replaceable and policy-compliant; and keep the codebase understandable for a small team.

Use pragmatic Clean Architecture. Separate presentation, domain, data, and platform implementations without creating a module for every small class.

## 2. Current repository shape

```text
EchoX/
├── shared/                 # Kotlin Multiplatform models, queue logic, Compose UI
├── androidApp/              # Android entry point, MediaStore scanner, Media3 service
├── desktopApp/              # Compose Desktop, folder scan, metadata, LibVLC/JNA adapter
├── docs/decisions/          # Architecture decision records
├── gradle/                  # Wrapper and version catalog
└── .github/workflows/       # Android + Windows CI
```

This is the current pragmatic layout. It may evolve as persistence and repository implementations are introduced.

## 3. Intended dependency flow

```text
Compose screens
      |
Screen state / use cases
      |
Domain models + repository contracts
      |
Local data / provider adapters
      |
Platform media access + playback engines
   /                         \
Android Media3             Windows backend
```

The current app is an early vertical slice, not yet a fully separated Clean Architecture implementation. In particular, ViewModels, use cases, repositories, and database persistence remain future work.

## 4. Boundaries
- **Presentation:** Compose Multiplatform screens and reusable components. UI state should become observable and lifecycle-aware as the app grows.
- **Domain:** platform-independent track, queue, playlist, and playback concepts. Do not import Android, Windows, SQL, or provider SDK types here.
- **Data:** repository implementations, database queries, metadata mapping, artwork cache, and provider adapters.
- **Platform:** Android media access, permissions, background playback, audio focus, notifications, media sessions; Windows file access, media keys, window lifecycle, native playback, and packaging.

## 5. Playback
- **Android:** AndroidX Media3 / ExoPlayer. The current app has a MediaSessionService, MediaStore scanner, runtime audio permission request, and basic selected-track play/pause via MediaController. Validate background playback, audio focus, interruptions, noisy-output events, media notifications, and lifecycle on real devices.
- **Windows:** a small direct LibVLC C API binding through JNA. It currently expects a separately installed matching 64-bit VLC desktop application. The adapter supports basic local-file play/pause only; seeking, progress, end-of-track integration, and installer packaging are not implemented. Physical playback validation and native dependency/license packaging review remain open.
- **Shared queue:** the common QueueController implements next/previous selection, shuffle, and repeat-one/all/off. It selects tracks but does not decode audio or own actual platform playback state.
- **Honesty rule:** do not claim gapless or bit-perfect playback, advanced DSP, or reliable format coverage until verified per backend.

## 6. Local library and storage
Current scanning:
- Android uses MediaStore and returns content URIs with title, artist, album, and duration.
- Windows uses a folder picker, recursive file discovery, and Jaudiotagger for common tags and duration.

Still required:
- persistent library and scan state;
- cancellable/incremental scan reconciliation and removal detection;
- album/artist/genre grouping and sorting;
- artwork extraction with bounded caches;
- favourites, playlists, and history;
- Android user-selected folder support where MediaStore is insufficient.

SQLDelight remains a candidate for multiplatform persistence, not an implemented dependency. Keep artwork out of large database rows; store compact metadata and cache artwork separately.

## 7. Provider integrations and security
Each provider must declare capabilities independently: account linking, catalogue search, metadata, playlist read/write, external playback, and in-app playback. Use official APIs/SDKs only and respect subscription, territory, licensing, rate limits, and developer policies. Search results and metadata are not automatically playable audio. Never scrape protected services, bypass DRM, or extract protected streams. Store credentials in platform-secure storage and never commit or log secrets.

## 8. Testing and quality
- **Existing:** common queue unit tests; CI compiles the Windows desktop target and runs shared JVM tests; CI builds and uploads an Android debug APK.
- **Not yet covered:** scanner tests, database migrations, repository behavior, UI navigation, physical playback, permissions, interruptions, accessibility, and low-memory performance.
- **Release validation:** test large libraries, missing files, unusual metadata, long playback sessions, resource cleanup, and clean installation.

## 9. Planned contracts (not yet implemented)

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

These are design sketches, not current source APIs. Introduce them when the first repository/persistence vertical slice is implemented.

## 10. Performance constraints
Design for modest Windows PCs and entry-level Android devices:
- scan off the UI thread and make it cancellable;
- lazy-load large lists;
- bound artwork caches;
- avoid continuous polling and decorative animation;
- release native player handles and file resources deterministically;
- measure startup, idle memory, scan time, and scrolling before optimizing blindly.
