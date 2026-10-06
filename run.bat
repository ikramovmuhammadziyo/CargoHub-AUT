@echo off
setlocal
set JDK=C:\Users\user\.jdks\ms-21.0.11\bin
cd /d %~dp0
"%JDK%\java.exe" -cp out cargohub.Main
