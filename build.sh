#!/bin/sh
# Builds the jar with only a JDK 21. stubs/ are compile-time placeholders for game classes.
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir -p out/stubs out/mod
javac --release 21 -d out/stubs $(find stubs -name '*.java')
javac --release 21 -cp out/stubs -d out/mod $(find src -name '*.java')
cp -r resources/* out/mod/
jar --create --file annoyance-1.4.1+1.21.11.jar -C out/mod .
