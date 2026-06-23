@echo off

echo ==========================
echo Compiling Project...
echo ==========================

if exist out rmdir /s /q out
mkdir out

javac -d out src\marksheet\*.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo BUILD FAILED
    pause
    exit /b
)

echo.
echo Creating JAR...

jar cfe StudentMarksheetSystem.jar marksheet.App -C out .

echo.
echo ==========================
echo BUILD SUCCESSFUL
echo JAR UPDATED
echo ==========================

pause