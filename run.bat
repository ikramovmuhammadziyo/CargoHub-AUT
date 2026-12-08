@echo off
setlocal
cd /d %~dp0

rem Find a JRE/JDK java executable the same way build.bat finds javac.
set "JAVA="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA=%JAVA_HOME%\bin\java.exe"
if not defined JAVA for %%I in (java.exe) do if not "%%~$PATH:I"=="" set "JAVA=%%~$PATH:I"
if not defined JAVA if exist "C:\Users\user\.jdks\openjdk-27.0.1.0.3\bin\java.exe" set "JAVA=C:\Users\user\.jdks\openjdk-27.0.1.0.3\bin\java.exe"
if not defined JAVA if exist "C:\Users\user\.jdks\ms-21.0.11\bin\java.exe" set "JAVA=C:\Users\user\.jdks\ms-21.0.11\bin\java.exe"

if not defined JAVA (
    echo RUN FAILED: java not found. Set JAVA_HOME or add java to PATH.
    exit /b 1
)

"%JAVA%" -cp out cargohub.Main
