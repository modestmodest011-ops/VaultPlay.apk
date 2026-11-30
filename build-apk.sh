#!/usr/bin/env bash
set -euo pipefail

if [ ! -f debug.keystore ] && [ -f debug.keystore.base64 ]; then
  base64 -d debug.keystore.base64 > debug.keystore
fi

gradle :app:testDebugUnitTest --tests "com.example.AudioLibraryScannerTest" --tests "com.example.UrlPolicyTest" --tests "com.example.ExampleUnitTest"
gradle :app:assembleDebug

echo ""
echo "APK built successfully at:"
echo "  app/build/outputs/apk/debug/app-debug.apk"
