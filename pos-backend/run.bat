@echo off
echo ========================================
echo   Iniciando POS Backend
echo ========================================
echo.

set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo Java Home: %JAVA_HOME%
echo.
echo Compilando y empaquetando proyecto...
call mvnw.cmd clean package -DskipTests
echo.
echo Ejecutando aplicacion...
echo.
java -jar target\pos-backend-1.0.0.jar
