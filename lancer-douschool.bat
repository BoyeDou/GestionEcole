@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"
title Dou School - Lanceur

echo ==========================================
echo   DOU SCHOOL - Lancement de la plateforme
echo ==========================================
echo.

where java >nul 2>nul
if errorlevel 1 (
  echo [ERREUR] Java est introuvable. Installez Java 21 ou superieur.
  pause
  exit /b 1
)
where node >nul 2>nul
if errorlevel 1 (
  echo [ERREUR] Node.js est introuvable. Installez Node.js 24 ou superieur.
  pause
  exit /b 1
)

echo [1/4] Verification des dependances npm...
if not exist "node_modules" (
  echo       Installation des dependances...
  call npm install
  if errorlevel 1 (
    echo [ERREUR] npm install a echoue.
    pause
    exit /b 1
  )
)

set NEED_BUILD=0
if not exist "target\classes\static\index.html" set NEED_BUILD=1
if "%NEED_BUILD%"=="0" (
  powershell -NoProfile -ExecutionPolicy Bypass -File "tools\check-build.ps1"
  if errorlevel 1 set NEED_BUILD=1
)

if "%NEED_BUILD%"=="1" (
  echo [2/4] Compilation du frontend ^(peut prendre une minute^)...
  set NG_BUILD_MAX_WORKERS=2
  call npm run webapp:build
  if errorlevel 1 (
    echo [ERREUR] La compilation du frontend a echoue.
    pause
    exit /b 1
  )
) else (
  echo [2/4] Frontend deja compile.
)

echo [3/4] Demarrage de la messagerie de test ^(Mailpit^)...
tasklist /FI "IMAGENAME eq mailpit.exe" 2>nul | find /I "mailpit.exe" >nul
if errorlevel 1 start "Mailpit" "%~dp0tools\mailpit\mailpit.exe" --smtp 127.0.0.1:1025 --listen 127.0.0.1:8025

echo [4/4] Demarrage du backend Spring Boot...
start "Dou School - backend" cmd /c "mvnw.cmd spring-boot:run -Dskip.npm=true -Dskip.installnodenpm=true > target\backend.log 2>&1"

echo.
echo Attente du backend ^(http://localhost:8080^)...
set /a TRIES=0
:WAIT
ping -n 4 127.0.0.1 >nul
powershell -NoProfile -Command "try { $r=Invoke-WebRequest -Uri 'http://localhost:8080/management/health' -UseBasicParsing -TimeoutSec 2; if ($r.StatusCode -eq 200) { exit 0 } else { exit 1 } } catch { exit 1 }"
if not errorlevel 1 goto READY
set /a TRIES+=1
if !TRIES! lss 60 goto WAIT
echo [ERREUR] Le backend ne repond pas. Consultez target\backend.log
pause
exit /b 1

:READY
echo.
echo ==========================================
echo   Plateforme prete
echo   Application : http://localhost:8080
echo   Messagerie  : http://localhost:8025
echo ==========================================
start "" http://localhost:8080
echo.
echo Vous pouvez fermer cette fenetre. Le backend reste actif.
ping -n 11 127.0.0.1 >nul
exit /b 0
