# EchoX — Technical Stack

This is the proposed baseline. Pin real dependency versions in the Gradle version catalog when the project is initialized. Verify compatibility at that time rather than copying stale version numbers from this document.

## Proposed stack

| Area | Technology | Purpose |
|---|---|---|
| Language | Kotlin | Shared implementation language |
| Cross-platform | Kotlin Multiplatform | Share domain and data logic |
| UI | Compose Multiplatform | Shared declarative UI |
| Android playback | AndroidX Media3 / ExoPlayer | Native playback and media sessions |
| Windows playback | Evaluate libVLC vs Windows Media Foundation | Select after a real compatibility prototype |
| Persistence | SQLDelight | Typed SQL and multiplatform database |
| Networking | Ktor | Shared HTTP client where useful |
| Serialization | kotlinx.serialization | Typed data mapping |
| Async/state | Coroutines + Flow | Structured concurrency and observable state |
| Dependency injection | Koin candidate | Shared DI; manual injection is fine initially |
| Tests | Kotlin Test + platform/UI tests | Verify shared and native behavior |
| Build | Gradle Kotlin DSL | Kotlin ecosystem build tooling |

## Android notes
- Use Media3 for playback and MediaSessionService for background playback and system controls.
- Use Android-supported media access and the Storage Access Framework.
- Handle audio focus, interruptions, notification permissions where applicable, and unavailable media.
- Keep background work bounded and lifecycle-aware.

## Windows notes
- Compose Multiplatform desktop is the initial UI direction.
- Confirm supported Windows versions and CPU architectures against the chosen toolchain.
- Compare Windows playback backends using common formats (MP3, AAC/M4A, FLAC, WAV, OGG/Opus), seeking, metadata, output devices, packaging size, and licensing.
- Validate keyboard shortcuts, media keys, folder permissions, installer, and update behavior.

## Low-resource constraints
EchoX should remain usable on entry-level Android devices and modest Windows hardware:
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
- Keep dependency versions in a Gradle version catalog.
- Keep third-party licenses and notices accurate, especially for native media libraries.
- Never commit API keys, tokens, signing secrets, or local configuration.

## Provider integration policy
No provider is assumed to allow unrestricted playback. Use official APIs/SDKs only. Document whether each integration supports account linking, search, metadata, playlist operations, playback control, or in-app audio. Do not scrape private endpoints, bypass DRM, extract protected streams, or imply that a metadata API grants audio rights.

## Validation checklist
- [ ] Generate a fresh Kotlin Multiplatform project and compile Android + Windows.
- [ ] Confirm Compose desktop packaging on the target Windows environment.
- [ ] Prototype Android Media3 background playback.
- [ ] Compare Windows playback backends using real files and output devices.
- [ ] Test SQLDelight migrations and large-library queries.
- [ ] Check app size and memory on the target low-memory phone.
- [ ] Confirm licenses and current provider API policies before implementation.
