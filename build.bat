@echo off
setlocal
set JDK=C:\Users\user\.jdks\ms-21.0.11\bin
cd /d %~dp0
if not exist out mkdir out
dir /s /b src\*.java > out\sources.txt
"%JDK%\javac.exe" -encoding UTF-8 -d out @out\sources.txt
if errorlevel 1 (
    echo BUILD FAILED
    exit /b 1
)
echo BUILD OK
