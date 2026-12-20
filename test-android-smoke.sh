#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
result=$(timeout 300 adb shell am instrument -w -r mx.redcerebro.jarvis.test/mx.redcerebro.jarvis.NexusSmokeRunner)
printf '%s\n' "$result"
grep -q 'NEXUS_SMOKE_OK' <<< "$result"
grep -q 'INSTRUMENTATION_CODE: -1' <<< "$result"
