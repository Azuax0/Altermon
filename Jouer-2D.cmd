@echo off
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0Jouer-2D.ps1" %*
if errorlevel 1 pause
