@echo off
setlocal
echo ==========================================
echo   DOU SCHOOL - Arret des services
echo ==========================================

echo Arret du backend...
for /f "tokens=5" %%p in ('netstat -ano ^| findstr ":8080" ^| findstr "LISTENING"') do (
  taskkill /F /PID %%p >nul 2>&1
)

echo Arret de la messagerie de test...
taskkill /F /IM mailpit.exe >nul 2>&1

echo.
echo Services arretes.
ping -n 5 127.0.0.1 >nul
exit /b 0
