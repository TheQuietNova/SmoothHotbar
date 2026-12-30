#!/usr/bin/env bash
# Build smoothhotbar-<VERSION>-1.7.10.jar from source.
# Requires JDK 8+ (javac --release 8).
set -euo pipefail
cd "$(dirname "$0")"

JAVA="${JAVA_HOME:+$JAVA_HOME/bin/}javac"
JAR="${JAVA_HOME:+$JAVA_HOME/bin/}jar"
VERSION="${VERSION:-0.2.6}"

if [ -f build/cp.txt ]; then
    CP="$(cat build/cp.txt)"
else
    : "${MC_SRG_JAR:?set MC_SRG_JAR (Minecraft 1.7.10 SRG jar)}"
    : "${FORGE_JAR:?set FORGE_JAR (Forge 1.7.10 universal jar)}"
    : "${UNIMIXINS_JAR:?set UNIMIXINS_JAR (+unimixins-all jar)}"
    : "${LWJGL_JAR:?set LWJGL_JAR (lwjgl 2.9.1 jar)}"
    : "${LOG4J_JAR:?set LOG4J_JAR (log4j-api 2.0-beta9 jar)}"
    CP="$MC_SRG_JAR;$FORGE_JAR;$UNIMIXINS_JAR;$LWJGL_JAR;$LOG4J_JAR"
fi

rm -rf build/classes
mkdir -p build/classes
"$JAVA" --release 8 -encoding UTF-8 -proc:none -nowarn -cp "$CP" -d build/classes \
    $(find src/main/java -name '*.java' ! -name 'ConfigGuiFactory.java')
mkdir -p build/classes/io/github/thequietnova/smoothhotbar
cp lib/ConfigGuiFactory.class build/classes/io/github/thequietnova/smoothhotbar/
cp -r src/main/resources/* build/classes/
cp LICENSE build/classes/
"$JAR" cfm "smoothhotbar-${VERSION}-1.7.10.jar" build/MANIFEST.MF -C build/classes .
echo "Built smoothhotbar-${VERSION}-1.7.10.jar"
