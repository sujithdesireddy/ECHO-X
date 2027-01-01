# EchoX

> Listen freely. Organize beautifully. Experience music differently.

EchoX is an independent music player project for **Android and Windows**, focused on a beautiful local music library, reliable playback, efficient resource use, and carefully selected online integrations.

The project has an initial **Kotlin Multiplatform application scaffold** for Android and Windows desktop, with a shared Compose UI preview and GitHub Actions build jobs. Playback and real local-library access are not implemented yet.

## Project documents

- [Project Brief](PROJECT_BRIEF.md) — vision, users, principles, and first-release scope.
- [Architecture](ARCHITECTURE.md) — layers, playback boundaries, data flow, and validation decisions.
- [Technical Stack](TECH_STACK.md) — proposed technologies and platform considerations.
- [Roadmap](ROADMAP.md) — phased development plan and exit criteria.
- [Contributing](CONTRIBUTING.md) — contribution and change guidelines.
- [Provider Integration Policy](docs/PROVIDER_INTEGRATION_POLICY.md) — rules for compliant service integrations.
- [Build Guide](docs/BUILDING.md) — requirements and build commands.
- [Third-party Notices](docs/THIRD_PARTY_NOTICES.md) — external libraries and license notes.
- [Windows Playback Evaluation](docs/WINDOWS_PLAYBACK_EVALUATION.md) — backend trade-offs and selection criteria.
- [ADR 0001](docs/decisions/0001-platform-and-architecture.md) — initial cross-platform architecture decision.\n- [ADR 0002](docs/decisions/0002-windows-playback-adapter.md) — provisional Windows LibVLC playback adapter.

## Guiding principles

- Local music must work offline and without an account.
- Playback reliability and performance come before decorative features.
- Android and Windows should share core behavior while using native platform capabilities where appropriate.
- Provider integrations must use official APIs/SDKs and respect licensing, subscription, and developer policies.
- Personal library data stays local unless the user explicitly enables a sync feature.

## Current direction

| Area | Direction |
|---|---|
| Platforms | Android + Windows |
| Language | Kotlin |
| Shared UI | Kotlin Multiplatform + Compose Multiplatform |
| Android playback | AndroidX Media3 |
| Windows playback | To be selected after a prototype |
| Local database | SQLDelight (proposed) |
| Networking | Ktor (where needed) |

These are proposals until validated in working prototypes. See [TECH_STACK.md](TECH_STACK.md).

## Development status

The app shell includes shared Listen, Library, Search, Now Playing, and Settings screens. The shared queue controller covers next/previous selection, shuffle, and repeat rules, with common unit tests. Android has a MediaStore scanner, runtime audio permission handling, and basic local play/pause connected to a Media3 playback service/controller. Windows has folder selection, audio-file discovery, metadata extraction, and a provisional LibVLC/JNA play/pause adapter that currently requires 64-bit VLC to be installed. Build verification is ongoing; physical Windows playback tests and installer packaging remain open.

## Responsible integrations

EchoX will not scrape protected services, bypass DRM, or extract audio streams. Search, metadata, playlist access, account linking, and playback are separate capabilities; each provider will be integrated only to the extent its official rules permit.

## License

A project license has not yet been selected. Until a license is added, do not assume that the code is available for reuse, redistribution, or modification.
