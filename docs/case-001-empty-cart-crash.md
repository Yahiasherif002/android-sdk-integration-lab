# Case 001: the app closes when the last cart item is removed

| | |
|---|---|
| Affected version | 1.0.0, minified release build |
| Fixed in | 1.0.1 |
| Kind | Crash, `java.lang.ArithmeticException` |

**This is a lab case.** The bug was planted in version 1.0.0 on purpose. The investigation is real: every trace below was produced by running the code, and `docs/case-001/repro.sh` produces them again.

**No Android device was available.** The crash was reproduced on the JVM with the app's own compiled cart classes, not on a phone. There are no device logs in this case, and nothing below was observed on a device.

## The report

A user says the app closes when they remove the last item from the cart. In this lab, the stack trace attached to the report is the one from the shrunk JVM run described below. It names neither the cart nor a source file:

```
Exception in thread "main" java.lang.ArithmeticException: / by zero
	at Repro.main(SourceFile:11)
```

## Reproduction

1. Open version 1.0.0. The cart has three items.
2. Tap **Remove last item** three times.
3. On the third tap the cart is empty and the screen asks it for the average price.

`repro.sh` replays the same three calls on the JVM through a small harness, `Repro.java`. It runs them twice: once with the compiled classes as they are, and once after R8 has shrunk and renamed them with the rules the app uses for stack traces.

Unshrunk run (`v1.0.0-plain.txt`):

```
tap 1: items=2 average=2850
tap 2: items=1 average=4500
Exception in thread "main" java.lang.ArithmeticException: / by zero
	at io.github.yahiasherif002.sdklab.Cart.averagePriceCents(Cart.kt:16)
	at Repro.main(Repro.java:10)
```

Shrunk run (`v1.0.0-minified.txt`):

```
tap 1: items=2 average=2850
tap 2: items=1 average=4500
Exception in thread "main" java.lang.ArithmeticException: / by zero
	at Repro.main(SourceFile:11)
```

The shrunk trace has lost three things: the `Cart` frame, the file name, and the real line number. Line 11 is not a line of `Repro.java`; it is a position R8 assigned.

## Decoding the trace

R8 writes a mapping file next to every shrunk build. The `retrace` tool from the Android command-line tools reads it and restores the trace:

```sh
retrace build/case-001/mapping.txt build/case-001/trace-minified.txt
```

Result (`v1.0.0-decoded.txt`):

```
Exception in thread "main" java.lang.ArithmeticException: / by zero
	at io.github.yahiasherif002.sdklab.Cart.averagePriceCents(Cart.kt:16)
	at Repro.main(Repro.java:10)
```

The mapping file (`v1.0.0-mapping.txt`) shows why the frame was missing. R8 moved the body of `averagePriceCents` into its only caller and deleted the class:

```
Repro -> Repro:
    11:11:int io.github.yahiasherif002.sdklab.Cart.averagePriceCents():16:16 -> main
    11:11:void main(java.lang.String[]):10 -> main
io.github.yahiasherif002.sdklab.Cart -> R8$$REMOVED$$CLASS$$0:
```

Two things matter when doing this for a real build:

- The mapping file has to come from the exact build that crashed. Each release build overwrites `app/build/outputs/mapping/release/mapping.txt`, and the file carries its own identifier in the `pg_map_id` line.
- A crash reporting service can only do this step for you if it has that file. Luciq's guide lists the ways to upload it: [Deobfuscation for Android](https://docs.luciq.ai/android/set-up-luciq-for-android/set-up-crash-reporting/deobfuscation-for-android).

## The same code in the Android release build

Read from the mapping file of the 1.0.0 release package. This was not observed on a device.

R8 did the same thing to the app. `Cart` no longer exists as a class; its methods are inside the screen's `render` method, which is renamed to `a`:

```
io.github.yahiasherif002.sdklab.MainActivity -> io.github.yahiasherif002.sdklab.MainActivity:
    98:102:int io.github.yahiasherif002.sdklab.Cart.averagePriceCents():16:16 -> a
    98:102:void render():32 -> a
```

The click handler went further. R8 merged it into a generated class that it lists under the name of an SDK class:

```
ai.luciq.bug.view.LuciqThanksActivity$$ExternalSyntheticLambda1 -> nu:
    132:135:void io.github.yahiasherif002.sdklab.Cart.removeLast():13:13 -> onClick
    132:135:void io.github.yahiasherif002.sdklab.MainActivity.onCreate$lambda$0(io.github.yahiasherif002.sdklab.MainActivity,android.view.View):21 -> onClick
```

So a raw trace from the release package would show a frame in a class called `nu`. The mapping file lists `nu` under the name of an SDK class, although the code in that frame is the app's own. Without decoding the whole trace, this crash could be mistaken for a fault in the SDK.

## Root cause

`Cart.kt`, line 16, in version 1.0.0:

```kotlin
fun averagePriceCents(): Int = totalCents / items.size
```

This is integer division. Once the last item is removed, `items.size` is 0 and the division throws `ArithmeticException`. The screen redraws after every removal and asks for the average each time, so the third tap always crashes.

## Fix

Version 1.0.1. An empty cart has no average, and the screen says so instead of dividing:

```kotlin
fun averagePriceCents(): Int? = if (items.isEmpty()) null else totalCents / items.size
```

```kotlin
cart.averagePriceCents()?.let(::money) ?: getString(R.string.no_average)
```

## Verification

| Check | Result |
|---|---|
| New unit test `emptyCartHasNoAverage` | Passes; 3 of 3 unit tests pass |
| `repro.sh` on 1.0.1, shrunk run (`v1.0.1-minified.txt`) | `tap 3: items=0 average=null`, no exception |
| Minified release build of 1.0.1 | Builds |
| The screen on a device after the third tap | Not verified, no device |

## What goes to engineering

- Steps: three taps on **Remove last item** from a fresh start, version 1.0.0.
- Decoded trace: `ArithmeticException` at `Cart.averagePriceCents(Cart.kt:16)`.
- Cause: division by the item count with no check for an empty cart.
- Scope: every user who empties the cart.
- Not a fault of the Luciq SDK, although the raw release trace can make it look like one.
