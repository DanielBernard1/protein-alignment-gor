#!/usr/bin/env bash
# Compiles the Java sources and writes the runnable jars to jars/.
# Needs a JDK, version 17 or newer.
set -euo pipefail
cd "$(dirname "$0")"

if command -v javac >/dev/null && command -v jar >/dev/null; then
    JAVAC=(javac); JAR=(jar)
else
    JAVAC=(java -m jdk.compiler/com.sun.tools.javac.Main)
    JAR=(java -m jdk.jartool/sun.tools.jar.Main)
fi

build() { # <jar name> <main class> <source folder>
    local out
    out=$(mktemp -d)
    "${JAVAC[@]}" -source 17 -target 17 -Xlint:-options -encoding UTF-8 -d "$out" "$3"/*.java
    "${JAR[@]}" --create --file "jars/$1.jar" --main-class "$2" -C "$out" .
    rm -rf "$out"
    echo "built jars/$1.jar"
}

mkdir -p jars
build alignment   alignment   alignment/src
build validateAli validateAli alignment/src
build predict     Main        gor/src/predict
build train       Train_main  gor/src/train
build validateGor Main        gor/src/validate
