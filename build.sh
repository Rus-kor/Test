#!/usr/bin/env bash
set -euo pipefail
export PATH="$ANDROID_HOME/build-tools/35.0.0:$PATH"
jar="$ANDROID_HOME/platforms/android-35/android.jar"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
mkdir "$out/classes"
aapt2 compile --dir res -o "$out/res.zip"
aapt2 link -I "$jar" --manifest AndroidManifest.xml -o "$out/app.apk" "$out/res.zip"
javac --release 8 -encoding UTF-8 -classpath "$jar" -d "$out/classes" MainActivity.java
d8 --lib "$jar" --min-api 23 --output "$out" "$out"/classes/ru/ruskor/pechenie/*.class
(cd "$out" && zip -q app.apk classes.dex)
zipalign -f 4 "$out/app.apk" "$out/aligned.apk"
export PASS=$(openssl rand -hex 24)
keytool -genkeypair -alias cookie -keystore "$out/key.p12" -storepass:env PASS -keyalg RSA -keysize 2048 -validity 10000 -dname CN=Cookie
apksigner sign --ks "$out/key.p12" --ks-pass env:PASS --out Cookie.apk "$out/aligned.apk"
apksigner verify --verbose Cookie.apk
aapt dump badging Cookie.apk | grep '^launchable-activity'
sha256sum Cookie.apk
