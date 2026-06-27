@echo off
REM ─────────────────────────────────────────────────────────
REM  Asteroid Tracking & Alert System — Windows compile script
REM  Requires: JDK 11 or newer
REM ─────────────────────────────────────────────────────────

REM Always work from the folder this .bat file lives in
cd /d "%~dp0"

echo Cleaning output directory...
if exist out rmdir /s /q out
mkdir out

echo Compiling Java source files...
javac -d out -sourcepath src ^
  src\Main.java ^
  src\ConsoleApp.java ^
  src\config\SystemConfiguration.java ^
  src\interfaces\Trackable.java ^
  src\model\SpaceObject.java ^
  src\model\Asteroid.java ^
  src\model\Alert.java ^
  src\model\User.java ^
  src\factory\AlertFactory.java ^
  src\service\AsteroidManager.java ^
  src\service\AlertManager.java ^
  src\service\ThreatAnalyzer.java ^
  src\controller\DashboardController.java

if %ERRORLEVEL% NEQ 0 (
  echo.
  echo ERROR: Compilation failed. Check output above.
  pause
  exit /b 1
)

echo.
echo =====================================================
echo  Compilation successful! Classes written to .\out\
echo  Now run:  run.bat
echo =====================================================
pause
