@echo off
title TechStore - Subir a GitHub
cd /d "%~dp0"
set "REPO=https://github.com/Danielbarrios13/techstore.git"

where git >nul 2>nul
if errorlevel 1 (
  if not exist "%USERPROFILE%\.mingit\cmd\git.exe" (
    echo === Descargando Git portable, espera un momento ===
    powershell -NoProfile -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://github.com/git-for-windows/git/releases/download/v2.47.1.windows.1/MinGit-2.47.1-64-bit.zip' -OutFile $env:TEMP\mingit.zip; Expand-Archive $env:TEMP\mingit.zip -DestinationPath $env:USERPROFILE\.mingit -Force"
  )
  set "PATH=%USERPROFILE%\.mingit\cmd;%PATH%"
)
git --version || (echo No se pudo preparar Git & pause & exit /b)

if not exist ".git" git init -b main
git config user.name "Daniel Barrios"
git config user.email "Danielbarrios13@users.noreply.github.com"
git config http.sslBackend schannel
git add -A
git commit -m "TechStore: modulos de usuarios, productos, inventario y tienda en linea"
git branch -M main
git remote remove origin >nul 2>nul
git remote add origin %REPO%
echo.
echo === Subiendo a GitHub: se abrira una ventana para iniciar sesion ===
git push -u origin main
echo.
echo Si salio "main -> main", ya quedo en: https://github.com/Danielbarrios13/techstore
pause
