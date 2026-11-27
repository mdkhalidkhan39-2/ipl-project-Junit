#!/bin/sh
# Compiles the project and runs all JUnit tests (needs only a JDK 17+).
cd "$(dirname "$0")"
J=lib/junit-platform-console-standalone.jar
rm -rf out && mkdir -p out/main out/test
javac -d out/main $(find src/main -name '*.java') || exit 1
javac -cp out/main:$J -d out/test $(find src/test -name '*.java') || exit 1
java -jar $J execute -cp out/main:out/test --scan-classpath out/test --disable-banner
