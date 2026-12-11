#!/usr/bin/env bash
# Replays the three taps from the report on the JVM: once with the compiled cart classes as they
# are, once after R8 has shrunk and renamed them, then decodes the second stack trace.
# Needs JAVA_HOME, ANDROID_HOME, and a finished `gradle :app:compileReleaseKotlin`.
# ponytail: written for Git Bash on Windows; on Linux or macOS use ':' as the class path
# separator and drop the '.bat' suffix.
set -euo pipefail

here=$(cd "$(dirname "$0")" && pwd -W)
root=$(cd "$here/../.." && pwd -W)
classes="$root/app/build/intermediates/built_in_kotlinc/release/compileReleaseKotlin/classes"
stdlib=$(find "$HOME/.gradle/caches/modules-2" -name 'kotlin-stdlib-2.2.10.jar' | head -1 | xargs cygpath -m)
tools="$ANDROID_HOME/cmdline-tools/latest/bin"
out="$root/build/case-001"
jdk="$JAVA_HOME/bin"

rm -rf "$out" && mkdir -p "$out/harness"
"$jdk/javac" -cp "$classes" -d "$out/harness" "$here/Repro.java"
"$jdk/jar" --create --file "$out/plain.jar" \
  -C "$classes" io/github/yahiasherif002/sdklab/Cart.class \
  -C "$classes" io/github/yahiasherif002/sdklab/Item.class \
  -C "$out/harness" Repro.class

"$jdk/java" -cp "$out/plain.jar;$stdlib" Repro > "$out/trace-plain.txt" 2>&1 || true

"$tools/r8.bat" --classfile --release --output "$out/minified.jar" \
  --pg-conf "$here/rules.pro" --pg-map-output "$out/mapping.txt" \
  --lib "$JAVA_HOME" "$out/plain.jar" "$stdlib"

"$jdk/java" -cp "$out/minified.jar" Repro > "$out/trace-minified.txt" 2>&1 || true
"$tools/retrace.bat" "$out/mapping.txt" "$out/trace-minified.txt" > "$out/trace-decoded.txt"

for name in plain minified decoded; do
  echo "--- trace-$name.txt"
  cat "$out/trace-$name.txt"
done
