@echo off
setlocal
cd /d %~dp0

rem Find a JDK: JAVA_HOME first, then PATH, then the local IntelliJ JDK.
set "JAVAC="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JAVAC=%JAVA_HOME%\bin\javac.exe"
if not defined JAVAC for %%I in (javac.exe) do if not "%%~$PATH:I"=="" set "JAVAC=%%~$PATH:I"
if not defined JAVAC if exist "C:\Users\user\.jdks\openjdk-27.0.1.0.3\bin\javac.exe" set "JAVAC=C:\Users\user\.jdks\openjdk-27.0.1.0.3\bin\javac.exe"
if not defined JAVAC if exist "C:\Users\user\.jdks\ms-21.0.11\bin\javac.exe" set "JAVAC=C:\Users\user\.jdks\ms-21.0.11\bin\javac.exe"

if not defined JAVAC (
    echo BUILD FAILED: javac not found. Set JAVA_HOME or add javac to PATH.
    exit /b 1
)

if not exist out mkdir out
dir /s /b src\*.java > out\sources.txt
"%JAVAC%" -encoding UTF-8 -d out @out\sources.txt
if errorlevel 1 (
    echo BUILD FAILED
    exit /b 1
)
echo BUILD OK
