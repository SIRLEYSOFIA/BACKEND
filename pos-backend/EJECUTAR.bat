@echo off
echo ========================================
echo   POS Backend - Sistema de Ejecucion
echo ========================================
echo.

REM Verificar si Maven esta instalado
where mvn >nul 2>nul
if %ERRORLEVEL% EQU 0 (
    echo [OK] Maven encontrado
    echo.
    echo Ejecutando aplicacion con Maven...
    echo.
    mvn spring-boot:run
    goto :end
)

echo [!] Maven NO esta instalado
echo.
echo OPCIONES PARA EJECUTAR:
echo.
echo 1. INSTALAR MAVEN (Recomendado para desarrollo)
echo    - Abrir PowerShell como Administrador
echo    - Ejecutar: choco install maven
echo    - O seguir instrucciones en: INSTALAR_MAVEN.md
echo.
echo 2. USAR INTELLIJ IDEA (Mas facil)
echo    - Abrir IntelliJ IDEA
echo    - File -^> Open -^> Seleccionar esta carpeta
echo    - Click derecho en PosBackendApplication.java -^> Run
echo.
echo 3. USAR VS CODE
echo    - Instalar Extension Pack for Java
echo    - Abrir esta carpeta
echo    - Presionar F5
echo.
echo Ver instrucciones completas en: INSTRUCCIONES_EJECUCION.md
echo.

:end
pause
