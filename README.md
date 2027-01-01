# EchoX

> Listen freely. Organize beautifully. Experience music differently.

EchoX is an independent music player for **Android and Windows**. It is being built around a polished local music library, reliable playback, efficient resource use, and carefully scoped online integrations.

## Project documents
- [Project Brief](PROJECT_BRIEF.md) — vision, users, principles, and first-release scope.
- [Architecture](ARCHITECTURE.md) — layers, playback boundaries, data flow, and validation decisions.
- [Technical Stack](TECH_STACK.md) — selected technologies and remaining proposals.
- [Roadmap](ROADMAP.md) — phased development plan and exit criteria.
- [Contributing](CONTRIBUTING.md) — contribution and change guidelines.
- [Provider Integration Policy](docs/PROVIDER_INTEGRATION_POLICY.md) — rules for compliant service integrations.
- [Build Guide](docs/BUILDING.md) — requirements and build commands.
- [Third-party Notices](docs/THIRD_PARTY_NOTICES.md) — external libraries and license notes.
- [Windows Playback Evaluation](docs/WINDOWS_PLAYBACK_EVALUATION.md) — backend trade-offs and selection criteria.
- [ADR 0001](docs/decisions/0001-platform-and-architecture.md) — initial cross-platform architecture decision.
- [ADR 0002](docs/decisions/0002-windows-playback-adapter.md) — provisional Windows LibVLC playback adapter.

## Guiding principles
- Local music works offline and without a mandatory account.
- Playback reliability and performance come before decorative features.
- Share core behavior while using native platform capabilities where appropriate.
- Use official provider APIs/SDKs and respect licensing, subscription, and developer policies.
- Keep personal library data local unless the user explicitly enables sync.

## Current implementation

| Area | Current state |
|---|---|
| Platforms | Kotlin Multiplatform app targets Android and Windows desktop |
| Shared UI | Listen, Library, Search, Now Playing, Settings, selected-track mini player |
| Queue | Shared next/previous, shuffle, repeat rules, common unit tests |
| Android library | MediaStore audio scan, runtime permission request, content-URI tracks |
| Android playback | Media3 MediaSessionService + MediaController; basic local play/pause path |
| Windows library | Folder picker, recursive scan, Jaudiotagger metadata and duration |
| Windows playback | Provisional LibVLC/JNA play/pause adapter; requires separately installed 64-bit VLC |
| CI | Latest checked workflow passed Windows compilation/shared tests and Android debug APK packaging |

## Known gaps before a usable first release
Library persistence, incremental scanning, artwork, favourites, playlists, complete transport controls (seek/progress/next/previous), robust error states, Android physical-device validation, Windows physical playback validation, and installers are not finished. Online integrations are intentionally deferred until provider permissions and capabilities are verified.

## Responsible integrations
EchoX will not scrape protected services, bypass DRM, or extract protected audio streams. Search, metadata, playlist access, account linking, external playback, and in-app playback are separate capabilities. A provider will be integrated only to the extent its official rules permit.

## License
A project license has not yet been selected. Until one is added, do not assume that the code is available for reuse, redistribution, or modification.
