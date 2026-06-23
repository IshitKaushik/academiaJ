@echo off
if not exist out mkdir out
javac -d out src\marksheet\*.java
if %ERRORLEVEL% EQU 0 echo Build complete. Run run.bat
