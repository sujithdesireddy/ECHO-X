# EchoX — Roadmap

Phases are ordered by dependency, not fixed calendar dates. Each phase should end with a working, testable result.

## Phase 0 — Product and technical foundation
- [x] Define vision, platforms, principles, and first-release boundaries.
- [x] Draft architecture, stack, and phased roadmap.
- [x] Review and accept the initial platform and architecture direction (ADR 0001).
- [x] Create the Kotlin Multiplatform Gradle project and Gradle wrapper.
- [x] Record the initial platform and architecture decision.

**Exit:** scope is clear; the Windows desktop compile is verified in GitHub Actions. Android build verification remains open.

## Phase 1 — App foundation
- [x] Configure Android and Windows application entry points.
- [ ] Add Compose navigation and a small design system.
- [ ] Establish coroutine, state, and dependency-injection conventions.
- [ ] Add SQLDelight and the first schema migration.
- [x] Add CI jobs for Windows compilation and Android debug packaging (Android SDK setup still being corrected).
- [x] Create an initial shared Compose app shell and sample library preview.

**Exit:** both targets build and navigate cleanly; Android build verification remains open.

## Phase 2 — Local library
- [x] Add an Android MediaStore scanner with runtime audio permission handling.\n- [ ] Add Android user-selected folder access and verify scanning on physical devices.
- [x] Implement Windows folder selection and basic audio-file discovery.\n- [x] Read common audio tags and duration on Windows using Jaudiotagger (artwork extraction remains open).
- [ ] Read common audio metadata and artwork.
- [ ] Persist library records and scan state.
- [ ] Browse songs, albums, and artists.
- [ ] Add local search, favourites, and basic playlists.

**Exit:** a persistent local library works on both platforms.

## Phase 3 — Playback
- [x] Add the Android Media3 playback-service and media-session foundation.\n- [x] Connect basic Android UI play/pause to Media3 through MediaController.\n- [ ] Verify background playback, audio focus, and media notifications on a physical device.
- [x] Add a provisional Windows LibVLC/JNA playback adapter; it currently requires a matching 64-bit VLC installation.\n- [ ] Validate Windows playback formats, lifecycle, seeking, and packaging on real hardware.
- [x] Implement platform-independent queue state, next/previous, shuffle, and repeat rules (unit tests added).\n- [ ] Connect queue state to real platform playback engines and implement play/pause/seek.
- [ ] Add Android background playback and media-session controls.
- [ ] Add Windows media keys and keyboard shortcuts where supported.
- [ ] Handle missing files, interruptions, and playback errors.
- [ ] Test formats and resource use on real devices.

**Exit:** local playback is reliable beyond a demo.

## Phase 4 — Product polish
- [ ] Finish responsive layouts and Now Playing.
- [ ] Add dark/light themes and restrained customization.
- [ ] Add history and appropriate queue persistence.
- [ ] Add lyrics only after selecting a compliant source.
- [ ] Add accessibility and localization foundations.
- [ ] Profile startup, scrolling, memory, and artwork caching.

**Exit:** the core experience is coherent, accessible, and performant.

## Phase 5 — Online sources and integrations
- [ ] Add a provider capability model.
- [ ] Add one legitimate online source, such as a supported radio stream.
- [ ] Verify provider rules before account linking or playback integration.
- [ ] Clearly label metadata-only, external-playback, and in-app-playback capabilities.
- [ ] Add offline, authentication, and provider-error states.

**Exit:** at least one online source works within its documented permissions.

## Phase 6 — Optional cross-device features
- [ ] Design opt-in sync and conflict behavior.
- [ ] Add playlist/preferences export and restore.
- [ ] Consider shared playlists and playback handoff only after privacy and platform constraints are understood.

**Exit:** sync is optional, transparent, and secure.

## Phase 7 — Release readiness
- [ ] Test clean installs, upgrades, and database migrations.
- [ ] Test on low-memory Android hardware and modest Windows PCs.
- [ ] Review permissions, secrets, dependencies, licenses, and privacy disclosures.
- [ ] Add crash-safe errors and useful diagnostics.
- [ ] Prepare Android APK/AAB and Windows installer.
- [ ] Complete setup, user, contribution, and troubleshooting docs.
- [ ] Tag a release with release notes and checksums.

**Exit:** a new user can install and use EchoX without developer assistance.

## Explicitly deferred
Custom streaming infrastructure, copyrighted catalogue hosting, DRM circumvention, unofficial stream extraction, AI recommendations, social features, and a custom DSP engine without a demonstrated need.

## Working rule
Build one complete vertical slice at a time: UI → use case → repository → persistence/platform implementation → tests. Prefer one finished feature over many unfinished screens.
