@echo off
setlocal

set "JAVAFX_LIB=C:\Program Files\Java\javafx-sdk-17.0.18\lib"

if not exist "%JAVAFX_LIB%" (
    echo.
    echo JavaFX SDK not found at:
    echo %JAVAFX_LIB%
    pause
    exit /b 1
)

javac --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.media,javafx.swing -d out *.java
if errorlevel 1 (
    echo.
    echo Compile failed.
    pause
    exit /b 1
)

java --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.media,javafx.swing --enable-native-access=javafx.graphics,javafx.media -cp out MainFile
if errorlevel 1 (
    echo.
    echo Launch failed.
    pause
    exit /b 1
)
