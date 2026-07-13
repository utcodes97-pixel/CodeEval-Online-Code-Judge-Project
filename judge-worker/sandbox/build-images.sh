#!/usr/bin/env bash
# Builds the three sandbox images the judge worker uses to execute submissions.
# Run this once before starting the stack (or whenever the images change).
set -euo pipefail
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "Building oj-sandbox-cpp:latest ..."
docker build -t oj-sandbox-cpp:latest    -f "$DIR/Dockerfile.cpp"    "$DIR"

echo "Building oj-sandbox-java:latest ..."
docker build -t oj-sandbox-java:latest   -f "$DIR/Dockerfile.java"   "$DIR"

echo "Building oj-sandbox-python:latest ..."
docker build -t oj-sandbox-python:latest -f "$DIR/Dockerfile.python" "$DIR"

echo "All sandbox images built successfully."
