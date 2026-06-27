#!/bin/bash
# ─────────────────────────────────────────────────────────
#  Asteroid Tracking & Alert System — Linux/macOS/Replit compile script
#  Run from the asteroid-tracking-system/ folder.
#  Requires: JDK 11 or newer
# ─────────────────────────────────────────────────────────

echo "Cleaning output directory..."
rm -rf out
mkdir -p out

echo "Compiling Java source files..."
javac -d out -sourcepath src \
  src/Main.java \
  src/config/SystemConfiguration.java \
  src/interfaces/Trackable.java \
  src/model/SpaceObject.java \
  src/model/Asteroid.java \
  src/model/Alert.java \
  src/model/User.java \
  src/factory/AlertFactory.java \
  src/service/AsteroidManager.java \
  src/service/AlertManager.java \
  src/service/ThreatAnalyzer.java \
  src/controller/DashboardController.java

if [ $? -ne 0 ]; then
  echo ""
  echo "ERROR: Compilation failed. Check output above."
  exit 1
fi

echo ""
echo "====================================================="
echo "  Compilation successful! Classes written to ./out/"
echo "  Now run:  bash run.sh"
echo "====================================================="
