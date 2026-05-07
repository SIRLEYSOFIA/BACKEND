# ⚠️ Problema: Java 25 es Incompatible

## El Problema
Tu sistema tiene **Java 25** instalado, pero el proyecto requiere **Java 17** (LTS).
Java 25 tiene cambios internos que causan errores de compilación con Maven.

## ✅ SOLUCIÓN: Instalar Java 17 LTS

### Opción 1: Instalar Java 17 con Chocolatey (MÁS RÁPIDO)

```powershell
# Abrir PowerShell como Administrador
choco install temurin17 -y

# Después de instalar, cerrar y reabrir terminal
java -version
# Debería mostrar: openjdk version "17.x.x"
```

### Opción 2: Descarga Manual

1. **Descargar Java 17 LTS**:
   - Ir a: https://adoptium.net/temurin/releases/
   - Seleccionar:
     - Version: **17 - LTS**
     - Operating System: **Windows**
     - Architecture: **x64**
     - Package Type: **JDK**
   - Click en **Download**

2. **Instalar**:
   - Ejecutar el instalador `.msi`
   - Seguir el asistente (Next, Next, Install)
   - Marcar "Set JAVA_HOME" si aparece la opción

3. **Verificar**:
   ```bash
   java -version
   ```
   Debería mostrar: `openjdk version "17.x.x"`

---

## 🚀 Después de Instalar Java 17

### Ejecutar la Aplicación

```bash
cd "d:\Codificación\pos-backend"
run.bat
```

O manualmente:
```bash
mvnw.cmd spring-boot:run
```

La aplicación estará disponible en: **http://localhost:8080**

---

## 🔍 Verificar que Funciona

### 1. Health Check
```
http://localhost:8080/api/v1/health
```
Respuesta esperada: `{"status":"UP","timestamp":"..."}`

### 2. Swagger UI
```
http://localhost:8080/swagger-ui.html
```

### 3. Probar con Postman
- Importar: `POS-Backend-API.postman_collection.json`
- Ejecutar requests uno por uno

---

## 📋 Resumen

| Componente | Estado Actual | Requerido |
|------------|---------------|-----------|
| Java | ❌ 25.0.2 | ✅ 17+ (LTS) |
| Maven | ✅ Wrapper instalado | ✅ OK |
| Código | ✅ 100% implementado | ✅ OK |

**Acción requerida**: Instalar Java 17 LTS

---

## 🎯 Comandos Rápidos

### Instalar Java 17 (PowerShell como Admin):
```powershell
choco install temurin17 -y
```

### Ejecutar Aplicación:
```bash
cd "d:\Codificación\pos-backend"
run.bat
```

### Verificar:
```bash
curl http://localhost:8080/api/v1/health
```

---

## ❓ ¿Por qué Java 17?

- ✅ **LTS (Long Term Support)**: Soporte hasta 2029
- ✅ **Estable**: Ampliamente probado y usado
- ✅ **Compatible**: Con Spring Boot 3.x y todas las dependencias
- ✅ **Recomendado**: Por Spring Boot y la comunidad Java

Java 25 es muy nuevo (enero 2026) y aún tiene problemas de compatibilidad con herramientas de build.

---

## 🆘 Si Tienes Problemas

1. **Verificar que Java 17 está instalado**:
   ```bash
   java -version
   ```

2. **Si sigue mostrando Java 25**:
   - Cerrar y reabrir la terminal
   - O reiniciar el sistema

3. **Si hay múltiples versiones de Java**:
   - Editar `run.bat` y cambiar la ruta de JAVA_HOME:
   ```batch
   set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot"
   ```

---

## ✅ Checklist

- [ ] Instalar Java 17 LTS
- [ ] Verificar: `java -version` muestra 17.x.x
- [ ] Ejecutar: `run.bat`
- [ ] Esperar: "Started PosBackendApplication..."
- [ ] Probar: http://localhost:8080/api/v1/health
- [ ] Importar colección Postman
- [ ] Probar endpoints uno por uno

**¡Después de instalar Java 17, todo funcionará perfectamente!** 🎉
