# Contributing to EchoX

Thanks for your interest in EchoX! The project is in its early foundation stage. Small, focused, well-explained contributions are especially useful.

## Before starting

1. Read [README.md](README.md), [PROJECT_BRIEF.md](PROJECT_BRIEF.md), and [ARCHITECTURE.md](ARCHITECTURE.md).
2. Check the [roadmap](ROADMAP.md) and existing issues to avoid duplicate work.
3. For a substantial change, open an issue first to discuss the approach.
4. Do not begin platform-specific implementation until its boundary and target are clear.

## Contribution principles

- Keep local playback independent from online providers.
- Keep Android and Windows APIs out of common domain code.
- Prefer small vertical slices over broad unfinished scaffolding.
- Include tests for behavior changes where practical.
- Keep UI accessible for touch, keyboard, and mouse.
- Measure performance before adding complexity.
- Use official provider APIs/SDKs and respect their terms.
- Never commit API keys, tokens, signing keys, personal music files, or local machine configuration.

## Changes and pull requests

- Use clear commit messages, for example: `feat(player): add queue repeat mode`.
- Keep pull requests focused and explain the motivation, implementation, and verification performed.
- Include screenshots or recordings for visible UI changes when useful.
- State clearly if a change has not been built or tested.
- Update relevant documentation when architecture, setup, or behavior changes.

## Current project status

The repository currently contains planning and architecture documentation. Build instructions will be added after the Kotlin Multiplatform starter project is generated and verified.
