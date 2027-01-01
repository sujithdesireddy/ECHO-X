# Windows Playback Backend Evaluation

**Status:** evaluation only — no Windows playback engine has been selected.

EchoX needs a Windows audio backend that is reliable, redistributable, lightweight enough for modest PCs, and compatible with the project's format goals. The UI and local-file scanner must not depend directly on a specific engine.

## Candidates

| Option | Strengths | Trade-offs |
|---|---|---|
| Windows Media Foundation | Native Windows stack; Microsoft recommends it for new Windows multimedia development where it meets requirements. Simple file playback can use MediaPlayer/Media Session. | Native COM APIs; Microsoft does not provide a managed API. A Kotlin/JVM integration needs a carefully maintained JNI/JNA/FFM bridge. Format support must be tested against actual Windows installations. |
| libVLC through vlcj | Broad format and protocol support inherited from VLC; mature playback features. | vlcj is GPLv3. The current vlcj 5 development line requires VLC 4, which is still not a stable release; the stable 4.x line uses VLC 3. Distribution and license implications need an explicit decision. |
| JavaFX Media | Straightforward JVM API and native media pipeline; simple to integrate with a Kotlin/JVM desktop target. | Documented audio formats are MP3, AAC in MP4/M4A, PCM WAV, and PCM AIFF. FLAC and Ogg are not in the documented set, so it does not meet EchoX's broad-format goal by itself. |

## Current recommendation

Do not lock the product to a backend based only on a compile-time prototype.

1. Keep the shared `PlaybackEngine` boundary independent from the desktop implementation.
2. Build small proof-of-concepts for Windows Media Foundation and JavaFX Media.
3. Measure startup time, idle memory, playback stability, seeking, end-of-track behavior, supported codecs, installer size, and behavior on Windows 10.
4. Revisit libVLC only if its codec breadth is essential and the project explicitly accepts the GPLv3/commercial licensing implications and native VLC deployment requirements.

The first Windows implementation should prioritize common local formats and graceful unsupported-format errors. Do not claim gapless, bit-perfect, ReplayGain, or exclusive-mode output until those behaviors are measured.

## References

- Microsoft, [About Media Foundation](https://learn.microsoft.com/en-us/windows/desktop/medfound/about-the-media-foundation-sdk)
- vlcj, [project documentation and licensing](https://github.com/caprica/vlcj)
- Oracle, [JavaFX Media supported media types](https://docs.oracle.com/en/java/java-components/javafx/26/docs/javafx.media/javafx/scene/media/package-summary.html)
- OpenJFX, [release and platform information](https://openjfx.io/openjfx-docs/)
