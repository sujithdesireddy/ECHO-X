# Building EchoX

## Requirements
- JDK 17
- Android SDK with Android API 37 for Android builds
- Windows 10 or later for the Windows desktop app

The checked-in Gradle wrapper downloads and uses the pinned Gradle 9.6.1 distribution.

## Build

Windows PowerShell:

```powershell
.\\gradlew.bat :desktopApp:run
.\\gradlew.bat :desktopApp:packageMsi
.\\gradlew.bat :androidApp:assembleDebug
```

macOS or Linux:

```shell
./gradlew :desktopApp:run
./gradlew :androidApp:assembleDebug
```

The Android debug APK is written to `androidApp/build/outputs/apk/debug/`.

## Verification

GitHub Actions runs the Windows desktop compile and Android debug build on pushes and pull requests. A commit is not proof of a successful build; check the workflow result.
