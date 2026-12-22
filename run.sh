#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
SRC_DIR="$ROOT_DIR/src/finance"
BUILD_DIR="$ROOT_DIR/out/classes"
MAIN_CLASS="finance.main.FinanceApplication"
GSON_JAR="$ROOT_DIR/libs/gson/gson-2.13.2.jar"

mkdir -p "$BUILD_DIR"

clear
printf "=== Finance Application ===\n"
printf "Compiling...\n"

javac -cp "$GSON_JAR" -d "$BUILD_DIR" $(find "$SRC_DIR" -name "*.java")

printf "Running...\n\n"
java -cp "$BUILD_DIR:$GSON_JAR" "$MAIN_CLASS"
