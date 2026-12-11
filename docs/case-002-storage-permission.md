# Case 002: the app declares a storage permission after the SDK was added

| | |
|---|---|
| Affected version | 1.0.0 |
| Resolved in | 1.0.1 |
| Kind | Integration question, no crash |

**This is a lab case.** The question is one an app team could ask after adding an SDK. The investigation is real and was done on this project's build output.

## The question

The app's own manifest declares no permissions. The built app declares `READ_EXTERNAL_STORAGE`. Where does it come from, and can it be removed?

## Investigation

The build merges the manifest of every library into the app's manifest, and writes a report that names the source of each entry: `app/build/outputs/logs/manifest-merger-release-report.txt`.

For version 1.0.0 the report says:

```
uses-permission#android.permission.READ_EXTERNAL_STORAGE
ADDED from [ai.luciq.library:luciq-bug:19.17.0]
MERGED from [ai.luciq.library:luciq-core:19.17.0]
```

The full list for 1.0.0, from the same report:

| Permission | Added by |
|---|---|
| `INTERNET`, `WAKE_LOCK`, `ACCESS_WIFI_STATE` | `luciq-core` |
| `ACCESS_NETWORK_STATE` | `luciq-apm`, `luciq-core` |
| `READ_EXTERNAL_STORAGE`, `FOREGROUND_SERVICE` | `luciq-bug`, `luciq-core` |
| `DETECT_SCREEN_CAPTURE` | `luciq-bug` |
| `<applicationId>.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | `androidx.core`, which the SDK depends on |

## Cause

Two modules of the Luciq SDK declare the permission in their own manifests, and manifest merging carries it into the app. Nothing in the app's code asks for it.

## Resolution

Luciq's [integration guide](https://docs.luciq.ai/android/set-up-luciq-for-android/integrate-luciq-on-android) says that `INTERNET` and `WAKE_LOCK` are required, that the other permissions can be removed with `tools:node="remove"`, and that the storage permission is only requested at launch when the screenshot invocation event is used. This app starts the SDK with the shake and floating button events, so the permission can go:

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <uses-permission
        android:name="android.permission.READ_EXTERNAL_STORAGE"
        tools:node="remove" />
```

## Verification

| Check | Result |
|---|---|
| Merged manifest of the 1.0.1 release build | 7 permissions, `READ_EXTERNAL_STORAGE` is not among them |
| Merger report for 1.0.1 | `REJECTED from [ai.luciq.library:luciq-bug:19.17.0]` and `REJECTED from [ai.luciq.library:luciq-core:19.17.0]` |
| SDK behaviour at run time without the permission | Not verified: no device and no app token |
