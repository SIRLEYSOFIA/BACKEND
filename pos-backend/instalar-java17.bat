@echo off
echo ========================================
echo   Instalando Java 17 LTS
echo ========================================
echo.
echo NOTA: Este script requiere permisos de Administrador
echo.
echo Presiona Ctrl+C para cancelar, o
pause

echo.
echo Instalando Java 17 con Chocolatey...
echo.

choco install temurin17 -y

echo.
echo ========================================
echo   Instalacion Completada
echo ========================================
echo.
echo Verifica la version instalada:
java -version
echo.
echo Si ves "openjdk version 17.x.x", la instalacion fue exitosa!
echo.
echo Ahora puedes ejecutar: run.bat
echo.
pause
