@echo off
cd /d "%~dp0"
title Restaurante - Reservas
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0iniciar-app.ps1"
pause
