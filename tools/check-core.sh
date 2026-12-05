#!/usr/bin/env sh
set -eu
ROOT="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
OUT="${TMPDIR:-/tmp}/nexo-rural-core-checks"
rm -rf "$OUT"
mkdir -p "$OUT"
find "$ROOT/core/src/main/java/com/nexorural" \
  \( -path '*/NexoRuralGame.java' -o -path '*/save/SaveService.java' \) -prune -o \
  -name '*.java' -print > "$OUT/sources.txt"
javac -Xlint:all -d "$OUT/classes" @"$OUT/sources.txt" "$ROOT/tools/CoreChecks.java"
java -cp "$OUT/classes" CoreChecks
