#!/usr/bin/env bash
# Installe le SDK Android minimal pour compiler (platform-36, build-tools 36).
set -e
SDK=/workspace/android-sdk
mkdir -p "$SDK/cmdline-tools"
cd /tmp
if [ ! -f cmdline-tools.zip ]; then
  curl -sL -o cmdline-tools.zip \
    https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
fi
rm -rf "$SDK/cmdline-tools/latest"
unzip -q -o cmdline-tools.zip -d "$SDK/cmdline-tools"
mv "$SDK/cmdline-tools/cmdline-tools" "$SDK/cmdline-tools/latest" 2>/dev/null || true
export ANDROID_HOME="$SDK"
export ANDROID_SDK_ROOT="$SDK"
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH="$JAVA_HOME/bin:$SDK/cmdline-tools/latest/bin:$PATH"
yes | sdkmanager --licenses > /tmp/sdk_lic.log 2>&1 || true
sdkmanager "platform-tools" "platforms;android-36" "build-tools;36.0.0" "cmake;3.22.1" "ndk;26.1.10909125" > /tmp/sdk_inst.log 2>&1
echo "SDK_OK"
ls "$SDK"
