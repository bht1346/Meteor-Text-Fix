#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

WURST_URL="https://github.com/Wurst-Imperium/Wurst-MCX2/releases/download/v7.51.2/Wurst-Client-v7.51.2-MC1.21.1.jar"
MIXIN_URL="https://maven.fabricmc.net/net/fabricmc/sponge-mixin/0.17.5+mixin.0.8.7/sponge-mixin-0.17.5+mixin.0.8.7.jar"
GSON_URL="https://maven.google.com/com/google/code/gson/gson/2.11.0/gson-2.11.0.jar"

mkdir -p build/deps build/classes build/libs
[ -f build/deps/wurst.jar ] || curl -sL "$WURST_URL" -o build/deps/wurst.jar
[ -f build/deps/mixin.jar ] || curl -sL "$MIXIN_URL" -o build/deps/mixin.jar
[ -f build/deps/gson.jar ] || curl -sL "$GSON_URL" -o build/deps/gson.jar

JAVAC="${JAVA_HOME:+$JAVA_HOME/bin/}javac"

rm -rf build/classes
mkdir -p build/classes
find src/main/java -name "*.java" > build/sources.txt
"$JAVAC" --release 21 -proc:none -cp "build/deps/wurst.jar:build/deps/mixin.jar:build/deps/gson.jar" -d build/classes @build/sources.txt
cp -r src/main/resources/. build/classes/
jar cf build/libs/WurstI18n-1.21.1.jar -C build/classes .
echo "Built: build/libs/WurstI18n-1.21.1.jar"
