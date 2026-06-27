#!/bin/bash
# ─────────────────────────────────────────────────────────
#  Asteroid Tracking & Alert System — Linux/macOS/Replit run script
#  Run from the asteroid-tracking-system/ folder.
#  Make sure you ran compile.sh first.
# ─────────────────────────────────────────────────────────

if [ ! -f out/Main.class ]; then
  echo "ERROR: Compiled classes not found. Please run compile.sh first."
  exit 1
fi

echo "Starting Asteroid Tracking & Alert System..."
echo "Open your browser at: http://localhost:8080"
echo "Press Ctrl+C to stop."
echo ""

java -cp out Main
