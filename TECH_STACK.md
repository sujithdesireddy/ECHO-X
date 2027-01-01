# EchoX — Technical Stack

This document distinguishes the technologies already present in the repository from candidates that still need implementation and validation.

## Current baseline

| Area | Technology | Status |
|---|---|---|
| Language | Kotlin | In use |
| Cross-platform | Kotlin Multiplatform | Project configured |
| UI | Compose Multiplatform + Material 3 | Shared app shell implemented |
| Android playback | AndroidX Media3 / ExoPlayer | Service and basic UI play/pause path implemented |
| Windows playback | LibVLC C API through JNA | Provisional local play/pause adapter; VLC installed separately |
| Windows metadata | Jaudiotagger | Used for common tags and duration |
| Shared tests | Kotlin Test | Queue tests run in CI |
| Build | Gradle Kotlin DSL + version catalog | In use |
| CI | GitHub Actions | Windows compile/shared tests and Android debug APK build pass |

## Candidates, not yet implemented
- **Persistence:** SQLDelight is the leading candidate for typed multiplatform SQL and migrations.
- **Networking:** Ktor if/when legitimate online sources require shared HTTP.
- **Serialization:** kotlinx.serialization for typed data mapping.
- **Async/state:** Coroutines + Flow for structured concurrency and observable state.
- **Dependency injection:** Koin is a candidate; manual injection is acceptable while the app is small.

Do not add dependencies until a concrete vertical slice needs them.

## Android notes
- Use Media3 and MediaSessionService for background playback and system controls.
- Use MediaStore and the Storage Access Framework for user-authorized media access.
- Handle audio focus, interruptions, notification behavior, and unavailable media.
- Keep background work bounded and lifecycle-aware.
- Test on low-memory Android Go hardware before increasing cache sizes or background work.

## Windows notes
- Compose Multiplatform desktop is the initial UI direction.
- The current playback adapter loads LibVLC from a separately installed 64-bit VLC desktop application.
- Verify common formats, seeking, end-of-track behavior, output devices, native dependency packaging, and license obligations.
- Validate keyboard shortcuts, media keys, folder permissions, installer, and update behavior.

## Low-resource constraints
- Lazy lists and incremental library loading.
- Thumbnail artwork in lists; decode full artwork only when needed.
- Bounded disk and memory caches.
- Cancellable background scanning with progress.
- Avoid continuous polling and unnecessary animation.
- Release player resources and file handles deterministically.
- Measure startup, idle memory, scan time, and scrolling before optimizing blindly.

## Engineering conventions
- Prefer immutable domain models and explicit result/error types.
- Use suspend functions for one-shot work and Flow for observable state.
- Keep platform APIs out of common domain code.
- Avoid global mutable state and unnecessary singleton services.
- Keep dependency versions in the Gradle version catalog.
- Keep third-party licenses and notices accurate, especially for native media libraries.
- Never commit API keys, tokens, signing secrets, or local configuration.

## Provider integration policy
No provider is assumed to allow unrestricted playback. Use official APIs/SDKs only. Document whether each integration supports account linking, search, metadata, playlist operations, playback control, or in-app audio. Do not scrape private endpoints, bypass DRM, extract protected streams, or imply that a metadata API grants audio rights.
