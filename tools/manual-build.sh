#!/usr/bin/env bash
# بناء يدوي بدون Gradle: aapt2 -> javac -> d8 -> zipalign -> apksigner
set -euo pipefail
PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"; cd "$PROJECT_DIR"
if ! command -v javac >/dev/null; then export JAVA_HOME="$HOME/tools/jdk-17.0.21.1+2"; export PATH="$JAVA_HOME/bin:$PATH"; fi
ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/sdk}"
BUILD_TOOLS="$ANDROID_HOME/build-tools/35.0.0"
PLATFORM_JAR="$ANDROID_HOME/platforms/android-35/android.jar"
VERSION_CODE="${VERSION_CODE:-1}"; VERSION_NAME="${VERSION_NAME:-0.1.0}"
BUILD_DIR="$PROJECT_DIR/build/manual"
rm -rf "$BUILD_DIR"; mkdir -p "$BUILD_DIR/gen" "$BUILD_DIR/classes" "$BUILD_DIR/dex"
"$BUILD_TOOLS/aapt2" compile --dir app/src/main/res -o "$BUILD_DIR/compiled.zip"
"$BUILD_TOOLS/aapt2" link -o "$BUILD_DIR/app.unaligned.apk" \
  --manifest app/src/main/AndroidManifest.xml -I "$PLATFORM_JAR" \
  --java "$BUILD_DIR/gen" --min-sdk-version 29 --target-sdk-version 35 \
  --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" --auto-add-overlay \
  "$BUILD_DIR/compiled.zip"
find app/src/main/java "$BUILD_DIR/gen" -name '*.java' > "$BUILD_DIR/sources.txt"
javac -encoding UTF-8 -source 17 -target 17 -cp "$PLATFORM_JAR" -d "$BUILD_DIR/classes" @"$BUILD_DIR/sources.txt"
"$BUILD_TOOLS/d8" --lib "$PLATFORM_JAR" --min-api 29 --output "$BUILD_DIR/dex" $(find "$BUILD_DIR/classes" -name '*.class')
cd "$BUILD_DIR" && zip -q app.unaligned.apk -j dex/classes.dex && cd "$PROJECT_DIR"
"$BUILD_TOOLS/zipalign" -f 4 "$BUILD_DIR/app.unaligned.apk" "$BUILD_DIR/app.aligned.apk"
KEYSTORE="$PROJECT_DIR/.debug.keystore"
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -keystore "$KEYSTORE" -storepass android -keypass android \
    -alias khatwadebug -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Khatwa Debug,O=Abdulrhman" >/dev/null 2>&1
fi
"$BUILD_TOOLS/apksigner" sign --ks "$KEYSTORE" --ks-pass pass:android \
  --key-pass pass:android --out "$PROJECT_DIR/Khatwa-$VERSION_NAME-debug.apk" "$BUILD_DIR/app.aligned.apk"
"$BUILD_TOOLS/apksigner" verify --verbose "$PROJECT_DIR/Khatwa-$VERSION_NAME-debug.apk"
ls -lh "$PROJECT_DIR/Khatwa-$VERSION_NAME-debug.apk"
sha256sum "$PROJECT_DIR/Khatwa-$VERSION_NAME-debug.apk"
