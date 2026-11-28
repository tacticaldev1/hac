#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
SRC="$ROOT/src/main/java"
TEST_DIR="$(cd "$(dirname "$0")" && pwd)"
OUT="$(mktemp -d)"
trap 'rm -rf "$OUT"' EXIT
javac -d "$OUT" \
  "$SRC/dev/nova/client/setting/Setting.java" \
  "$SRC/dev/nova/client/setting/NumberSetting.java" \
  "$SRC/dev/nova/client/setting/BooleanSetting.java" \
  "$TEST_DIR/SettingSmokeTest.java"
java -cp "$OUT" SettingSmokeTest
