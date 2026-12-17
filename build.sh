#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

: "${ANDROID_HOME:?Set ANDROID_HOME to your Android SDK directory}"
: "${JAVA_HOME:?Set JAVA_HOME to your JDK 17 directory}"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/build-tools/34.0.0:$PATH"
sdk="$ANDROID_HOME/platforms/android-34/android.jar"

mkdir -p out
work=$(mktemp -d out/build.XXXXXXXX)
trap 'rm -rf "$work"' EXIT
mkdir "$work/classes"
aapt2 compile --dir res -o "$work/res.zip"
aapt2 link --java "$work" -I "$sdk" --manifest AndroidManifest.xml -o "$work/app.apk" "$work/res.zip"
javac --release 11 -cp "$sdk" -d "$work/classes" src/*.java "$work/local/anbolt/mobiledata/R.java"
d8 --min-api 31 --lib "$sdk" --output "$work" "$work/classes/local/anbolt/mobiledata/"*.class
(cd "$work" && zip -q -j app.apk classes.dex)
zipalign -f 4 "$work/app.apk" out/MobileDataSwitch-unsigned.apk
