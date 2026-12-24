#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-$HOME/jdk17}"; export PATH="$JAVA_HOME/bin:$PATH"
ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"; BT="$ANDROID_HOME/build-tools/35.0.0"
PLATFORM="$ANDROID_HOME/platforms/android-35/android.jar"
WORK=.build; rm -rf "$WORK"; mkdir -p "$WORK/classes" "$WORK/test"
javac -encoding UTF-8 -d "$WORK/test" app/src/main/java/com/zakponeck/retrontab/AdBlock.java app/src/main/java/com/zakponeck/retrontab/UpdateUtil.java tests/AdBlockTest.java tests/UpdateUtilTest.java app/src/main/java/com/zakponeck/retrontab/TlsCheck.java app/src/main/java/com/zakponeck/retrontab/ProxyReader.java tests/ProxyReaderTest.java tests/TlsCheckTest.java
java -cp "$WORK/test" com.zakponeck.retrontab.AdBlockTest
java -cp "$WORK/test" com.zakponeck.retrontab.UpdateUtilTest
java -cp "$WORK/test" com.zakponeck.retrontab.ProxyReaderTest
java -cp "$WORK/test" com.zakponeck.retrontab.TlsCheckTest
"$BT/aapt2" compile --dir app/src/main/res -o "$WORK/res.zip"
"$BT/aapt2" link -o "$WORK/unsigned.apk" -I "$PLATFORM" --manifest app/src/main/AndroidManifest.xml -A app/src/main/assets "$WORK/res.zip" --min-sdk-version 19 --target-sdk-version 19
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$PLATFORM" -cp "$PLATFORM" -d "$WORK/classes" app/src/main/java/com/zakponeck/retrontab/*.java
"$BT/d8" --min-api 19 --lib "$PLATFORM" --output "$WORK" $(find "$WORK/classes" -name '*.class')
cd "$WORK" && zip -q unsigned.apk classes.dex && cd ..
"$BT/zipalign" -f 4 "$WORK/unsigned.apk" "$WORK/aligned.apk"
KEY="${KEYSTORE:-$HOME/workspace/orange-retro-tab44-signing/orange-retro-tab44.p12}"
PASS_FILE="${KEY_PASS_FILE:-$HOME/workspace/orange-retro-tab44-signing/password.txt}"
"$BT/apksigner" sign --ks "$KEY" --ks-pass "file:$PASS_FILE" --v1-signing-enabled true --v2-signing-enabled true --out Orange-Retro-Tab-v1.7.0.apk "$WORK/aligned.apk"
"$BT/apksigner" verify --verbose Orange-Retro-Tab-v1.7.0.apk
"$BT/aapt" dump badging Orange-Retro-Tab-v1.7.0.apk | head -5
ls -l Orange-Retro-Tab-v1.7.0.apk
