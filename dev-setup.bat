@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\dev\dev-setup.ps1" %*
pause
