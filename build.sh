#!/usr/bin/env bash
set -e
mkdir -p out
javac -d out src/marksheet/*.java
echo "Build complete. Run with: ./run.sh"
