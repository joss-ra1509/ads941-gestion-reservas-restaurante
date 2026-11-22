@echo off
cd /d "%~dp0"
echo Restaurando los datos de prueba de la base "restaurante"...
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" --protocol=TCP -h 127.0.0.1 -u root --default-character-set=utf8mb4 < "%~dp0demo-backup.sql"
if errorlevel 1 (
  echo.
  echo ERROR: no se pudieron restaurar los datos. Verifique que el servicio MySQL80 este iniciado.
) else (
  echo.
  echo Datos restaurados correctamente.
  echo Cierre y vuelva a abrir la aplicacion si estaba corriendo.
)
echo.
pause
