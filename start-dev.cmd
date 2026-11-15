@echo off
rem Demarre l'environnement de developpement de Dou School :
rem   - serveur SMTP local Mailpit (SMTP 127.0.0.1:1025, interface http://localhost:8025)
rem   - backend Spring Boot (le frontend doit avoir ete construit dans target/classes/static)
setlocal
cd /d "%~dp0"

tasklist /FI "IMAGENAME eq mailpit.exe" 2>nul | find /I "mailpit.exe" >nul
if errorlevel 1 (
  start "Mailpit" "%~dp0tools\mailpit\mailpit.exe" --smtp 127.0.0.1:1025 --listen 127.0.0.1:8025
)

start "Dou School - backend" cmd /c "mvnw.cmd spring-boot:run -Dskip.npm=true -Dskip.installnodenpm=true > target\backend.log 2>&1"

echo Backend en cours de demarrage : http://localhost:8080
echo Boite mail de test            : http://localhost:8025
