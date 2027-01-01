# ADR 0001: Cross-platform foundation

- **Status:** Accepted as the initial implementation direction; playback backend choices remain open.
- **Date:** 2027-01-01

## Context

EchoX targets Android and Windows. The project needs a shared product experience without forcing platform-specific playback, file access, lifecycle, or media-session behavior into common code.

## Decision

1. Use Kotlin Multiplatform for shared domain and data logic.
2. Use Compose Multiplatform for the shared UI direction.
3. Use AndroidX Media3 for Android playback.
4. Keep Windows playback behind a platform-neutral interface. Evaluate candidate backends with a working prototype before selecting one.
5. Keep the first release local-first. Online providers must not be required to browse or play a user's local library.
6. Use pragmatic Clean Architecture. Start with a small number of Gradle modules and split only when a boundary has real value.

## Consequences

- Common code owns track/library models, use cases, queue rules, and repository contracts.
- Platform source sets own permissions, media access, decoding, audio focus, background playback, and OS integration.
- The shared UI must adapt to touch on Android and keyboard/mouse on Windows.
- The first technical milestone is a minimal Android + Windows build, followed by playback prototypes.
- The Windows engine is intentionally undecided until compatibility, licensing, packaging size, and maintenance are evaluated.

## Revisit when

A prototype shows that the chosen UI/build approach cannot meet target platform requirements, or measured performance/packaging constraints require a different boundary.
