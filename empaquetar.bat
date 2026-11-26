@echo off
title TechStore - Empaquetar
cd /d "%~dp0"
set "JAVA_HOME=%USERPROFILE%\.jdk17"
set "PATH=%JAVA_HOME%\bin;%PATH%"
call "%USERPROFILE%\.maven\apache-maven-3.9.9\bin\mvn.cmd" -DskipTests package
echo.
echo LISTO - ya puedes cerrar esta ventana
pause
