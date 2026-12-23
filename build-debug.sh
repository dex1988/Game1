#!/usr/bin/env sh
set -eu
if [ -x ./gradlew ]; then
  ./gradlew :app:assembleDebug
elif command -v gradle >/dev/null 2>&1; then
  gradle :app:assembleDebug
else
  echo "Gradle is required. Install Gradle or add the Gradle wrapper, then run this script again." >&2
  exit 1
fi
printf '\nAPK: app/build/outputs/apk/debug/app-debug.apk\n'
