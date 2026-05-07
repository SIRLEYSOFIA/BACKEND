# 🚀 Instrucciones para Ejecutar y Probar el Proyecto

## Opción 1: Usar IntelliJ IDEA (RECOMENDADO)

### Paso 1: Abrir el Proyecto
1. Abrir IntelliJ IDEA
2. Click en **File → Open**
3. Navegar a `d:\Codificación\pos-backend`
4. Seleccionar la carpeta y click en **OK**

### Paso 2: Esperar Descarga de Dependencias
- IntelliJ detectará automáticamente que es un proyecto Maven
- En la esquina inferior derecha verás "Importing Maven projects..."
- Esperar a que termine (puede tomar 2-5 minutos la primera vez)
- Verás un mensaje "Maven projects need to be imported" → Click en **Import**

### Paso 3: Ejecutar la Aplicación
1. Navegar a `src/main/java/com/pos/backend/PosBackendApplication.java`
2. Click derecho en el archivo
3. Seleccionar **Run 'PosBackendApplication'**
4. Esperar a que aparezca en la consola:
   ```
   Started PosBackendApplication in X.XXX seconds
   ```

### Paso 4: Verificar que Funciona
Abrir navegador y visitar:
- http://localhost:8080/api/v1/health
- Deberías ver: `{"status":"UP","timestamp":"..."}`

---

## Opción 2: Usar VS Code

### Paso 1: Instalar Extensiones
1. Abrir VS Code
2. Ir a Extensions (Ctrl+Shift+X)
3. Instalar:
   - **Extension Pack for Java** (Microsoft)
   - **Spring Boot Extension Pack** (VMware)

### Paso 2: Abrir el Proyecto
1. **File → Open Folder**
2. Seleccionar `d:\Codificación\pos-backend`
3. Esperar a que se descarguen las dependencias Maven

### Paso 3: Ejecutar
1. Abrir `src/main/java/com/pos/backend/PosBackendApplication.java`
2. Verás un botón **Run** arriba del método `main`
3. Click en **Run**
4. O presionar **F5**

---

## Opción 3: Usar Eclipse

### Paso 1: Importar Proyecto
1. Abrir Eclipse
2. **File → Import → Maven → Existing Maven Projects**
3. Click **Next**
4. **Root Directory**: Navegar a `d:\Codificación\pos-backend`
5. Click **Finish**

### Paso 2: Ejecutar
1. Click derecho en el proyecto
2. **Run As → Spring Boot App**

---

## 📦 Probar con Postman

### Paso 1: Importar Colección
1. Abrir Postman
2. Click en **Import**
3. Seleccionar el archivo: `d:\Codificación\pos-backend\POS-Backend-API.postman_collection.json`
4. Click **Import**

### Paso 2: Crear Environment (Opcional)
1. Click en **Environments** (icono de ojo)
2. Click **Add**
3. Nombre: `POS Local`
4. Agregar variables:
   - `baseUrl`: `http://localhost:8080`
   - `ventaId`: (se llenará automáticamente)

### Paso 3: Ejecutar Requests en Orden

#### 🏥 1. Health Check
```
GET http://localhost:8080/api/v1/health
```
**Resultado esperado**: `{"status":"UP",...}`

#### 📦 2. Crear Productos
Ejecutar en orden:
1. **Productos → 1. Crear Producto - Coca Cola**
2. **Productos → 2. Crear Producto - Pan**
3. **Productos → 3. Crear Producto - Leche**

**Resultado esperado**: Status 201, producto creado con ID

#### 📋 3. Listar Productos
```
GET http://localhost:8080/api/v1/productos
```
**Resultado esperado**: Lista con los 3 productos creados

#### 🛒 4. Flujo Completo de Venta
Ejecutar en orden (carpeta "Ventas - Flujo Completo"):
1. **1. Crear Venta** → Guarda el `ventaId` automáticamente
2. **2. Obtener Venta** → Verifica que está en estado ABIERTA
3. **3. Agregar Item a Venta** → Agrega leche
4. **4. Confirmar Venta** → Cambia a estado CONFIRMADA
5. **5. Registrar Pago** → Cambia a estado PAGADA

**Resultado esperado**: 
- Venta creada con 2 Coca Colas + 1 Pan
- Se agrega 1 Leche
- Total calculado con impuestos (19%)
- Vuelto calculado correctamente

#### 💰 5. Venta con Descuento
Ejecutar carpeta "Ventas - Con Descuento":
1. Crear venta con 5 Coca Colas y 10% descuento
2. Confirmar
3. Pagar

**Verificar**:
- `totalBruto`: 17.50 (5 × 3.50)
- `totalDescuentos`: 1.75 (10% de 17.50)
- `totalImpuestos`: 2.99 (19% de 15.75)
- `totalFinal`: 18.74

#### ❌ 6. Cancelar Venta
Ejecutar carpeta "Ventas - Cancelación":
1. Crear venta
2. Cancelar venta

**Resultado esperado**: Estado cambia a CANCELADA

#### 🚫 7. Casos de Error
Ejecutar carpeta "Casos de Error":
1. **Producto No Encontrado** → 404
2. **SKU Duplicado** → 409
3. **Precio Inválido** → 422
4. **Stock Insuficiente** → Crear venta OK, pero al confirmar → 422

---

## 🧪 Ejecutar Tests (Opcional)

### Desde IntelliJ IDEA:
1. Click derecho en `src/test/java`
2. **Run 'All Tests'**

### Desde VS Code:
1. Abrir Testing panel (icono de matraz)
2. Click en **Run All Tests**

### Desde Eclipse:
1. Click derecho en el proyecto
2. **Run As → JUnit Test**

---

## 📊 Verificar Resultados

### Swagger UI
Abrir en navegador:
```
http://localhost:8080/swagger-ui.html
```

Aquí puedes:
- Ver todos los endpoints documentados
- Probar cada endpoint directamente desde el navegador
- Ver los esquemas de request/response

### H2 Console (Base de Datos)
```
http://localhost:8080/h2-console
```

Configuración:
- **JDBC URL**: `jdbc:h2:mem:posdb`
- **User Name**: `sa`
- **Password**: (dejar vacío)

Queries útiles:
```sql
-- Ver todos los productos
SELECT * FROM productos;

-- Ver todas las ventas
SELECT * FROM ventas;

-- Ver items de ventas
SELECT * FROM items_venta;

-- Ver pagos
SELECT * FROM pagos;

-- Ver venta completa con items
SELECT v.*, i.* 
FROM ventas v 
LEFT JOIN items_venta i ON v.id = i.venta_id;
```

---

## 🔍 Troubleshooting

### Error: "Port 8080 is already in use"
**Solución**: Cambiar el puerto en `application.properties`:
```properties
server.port=8081
```

### Error: "Cannot resolve symbol 'SpringBootApplication'"
**Solución**: 
1. Click derecho en el proyecto
2. **Maven → Reload Project**

### Error: "No tests found"
**Solución**: 
1. Verificar que JUnit está en el classpath
2. **Maven → Reimport**

### La aplicación no inicia
**Verificar**:
1. Java 17+ está instalado: `java -version`
2. No hay errores en la consola
3. El puerto 8080 está libre

---

## 📝 Ejemplos de Requests con cURL

### Crear Producto
```bash
curl -X POST http://localhost:8080/api/v1/productos \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "COCA-500",
    "nombre": "Coca Cola 500ml",
    "precioUnitario": 3.50,
    "stock": 100
  }'
```

### Crear Venta
```bash
curl -X POST http://localhost:8080/api/v1/ventas \
  -H "Content-Type: application/json" \
  -d '{
    "items": [{"sku": "COCA-500", "cantidad": 2}],
    "descuentoPct": 0
  }'
```

### Confirmar Venta
```bash
curl -X POST http://localhost:8080/api/v1/ventas/{ventaId}/confirmar
```

### Pagar Venta
```bash
curl -X POST http://localhost:8080/api/v1/ventas/{ventaId}/pagos \
  -H "Content-Type: application/json" \
  -d '{"montoRecibido": 10.00}'
```

---

## ✅ Checklist de Pruebas

- [ ] Health check funciona
- [ ] Crear 3 productos diferentes
- [ ] Listar productos con paginación
- [ ] Obtener producto por SKU
- [ ] Actualizar producto
- [ ] Crear venta con múltiples items
- [ ] Agregar item a venta abierta
- [ ] Confirmar venta
- [ ] Pagar venta
- [ ] Verificar cálculo de totales
- [ ] Verificar cálculo de vuelto
- [ ] Crear venta con descuento
- [ ] Cancelar venta
- [ ] Probar error 404 (producto no existe)
- [ ] Probar error 409 (SKU duplicado)
- [ ] Probar error 422 (validación)
- [ ] Verificar que stock se decrementa al pagar
- [ ] Verificar estados de venta (ABIERTA → CONFIRMADA → PAGADA)

---

## 🎯 Flujo de Prueba Recomendado

1. **Iniciar aplicación**
2. **Health check** → Verificar que está UP
3. **Crear 3 productos** → Coca Cola, Pan, Leche
4. **Listar productos** → Verificar que aparecen los 3
5. **Crear venta** → 2 Coca Colas + 1 Pan
6. **Agregar item** → 1 Leche
7. **Obtener venta** → Verificar totales calculados
8. **Confirmar venta** → Verificar cambio de estado
9. **Pagar venta** → Verificar vuelto y estado PAGADA
10. **Verificar stock** → Obtener productos y ver stock decrementado
11. **Crear venta con descuento** → Verificar cálculos
12. **Crear y cancelar venta** → Verificar estado CANCELADA
13. **Probar casos de error** → 404, 409, 422

---

## 📞 Soporte

Si encuentras algún problema:
1. Verificar que Java 17+ está instalado
2. Verificar que el puerto 8080 está libre
3. Revisar la consola de la aplicación para errores
4. Verificar que las dependencias Maven se descargaron correctamente

**¡Listo para probar!** 🚀
