# Building EchoX

## Requirements
- JDK 17
- Android SDK with Android API 36 for Android builds
- Windows 10 or later for the Windows desktop app
- For Windows local playback: matching **64-bit VLC 3.x desktop** installation (not required just to compile the desktop app)

The checked-in Gradle wrapper downloads and uses the pinned Gradle 9.6.1 distribution.

## Build

Windows PowerShell:

```powershell
.\gradlew.bat :desktopApp:run
.\gradlew.bat :desktopApp:packageMsi
.\gradlew.bat :androidApp:assembleDebug
```

macOS or Linux:

```shell
./gradlew :desktopApp:run
./gradlew :androidApp:assembleDebug
```

The Android debug APK is written to `androidApp/build/outputs/apk/debug/`.

## Windows playback setup

The current Windows adapter loads LibVLC dynamically; EchoX does not bundle VLC. Install the 64-bit VLC 3.x desktop application. If it is installed in a non-standard folder, set `VLC_HOME` to the directory containing `libvlc.dll` and the `plugins` directory before launching EchoX.

PowerShell example:

```powershell
$env:VLC_HOME = "C:\Program Files\VideoLAN\VLC"
.\gradlew.bat :desktopApp:run
```

The adapter currently supports local-file play/pause only. Seeking, progress display, media keys, installer bundling, and physical Windows playback validation are still open work.

## Android playback and permissions

On first library scan, EchoX requests audio-library permission. Grant it to allow the MediaStore scan to list local audio. Select a track, then use the mini-player play/pause action. The current build is an early implementation; validate background playback, audio focus, notifications, and Android Go memory use on a physical device before treating it as release-ready.

## Verification

GitHub Actions runs:
- Windows desktop Kotlin compilation and shared JVM unit tests.
- Android debug APK assembly and artifact upload.

A successful CI build verifies compilation and the tests in the workflow; it does not prove physical audio playback, device permissions, installer behavior, or performance. Check the latest [GitHub Actions run](https://github.com/sujithdesireddy/ECHO-X/actions) before relying on a build.
