# Third-party notices

## jaudiotagger 3.0.1

- Used by the Windows desktop application to read audio-file metadata.
- Maven coordinate: `net.jthink:jaudiotagger:3.0.1`
- License: GNU Lesser General Public License, version 2.1 or later (LGPL-2.1-or-later).
- Project: https://www.jthink.net/jaudiotagger/
- Maven Central: https://central.sonatype.com/artifact/net.jthink/jaudiotagger

EchoX uses the published library without modifying it. Review the upstream license and include the required license text and notices with any distributed build. This notice is not legal advice.

## JNA 5.19.1

- Used by the Windows desktop adapter to call the LibVLC C API.
- Maven coordinate: `net.java.dev.jna:jna:5.19.1`
- License: Apache-2.0 or LGPL-2.1-or-later; EchoX uses the Apache-2.0 option.
- Project: https://github.com/java-native-access/jna

## LibVLC

- The Windows playback adapter dynamically loads the LibVLC library from a separately installed 64-bit VLC desktop installation.
- LibVLC is licensed under LGPL-2.1.
- Project: https://www.videolan.org/vlc/libvlc.html
- EchoX does not currently redistribute LibVLC or the VLC plugin directory. Bundling them in a future installer requires a separate license, notice, and packaging review.
