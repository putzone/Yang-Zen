#!/bin/sh
# Compila e corre o Yang Zen no PC (Linux/macOS). Precisa de Java 17+.
set -e
cd "$(dirname "$0")"
mkdir -p build/classes
find core/src/main/java desktop/src/main/java -name '*.java' > build/fontes.txt
javac -encoding UTF-8 -d build/classes @build/fontes.txt
java -cp build/classes com.putzone.yangzen.desktop.Main
