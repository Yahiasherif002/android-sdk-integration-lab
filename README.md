# Android SDK Integration Lab

A small Android app in Kotlin, built to practise two things a mobile SDK support engineer does every day: adding a third-party SDK to an app, and working a problem from the report to its root cause.

The SDK is [Luciq](https://www.luciq.ai) (formerly Instabug), version 19.17.0.

## Cases

| Case | What it covers |
|---|---|
| [001: the app closes when the last cart item is removed](docs/case-001-empty-cart-crash.md) | Reproduction, a shrunk stack trace that hides the faulty class, decoding it with the R8 mapping file, root cause, fix, and test |
| [002: the app declares a storage permission after the SDK was added](docs/case-002-storage-permission.md) | Tracing a permission to the SDK module that adds it through the manifest merger report, and removing it |

Both are lab cases: the crash was planted, and the permission question is one I asked myself. The investigations are real, and every trace and report line in them came from running the build.

## What is verified and what is not

| Part | State |
|---|---|
| Debug build and minified release build | Both build |
| Unit tests for the cart logic | 3 tests pass |
| Case 001 crash, before and after the fix | Reproduced on the JVM with the app's compiled cart classes; `docs/case-001/repro.sh` runs it again |
| Luciq SDK: Gradle dependency and startup code in `LabApp` | Compiles and is packaged. The startup code runs only when an app token is set |
| The app on a phone or emulator | Not run. No device was available, so there are no device logs here |
| Reports arriving on a Luciq dashboard | Not verified. This needs an app token, and none was available |

## What the SDK adds to the app

Measured on this project with Android Gradle plugin 9.5.3 and R8 9.5.29.

**Permissions.** The app's own manifest asks for none. With the SDK, the merged manifest of version 1.0.0 had eight; case 002 lists them with the module that adds each, and removes one.

**Components.** The app declares one activity. The merged manifest of the debug build has 14 activities, 4 content providers, 2 services, and 1 receiver. One of the providers is `ai.luciq.library.internal.contentprovider.LuciqContentProvider`. Android creates content providers when the process starts, before `Application.onCreate`.

**Package size.** Debug package: 9.8 MB. Minified release package: 4.5 MB. The same app without the SDK has not been measured.

**Build output.** Without the Android NDK installed, the build prints `Unable to strip the following libraries, packaging them as they are: libluciq-native.so` and carries on. The release build writes a 28 MB `mapping.txt`, which is needed to read stack traces from that build.

## Build and run

Requirements: JDK 17 or newer, and an Android SDK with platform 36 and build tools 36.0.0.

Create `local.properties` in the project root:

```properties
sdk.dir=C\:\\path\\to\\android-sdk
luciq.token=
```

Leave `luciq.token` empty to build the app with the SDK switched off, or set it to the app token from the Luciq dashboard (Settings, then SDK Integration). The file is ignored by Git.

```sh
gradle :app:testDebugUnitTest
gradle :app:assembleRelease
bash docs/case-001/repro.sh
```

These three commands were run with a local Gradle 9.6.1 on Windows, in Git Bash. `repro.sh` needs `JAVA_HOME` and `ANDROID_HOME`, and a finished release build. The repository also carries the Gradle wrapper (`./gradlew`), which downloads the same Gradle version on first use; the wrapper itself has not been run here.

## Layout

```
app/src/main/kotlin/.../Cart.kt          cart logic
app/src/main/kotlin/.../MainActivity.kt  the one screen
app/src/main/kotlin/.../LabApp.kt        starts the Luciq SDK when a token is set
app/src/test/kotlin/.../CartTest.kt      unit tests
app/proguard-rules.pro                   keeps line numbers in release stack traces
docs/case-001-empty-cart-crash.md        case 001
docs/case-001/                           harness, script, and the traces it produced
docs/case-002-storage-permission.md      case 002
```
