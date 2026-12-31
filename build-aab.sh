#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
export JAVA_HOME="${JAVA_HOME:-$HOME/toolchains/jdk-17}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/toolchains/android-sdk}"
export ANDROID_NDK_HOME="${ANDROID_NDK_HOME:-$ANDROID_HOME/ndk/28.2.13676358}"
export PATH="$HOME/.cargo/bin:$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"

SKIP_NATIVE="${SKIP_NATIVE:-0}"

if [ "$SKIP_NATIVE" != "1" ]; then
  echo "[1/3] Cross-compiling native Android libraries (API 30 / Android 11+)..."
  (
    cd "$ROOT_DIR/engine"
    cargo ndk \
      -t arm64-v8a \
      -t armeabi-v7a \
      -t x86_64 \
      -P 30 \
      -o "$ROOT_DIR/android/app/src/main/jniLibs" \
      build --release -p khiankrub-ffi --lib
  )
else
  echo "[1/3] Skipping native Rust rebuild (SKIP_NATIVE=1); checking existing jniLibs..."
  for abi in arm64-v8a armeabi-v7a x86_64; do
    test -f "$ROOT_DIR/android/app/src/main/jniLibs/$abi/libkhiankrub_ffi.so"
  done
fi

echo "[2/3] Building signed Google Play App Bundle (.aab)..."
(
  cd "$ROOT_DIR/android"
  ./gradlew bundleRelease --console=plain
)

echo "[3/3] Staging and verifying .aab bundle..."
mkdir -p "$ROOT_DIR/dist"
AAB_SRC="$ROOT_DIR/android/app/build/outputs/bundle/release/app-release.aab"
AAB_OUT="$ROOT_DIR/dist/KhianKrub-0.21.1-v28-playstore.aab"
cp -f "$AAB_SRC" "${AAB_OUT}.tmp"
sync "${AAB_OUT}.tmp"
mv -f "${AAB_OUT}.tmp" "$AAB_OUT"

echo "=== Verifying AAB signature (jarsigner) ==="
JARSIGNER_OUT="$("$JAVA_HOME/bin/jarsigner" -verify -certs "$AAB_OUT")"
echo "$JARSIGNER_OUT"
echo "$JARSIGNER_OUT" | grep -q "jar verified."
KEY_DN="$("$JAVA_HOME/bin/keytool" -printcert -jarfile "$AAB_OUT" | grep -E "Owner:|Valid from:|SHA256:")"
echo "$KEY_DN"
if echo "$KEY_DN" | grep -q "Android Debug"; then
  echo "ERROR: AAB is signed with Android Debug certificate!" >&2
  exit 1
fi

echo "=== AAB SHA-256 ==="
sha256sum "$AAB_OUT"
ls -lh "$AAB_OUT"
