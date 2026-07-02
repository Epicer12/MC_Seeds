@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\dev\dev-stop.ps1" %*
pause
