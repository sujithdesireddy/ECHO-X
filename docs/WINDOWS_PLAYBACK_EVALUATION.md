# Windows Playback Backend Evaluation

**Status:** provisional implementation selected — the Windows adapter calls the LibVLC C API directly through JNA. Physical playback and installer packaging are still unverified.

EchoX needs a Windows audio backend that is reliable, redistributable, lightweight enough for modest PCs, and compatible with the project's format goals. The UI and local-file scanner must not depend directly on a specific engine.

## Candidates

| Option | Strengths | Trade-offs |
|---|---|---|
| Windows Media Foundation | Native Windows stack; Microsoft recommends it for new Windows multimedia development where it meets requirements. Simple file playback can use MediaPlayer/Media Session. | Native COM APIs; Microsoft does not provide a managed API. A Kotlin/JVM integration needs a carefully maintained JNI/JNA/FFM bridge. Format support must be tested against actual Windows installations. |
| libVLC through vlcj | Broad format and protocol support inherited from VLC; mature playback features. | vlcj is GPLv3. The current vlcj 5 development line requires VLC 4, which is still not a stable release; the stable 4.x line uses VLC 3. Distribution and license implications need an explicit decision. |
| JavaFX Media | Straightforward JVM API and native media pipeline; simple to integrate with a Kotlin/JVM desktop target. | Documented audio formats are MP3, AAC in MP4/M4A, PCM WAV, and PCM AIFF. FLAC and Ogg are not in the documented set, so it does not meet EchoX's broad-format goal by itself. |

## Current decision

EchoX uses a small direct JNA binding to the LibVLC C API for the first Windows playback adapter. This deliberately avoids the GPLv3 vlcj Java wrapper while using the LGPL-2.1 LibVLC native library. The current adapter discovers a separately installed 64-bit VLC desktop application and plays local files; it does not bundle VLC or its plugins yet.

This is a provisional engineering choice, not a release-ready distribution decision. Before shipping, verify playback on Windows 10, supported codecs, seek behavior, error handling, native-library discovery, installer footprint, and LGPL obligations if LibVLC is bundled.

1. Keep the shared UI and track model independent from LibVLC.
2. Test common formats and unsupported-format errors on real Windows hardware.
3. Measure startup time, idle memory, playback stability, seeking, end-of-track behavior, and installer size.
4. Revisit Windows Media Foundation if the external VLC installation requirement is unacceptable or a smaller native runtime is preferable.

Do not claim gapless, bit-perfect, ReplayGain, or exclusive-mode output until those behaviors are measured.

## References

- Microsoft, [About Media Foundation](https://learn.microsoft.com/en-us/windows/desktop/medfound/about-the-media-foundation-sdk)
- vlcj, [project documentation and licensing](https://github.com/caprica/vlcj)
- Oracle, [JavaFX Media supported media types](https://docs.oracle.com/en/java/java-components/javafx/26/docs/javafx.media/javafx/scene/media/package-summary.html)
- OpenJFX, [release and platform information](https://openjfx.io/openjfx-docs/)
