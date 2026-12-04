#!/bin/sh
# JDK 17+ and curl are required. Downloads pinned JUnit dependencies once.
set -eu
cd "$(dirname "$0")/.."
mkdir -p .deps .build/test-classes
fetch_jar() {
    url=$1
    destination=$2
    expected=$3
    if [ ! -f "$destination" ]; then
        curl -fsSL "$url" -o "$destination.tmp"
        mv "$destination.tmp" "$destination"
    fi
    if command -v sha256sum >/dev/null 2>&1; then
        actual=$(sha256sum "$destination" | cut -d ' ' -f 1)
    else
        actual=$(shasum -a 256 "$destination" | cut -d ' ' -f 1)
    fi
    if [ "$actual" != "$expected" ]; then
        echo "Dependency checksum failed: $destination. Remove it and retry." >&2
        exit 1
    fi
}
fetch_jar https://repo.maven.apache.org/maven2/junit/junit/4.13.2/junit-4.13.2.jar \
    .deps/junit-4.13.2.jar \
    8e495b634469d64fb8acfa3495a065cbacc8a0fff55ce1e31007be4c16dc57d3
fetch_jar https://repo.maven.apache.org/maven2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar \
    .deps/hamcrest-core-1.3.jar \
    66fdef91e9739348df7a096aa384a5685f4e875584cce89386a7a47251c4d8e9
classpath=.deps/junit-4.13.2.jar:.deps/hamcrest-core-1.3.jar
# Optional compiler fallback for a runtime-only review environment.
if [ -n "${AUXLINE_ECJ_JAR:-}" ]; then
    java -jar "$AUXLINE_ECJ_JAR" -17 -encoding UTF-8 -cp "$classpath" \
        -d .build/test-classes src/project/*.java tests/project/*.java
else
    javac --release 17 -encoding UTF-8 -cp "$classpath" \
        -d .build/test-classes src/project/*.java tests/project/*.java
fi
java -cp ".build/test-classes:$classpath" org.junit.runner.JUnitCore \
    project.SongQueueTest project.SongTest project.AuxLineAddSongTest \
    project.AuxLinePlayNextTest project.AuxLineQueueAndExitTest \
    project.AuxLineModelTest project.SessionStoreTest
