@echo off
setlocal
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0nova-setup.ps1" %*
if errorlevel 1 (
  echo.
  echo NOVA setup failed. Read the error above.
  pause
  exit /b 1
)
echo.
pause
