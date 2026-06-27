@echo off
REM ─────────────────────────────────────────────────────────
REM  Asteroid Tracking & Alert System — Console (Terminal) Mode
REM  Run this for interactive terminal input/output demo.
REM  Make sure you ran compile.bat first.
REM ─────────────────────────────────────────────────────────

REM Always work from the folder this .bat file lives in
cd /d "%~dp0"

if not exist out\ConsoleApp.class (
  echo ERROR: Compiled classes not found. Please run compile.bat first.
  pause
  exit /b 1
)

echo.
echo  Starting Console Mode — type inputs and see outputs here.
echo  No browser needed. Press Ctrl+C at any time to force-quit.
echo.

java -cp out ConsoleApp
pause
