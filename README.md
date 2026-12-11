# Android SDK Integration Lab

A small Android app in Kotlin, built to practise two things a mobile SDK support engineer does every day: adding a third-party SDK to an app, and working a crash from the customer's report to its root cause.

The SDK is [Luciq](https://www.luciq.ai) (formerly Instabug), version 19.17.0.

## What is here

| Part | State |
|---|---|
| App: one screen with a small cart, written with platform views | Builds as a debug package and as a minified release package |
| Unit tests for the cart logic | 2 tests pass |
| Luciq SDK: Gradle dependency and startup code in `LabApp` | Compiles and is packaged. The startup code runs only when an app token is set |
| Reports arriving on a Luciq dashboard | Not verified. This needs an app token, and none was available |
| Case 001: a crash in the release build, worked as a support case | Not written yet. It needs a run on a real device |

## What the SDK adds to the app

Measured on this project with Android Gradle plugin 9.5.3 and R8 9.5.29.

**Permissions.** The app's own manifest declares none. The merged manifest has eight:

| Permission | Added by |
|---|---|
| `INTERNET`, `WAKE_LOCK`, `ACCESS_WIFI_STATE` | `luciq-core` |
| `ACCESS_NETWORK_STATE` | `luciq-apm`, `luciq-core` |
| `READ_EXTERNAL_STORAGE`, `FOREGROUND_SERVICE` | `luciq-bug`, `luciq-core` |
| `DETECT_SCREEN_CAPTURE` | `luciq-bug` |
| `<applicationId>.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | `androidx.core`, which the SDK depends on |

The source of each line is `app/build/outputs/logs/manifest-merger-release-report.txt`, which the build writes.

**Components.** The app declares one activity. The merged manifest of the debug build has 14 activities, 4 content providers, 2 services, and 1 receiver. One of the providers is `ai.luciq.library.internal.contentprovider.LuciqContentProvider`. Android creates content providers when the process starts, before `Application.onCreate`.

**Package size.** Debug package: 9.8 MB. Minified release package: 4.5 MB. The same app without the SDK has not been measured yet.

**Build output.** Without the Android NDK installed, the build prints `Unable to strip the following libraries, packaging them as they are: libluciq-native.so` and carries on. The release build writes a 28 MB `mapping.txt`, which is needed to read stack traces from that build.

## Build and run

Requirements: JDK 17 or newer, and an Android SDK with platform 36 and build tools 36.0.0.

Create `local.properties` in the project root:

```properties
sdk.dir=C\:\\path\\to\\android-sdk
luciq.token=
```

Leave `luciq.token` empty to run the app with the SDK switched off, or set it to the app token from the Luciq dashboard (Settings, then SDK Integration). The file is ignored by Git.

```sh
gradle :app:testDebugUnitTest
gradle :app:assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

The two Gradle commands were run with a local Gradle 9.6.1. The install step has not been run yet, because no device was connected. The repository also carries the Gradle wrapper (`./gradlew`), which downloads the same Gradle version on first use; the wrapper itself has not been run here.

## Layout

```
app/src/main/kotlin/.../Cart.kt          cart logic
app/src/main/kotlin/.../MainActivity.kt  the one screen
app/src/main/kotlin/.../LabApp.kt        starts the Luciq SDK when a token is set
app/src/test/kotlin/.../CartTest.kt      unit tests
app/proguard-rules.pro                   keeps line numbers in release stack traces
```
