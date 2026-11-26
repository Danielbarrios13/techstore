@echo off
title TechStore - SENA
cd /d "%~dp0"
set "JDK=%USERPROFILE%\.jdk17"
if not exist "%JDK%\bin\javac.exe" (
  echo === Descargando JDK 17, espera unos minutos ===
  powershell -NoProfile -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse' -OutFile $env:TEMP\jdk17.zip; Expand-Archive $env:TEMP\jdk17.zip -DestinationPath $env:TEMP\jdk17x -Force; $d=Get-ChildItem $env:TEMP\jdk17x | Select-Object -First 1; Move-Item $d.FullName '%JDK%'"
)
set "JAVA_HOME=%JDK%"
set "PATH=%JDK%\bin;%PATH%"
echo === Java ===
java -version
set "MVN=%USERPROFILE%\.maven\apache-maven-3.9.9\bin\mvn.cmd"
if not exist "%MVN%" (
  echo === Descargando Maven ===
  powershell -NoProfile -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip -OutFile $env:TEMP\maven.zip; Expand-Archive $env:TEMP\maven.zip -DestinationPath $env:USERPROFILE\.maven -Force"
)
echo === Iniciando TechStore (base de datos H2) ===
start "" cmd /c "timeout /t 40 >nul & start http://localhost:8080"
call "%MVN%" spring-boot:run -Dspring-boot.run.profiles=h2
pause
