#!/usr/bin/env bash
# Restaure l'environnement de build apres un wipe de sandbox.
# Idempotent : ne telecharge que ce qui manque, puis ecrit /workspace/.ear_env.
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DL=/workspace/dl
JDK_ROOT=/workspace/jdk
SDK_ROOT=/workspace/android-sdk
mkdir -p "$DL" "$JDK_ROOT" "$SDK_ROOT" 2>/dev/null || true

jdk_bin() {
  find "$JDK_ROOT" -maxdepth 3 -type f -name java -path '*/bin/java' 2>/dev/null | head -1
}

if [ -z "$(jdk_bin)" ]; then
  tar="$DL/jdk21.tar.gz"
  if [ ! -s "$tar" ]; then
    echo "env: telechargement JDK 21..."
    curl -L --retry 2 -o "$tar" \
      'https://api.adoptium.net/v3/binary/latest/21/ga/linux/x64/jdk/hotspot/normal/eclipse?project=jdk' \
      >/dev/null 2>&1 || { echo "env: JDK download failed"; exit 1; }
  fi
  tar xzf "$tar" -C "$JDK_ROOT" || exit 1
fi
JDK_HOME="$(dirname "$(dirname "$(jdk_bin)")")"
ln -sfn "$JDK_HOME" "$JDK_ROOT/current" 2>/dev/null || true
export JAVA_HOME="$JDK_ROOT/current"
export PATH="$JAVA_HOME/bin:$PATH"

if [ ! -x "$SDK_ROOT/platforms/android-36/android.jar" ] || [ ! -d "$SDK_ROOT/build-tools/36.0.0" ]; then
  tools_bin="$SDK_ROOT/cmdline-tools/latest/bin"
  if [ ! -x "$tools_bin/sdkmanager" ]; then
    zip="$DL/cmdline.zip"
    if [ ! -s "$zip" ]; then
      echo "env: telechargement Android cmdline-tools..."
      curl -L --retry 2 -o "$zip" \
        'https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip' \
        >/dev/null 2>&1 || { echo "env: SDK download failed"; exit 1; }
    fi
    mkdir -p "$SDK_ROOT/cmdline-tools"
    python3 - "$zip" "$SDK_ROOT/cmdline-tools" <<'PY'
import sys, zipfile
zipfile.ZipFile(sys.argv[1]).extractall(sys.argv[2])
PY
    [ -d "$SDK_ROOT/cmdline-tools/cmdline-tools" ] && mv "$SDK_ROOT/cmdline-tools/cmdline-tools" "$SDK_ROOT/cmdline-tools/latest"
    chmod +x "$tools_bin"/* 2>/dev/null || true
  fi
  export ANDROID_HOME="$SDK_ROOT"
  export ANDROID_SDK_ROOT="$SDK_ROOT"
  echo "env: installation platform 36 / build-tools 36..."
  yes | "$tools_bin/sdkmanager" --licenses >/dev/null 2>&1 || true
  "$tools_bin/sdkmanager" 'platforms;android-36' 'build-tools;36.0.0' 'platform-tools' >/dev/null 2>&1 || {
    echo "env: sdkmanager failed"; exit 1; }
fi

export ANDROID_HOME="$SDK_ROOT"
export ANDROID_SDK_ROOT="$SDK_ROOT"
printf 'sdk.dir=%s\n' "$SDK_ROOT" > "$ROOT/local.properties"

if [ ! -f "$ROOT/debug.keystore" ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore "$ROOT/debug.keystore" \
    -storepass android -alias androiddebugkey -keypass android -keyalg RSA \
    -validity 10000 -dname 'CN=Android Debug,O=Android,C=US' >/dev/null 2>&1 || true
fi

cat > /workspace/.ear_env <<EOF
export JAVA_HOME=$JAVA_HOME
export ANDROID_HOME=$SDK_ROOT
export ANDROID_SDK_ROOT=$SDK_ROOT
export PATH="$JAVA_HOME/bin:$SDK_ROOT/platform-tools:\$PATH"
EOF
chmod 644 /workspace/.ear_env

printf 'env ok jdk=%s sdk=%s\n' "$("$JAVA_HOME/bin/java" -version 2>&1 | head -1 | cut -d'"' -f2)" "$SDK_ROOT"
