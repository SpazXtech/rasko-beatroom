#!/bin/bash
set -eu
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Set Android SDK root}" "${JAVA_HOME:?Set JDK root}"
export PATH="$JAVA_HOME/bin:$PATH"
bt="$ANDROID_HOME/build-tools/${BUILD_TOOLS:-36.0.0}"
platform="$ANDROID_HOME/platforms/android-${PLATFORM:-36}/android.jar"
mkdir -p build/classes build/dex
src=app/src/main
javac -source 8 -target 8 -classpath "$platform" -d build/classes "$src/java/studio/rasko/beatroom/Main.java"
jar cf build/classes.jar -C build/classes .
"$bt/d8" --lib "$platform" --min-api 26 --output build/dex build/classes.jar
"$bt/aapt" package -f -M "$src/AndroidManifest.xml" -I "$platform" -A "$src/assets" -F build/package.apk
(cd build/dex && zip -q ../package.apk classes.dex)
"$bt/zipalign" -f 4 build/package.apk build/aligned.apk
if [ ! -f build/test.p12 ]; then
 keytool -genkeypair -alias beatroom -keyalg RSA -validity 3650 -keystore build/test.p12 -storepass android -keypass android -dname "CN=Beatroom Local Test"
fi
"$bt/apksigner" sign --ks build/test.p12 --ks-pass pass:android --out build/Beatroom-test.apk build/aligned.apk
"$bt/apksigner" verify --verbose build/Beatroom-test.apk
