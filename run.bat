@echo off
REM ─────────────────────────────────────────────────────────
REM  Asteroid Tracking & Alert System — Windows run script
REM  Make sure you ran compile.bat first.
REM ─────────────────────────────────────────────────────────

REM Always work from the folder this .bat file lives in
cd /d "%~dp0"

if not exist out\Main.class (
  echo ERROR: Compiled classes not found. Please run compile.bat first.
  pause
  exit /b 1
)

echo Starting Asteroid Tracking & Alert System...
echo Open your browser at: http://localhost:8080
echo Press Ctrl+C to stop.
echo.

java -cp out Main
pause
