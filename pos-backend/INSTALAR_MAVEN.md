# Instalar Maven en Windows

## Opción A: Usando Chocolatey (Más Rápido)

1. Abrir PowerShell como Administrador
2. Ejecutar:
```powershell
choco install maven
```
3. Cerrar y reabrir la terminal
4. Verificar: `mvn -version`

## Opción B: Instalación Manual

1. Descargar Maven desde: https://maven.apache.org/download.cgi
   - Archivo: `apache-maven-3.9.6-bin.zip`

2. Extraer a: `C:\Program Files\Apache\maven`

3. Agregar a PATH:
   - Abrir "Variables de entorno"
   - En "Variables del sistema", editar `Path`
   - Agregar: `C:\Program Files\Apache\maven\bin`

4. Crear variable `MAVEN_HOME`:
   - Nueva variable del sistema
   - Nombre: `MAVEN_HOME`
   - Valor: `C:\Program Files\Apache\maven`

5. Cerrar y reabrir la terminal

6. Verificar: `mvn -version`

## Después de Instalar Maven

Ejecutar en `d:\Codificación\pos-backend`:

```bash
# Compilar y ejecutar
mvn spring-boot:run

# O compilar primero y luego ejecutar
mvn clean package
java -jar target/pos-backend-1.0.0.jar
```

La aplicación estará disponible en: http://localhost:8080
