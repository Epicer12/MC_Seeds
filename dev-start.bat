@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\dev\dev-start.ps1" %*
pause
