# ADR 0002: Provisional Windows playback adapter

- **Status:** Accepted provisionally; physical-device validation required
- **Date:** 2027-01-01

## Context

EchoX needs a Windows audio engine with broad local-file format support. The desktop app is Kotlin/JVM. Windows Media Foundation is native and recommended by Microsoft for new Windows multimedia development where it meets requirements, but it exposes COM/native APIs and has no Microsoft-provided managed API. The Java binding would require a native interop layer.

The vlcj wrapper provides a convenient Java integration with VLC, but vlcj is GPLv3. Its current 5.x development line also requires VLC 4, while the stable 4.x line targets VLC 3. We do not want to introduce that wrapper's licensing and stability constraints without an explicit project-level decision.

## Decision

Use a small, isolated JNA binding to the **LibVLC C API** as the first Windows playback adapter. JNA is used under its Apache-2.0 option. LibVLC is LGPL-2.1. Do not depend on the vlcj wrapper.

The first implementation:
- loads LibVLC from a separately installed 64-bit VLC desktop installation;
- creates an audio-only LibVLC instance;
- plays local file paths discovered by the Windows library scanner;
- exposes play/pause toggling for the selected track;
- keeps the shared UI and track model independent from native VLC types.

## Consequences

- Development playback currently requires a matching 64-bit VLC installation or `VLC_HOME` pointing to its installation directory.
- The repository does not yet bundle `libvlc.dll` or the VLC plugins folder.
- A distributable installer must include a separate review of LGPL obligations, notices, plugin licenses, architecture matching, and native dependency loading.
- Physical Windows 10 playback tests are required before calling the backend production-ready.
- Gapless playback, bit-perfect output, ReplayGain, equalizer/DSP, exclusive mode, and advanced device routing are not claimed.
- Revisit Windows Media Foundation if the external VLC installation requirement is unacceptable or if a smaller native runtime is preferred.

## Validation required

1. Test MP3, FLAC, WAV, M4A/AAC, Ogg/Opus, and WMA files on Windows 10.
2. Verify pause/resume, next-file replacement, end-of-track behavior, and seek support.
3. Measure startup time, idle memory, and resource cleanup.
4. Verify behavior when VLC is missing, mismatched (32-bit vs 64-bit), or has missing plugins.
5. Review installer packaging and third-party license notices before release.

## References

- [LibVLC](https://www.videolan.org/vlc/libvlc.html)
- [JNA](https://github.com/java-native-access/jna)
- [vlcj licensing and platform notes](https://github.com/caprica/vlcj)
- [Microsoft Media Foundation](https://learn.microsoft.com/en-us/windows/desktop/medfound/about-the-media-foundation-sdk)
