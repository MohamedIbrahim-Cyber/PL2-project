@echo off
rem Build and run the PL2 store (Windows).
rem
rem   run.bat           build and open the login window
rem   run.bat --demo    build and run the old console demo instead
rem
rem Needs a JDK on the PATH: check with "javac -version".
setlocal
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo javac was not found. Install a JDK ^(17 or newer^) and try again.
    pause
    exit /b 1
)

if exist build rmdir /s /q build
mkdir build
javac -encoding UTF-8 -d build src\project\*.java
if errorlevel 1 (
    echo.
    echo Build failed, see the errors above.
    pause
    exit /b 1
)

java -cp build src.project.Main %*
if errorlevel 1 pause
endlocal
