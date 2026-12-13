#!/bin/bash
# Builds sensorfix.apk without Gradle. Needs the Android SDK (build-tools + a platform) and a JDK.
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
BT="${BUILD_TOOLS:-$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)}"
JAR="${ANDROID_JAR:-$(ls -d "$SDK"/platforms/android-* | sort -V | tail -1)/android.jar}"
if [ -z "${JAVA_HOME:-}" ]; then
  JBR="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
  [ -d "$JBR" ] && export JAVA_HOME="$JBR"
fi
[ -n "${JAVA_HOME:-}" ] && export PATH="$JAVA_HOME/bin:$PATH"

KS="${KEYSTORE:-sensorfix.keystore}"
KS_PASS="${KEYSTORE_PASS:-android}"

rm -rf out && mkdir -p out/classes out/dex
javac -source 11 -target 11 -nowarn -classpath "$JAR" -d out/classes $(find src -name '*.java')
"$BT/d8" --min-api 30 --lib "$JAR" --output out/dex $(find out/classes -name '*.class')
"$BT/aapt2" link -o out/base.apk --manifest AndroidManifest.xml -I "$JAR"
(cd out/dex && zip -q -j ../base.apk classes.dex)
"$BT/zipalign" -f 4 out/base.apk out/aligned.apk

if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -storepass "$KS_PASS" -keypass "$KS_PASS" -alias key \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Palma 3 Sensor Fix"
fi
"$BT/apksigner" sign --ks "$KS" --ks-pass "pass:$KS_PASS" --out sensorfix.apk out/aligned.apk
echo "Built $(pwd)/sensorfix.apk"
