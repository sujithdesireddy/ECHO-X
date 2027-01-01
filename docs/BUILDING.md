# Building EchoX

## Requirements
- JDK 17
- Gradle 9.6.1
- Android SDK with Android API 37 for Android builds
- Windows 10 or later for the Windows desktop app

## Build
Run from the repository root:

```shell
gradle :desktopApp:run
gradle :desktopApp:packageMsi
gradle :androidApp:assembleDebug
```

The Android debug APK is written to `androidApp/build/outputs/apk/debug/`.

## Gradle wrapper
The project is being bootstrapped through GitHub first. The Gradle wrapper JAR is a binary artifact and is not replaced with a placeholder. Until verified wrapper files are committed, use a local Gradle 9.6.1 installation or the GitHub Actions setup-gradle step.

## Verification
GitHub Actions runs the Windows desktop compile and Android debug build on pushes and pull requests. A commit is not proof of a successful build; check the workflow result.
