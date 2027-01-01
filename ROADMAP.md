# EchoX — Roadmap

Phases are ordered by dependency, not fixed calendar dates. A checked item means the code or documentation exists; physical-device behavior is marked separately and is not implied by a successful compile.

## Phase 0 — Product and technical foundation
- [x] Define vision, platforms, principles, and first-release boundaries.
- [x] Draft architecture, stack, and phased roadmap.
- [x] Accept the initial platform and architecture direction (ADR 0001).
- [x] Create the Kotlin Multiplatform Gradle project and wrapper.
- [x] Record the provisional Windows playback decision (ADR 0002).

**Exit:** initial architecture and project foundation exist.

## Phase 1 — App foundation
- [x] Configure Android and Windows application entry points.
- [x] Add a shared Compose app shell: Listen, Library, Search, Now Playing, Settings.
- [ ] Add proper navigation, responsive layouts, and reusable design-system components.
- [ ] Establish ViewModel, coroutine, state, and dependency-injection conventions.
- [x] Add CI for Windows desktop compilation/shared tests and Android debug APK packaging.
- [x] Verify both CI jobs pass on the latest checked workflow.

**Exit:** both targets compile in CI. Physical installation and runtime validation remain open.

## Phase 2 — Local library
- [x] Add Android MediaStore scanning with runtime audio permission handling.
- [x] Return Android content URIs and core track metadata.
- [x] Add Windows folder selection and recursive audio-file discovery.
- [x] Read common Windows audio tags and duration using Jaudiotagger.
- [ ] Add Android Storage Access Framework folder selection where useful.
- [ ] Add robust scan progress, cancellation, and incremental reconciliation.
- [ ] Extract and cache artwork with bounded memory/disk usage.
- [ ] Add local database persistence and schema migrations.
- [ ] Browse albums, artists, and genres; add sorting and filtering.
- [ ] Add favourites, editable playlists, and playback history.

**Exit:** a persistent library works after app restarts on both platforms.

## Phase 3 — Playback
- [x] Add Android Media3 ExoPlayer + MediaSessionService foundation.
- [x] Connect basic Android selected-track play/pause through MediaController.
- [x] Add a provisional Windows LibVLC/JNA local-file play/pause adapter.
- [x] Add shared queue selection, shuffle, repeat-one/all/off, and common unit tests.
- [ ] Connect shared queue transitions to both platform engines.
- [ ] Add playback progress, seeking, next/previous, and end-of-track handling.
- [ ] Verify Android background playback, audio focus, notifications, and interruptions on hardware.
- [ ] Verify Windows formats, lifecycle, missing-VLC behavior, and resource cleanup on hardware.
- [ ] Add Android system media controls and Windows keyboard/media-key controls.
- [ ] Add robust missing-file and playback-error recovery.

**Exit:** local playback is reliable beyond a compile-tested prototype.

## Phase 4 — Product polish
- [ ] Finish the Now Playing experience and responsive layouts.
- [ ] Add artwork presentation and dark/light theme preferences.
- [ ] Add queue persistence and playback history.
- [ ] Add accessibility and localization foundations.
- [ ] Profile startup, scanning, scrolling, memory, and artwork caching.

**Exit:** the core experience is coherent, accessible, and efficient.

## Phase 5 — Online sources and integrations
- [ ] Define provider capability and authentication contracts.
- [ ] Select one legitimate online source, such as a permitted radio stream.
- [ ] Verify each provider's current developer and playback rules before implementation.
- [ ] Clearly distinguish metadata, playlist operations, external playback, and in-app playback.
- [ ] Add offline, authentication, rate-limit, and provider-error states.

**Exit:** one online source works within its documented permissions.

## Phase 6 — Optional cross-device features
- [ ] Design opt-in sync and conflict behavior.
- [ ] Add playlist/preferences export and restore.
- [ ] Consider shared playlists and playback handoff only after privacy and platform constraints are understood.

**Exit:** sync is optional, transparent, and secure.

## Phase 7 — Release readiness
- [ ] Test clean installs, upgrades, and database migrations.
- [ ] Test on low-memory Android hardware and modest Windows PCs.
- [ ] Review permissions, dependencies, licenses, privacy, and diagnostics.
- [ ] Prepare signed Android APK/AAB and a Windows installer.
- [ ] Complete setup, user, contribution, and troubleshooting documentation.
- [ ] Tag a release with notes and checksums.

**Exit:** a new user can install and use EchoX without developer assistance.

## Explicitly deferred
Custom streaming infrastructure, copyrighted catalogue hosting, DRM circumvention, unofficial stream extraction, AI recommendations, social features, and a custom DSP engine without a demonstrated need.

## Working rule
Build one complete vertical slice at a time: UI → use case → repository → persistence/platform implementation → tests. A successful CI build is necessary, but it is not a substitute for testing real playback on devices.
