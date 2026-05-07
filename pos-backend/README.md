# POS Backend - Sistema de Punto de Venta

Sistema backend REST API para un punto de venta (POS) de supermercado, implementado con Java 17 y Spring Boot 3.x siguiendo arquitectura hexagonal.

## 🏗️ Arquitectura

El proyecto sigue el patrón **Hexagonal (Ports & Adapters)** con las siguientes capas:

```
├── domain/              # Núcleo del negocio
│   ├── model/          # Entidades y Value Objects
│   ├── port/           # Interfaces (puertos)
│   └── service/        # Servicios de dominio
├── application/        # Casos de uso
│   ├── usecase/       # Implementación de casos de uso
│   └── exception/     # Excepciones de aplicación
└── infrastructure/     # Adaptadores
    ├── adapter/
    │   ├── in/rest/   # Controladores REST
    │   └── out/persistence/ # Repositorios JPA
    └── config/        # Configuración Spring
```

## 🚀 Tecnologías

- **Java 17**
- **Spring Boot 3.3.5**
- **Spring Data JPA** + Hibernate
- **H2** (desarrollo/testing) / **PostgreSQL** (producción)
- **Jakarta Bean Validation**
- **SpringDoc OpenAPI** (Swagger UI)
- **JUnit 5** + **Mockito** (testing)
- **Maven** (build)

## 📋 Requisitos Previos

- Java 17 o superior
- Maven 3.6+ (o usar el wrapper incluido)
- PostgreSQL 12+ (para producción)

## 🔧 Configuración

### Base de Datos

#### Desarrollo (H2 en memoria)
No requiere configuración adicional. Se usa automáticamente.

#### Producción (PostgreSQL)
Editar `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/posdb
spring.datasource.username=tu_usuario
spring.datasource.password=tu_password
```

Crear la base de datos:
```sql
CREATE DATABASE posdb;
```

### Propiedades Configurables

```properties
# Tasa de impuesto (IGV/IVA)
pos.impuesto.tasa=0.19

# Paginación
pos.paginacion.size-por-defecto=20
pos.paginacion.size-maximo=100
```

## 🏃 Ejecución

### Compilar el proyecto
```bash
mvn clean compile
```

### Ejecutar tests
```bash
mvn test
```

### Ejecutar la aplicación
```bash
mvn spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8080`

### Generar JAR ejecutable
```bash
mvn clean package
java -jar target/pos-backend-1.0.0.jar
```

## 📚 Documentación API

Una vez iniciada la aplicación, acceder a:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

## 🔌 Endpoints Principales

### Productos
```
GET    /api/v1/productos              # Listar productos (paginado)
GET    /api/v1/productos/{sku}        # Obtener producto por SKU
POST   /api/v1/productos              # Crear producto
PUT    /api/v1/productos/{sku}        # Actualizar producto
```

### Ventas
```
POST   /api/v1/ventas                 # Crear venta
GET    /api/v1/ventas/{id}            # Obtener venta
POST   /api/v1/ventas/{id}/items      # Agregar item
DELETE /api/v1/ventas/{id}/items/{itemId} # Eliminar item
POST   /api/v1/ventas/{id}/confirmar  # Confirmar venta
POST   /api/v1/ventas/{id}/cancelar   # Cancelar venta
```

### Pagos
```
POST   /api/v1/ventas/{ventaId}/pagos # Registrar pago
```

### Health
```
GET    /api/v1/health                 # Estado del sistema
```

## 📊 Flujo de Venta

1. **Crear venta** (estado: ABIERTA)
   ```json
   POST /api/v1/ventas
   {
     "items": [
       {"sku": "PROD-001", "cantidad": 2}
     ],
     "descuentoPct": 10.0
   }
   ```

2. **Agregar/Eliminar items** (opcional)
   ```json
   POST /api/v1/ventas/{id}/items
   {
     "sku": "PROD-002",
     "cantidad": 1
   }
   ```

3. **Confirmar venta** (verifica stock, estado: CONFIRMADA)
   ```
   POST /api/v1/ventas/{id}/confirmar
   ```

4. **Registrar pago** (decrementa stock, estado: PAGADA)
   ```json
   POST /api/v1/ventas/{id}/pagos
   {
     "montoRecibido": 150.00
   }
   ```

## 🧪 Testing

### Ejecutar todos los tests
```bash
mvn test
```

### Ejecutar tests de integración
```bash
mvn test -Dtest=*IntegrationTest
```

### Generar reporte de cobertura (JaCoCo)
```bash
mvn verify
```

El reporte estará en: `target/site/jacoco/index.html`

### Objetivos de Cobertura
- **Cobertura general**: ≥ 80%
- **Capa de servicio**: ≥ 90%

## 🗄️ Modelo de Datos

### Producto
- `id` (UUID)
- `sku` (String, único)
- `nombre` (String)
- `descripcion` (String, opcional)
- `precioUnitario` (BigDecimal)
- `stock` (Integer)
- `activo` (Boolean)

### Venta
- `id` (UUID)
- `items` (List<ItemVenta>)
- `estado` (ABIERTA | CONFIRMADA | PAGADA | CANCELADA)
- `descuentoPct` (BigDecimal)
- `totalBruto`, `totalDescuentos`, `totalImpuestos`, `totalFinal` (BigDecimal)
- `creadoEn`, `actualizadoEn` (LocalDateTime)

### ItemVenta
- `id` (UUID)
- `sku` (String)
- `nombreProducto` (String, snapshot)
- `precioUnitario` (BigDecimal, snapshot)
- `cantidad` (Integer)
- `subtotal` (BigDecimal)

### Pago
- `id` (UUID)
- `ventaId` (UUID)
- `metodoPago` (EFECTIVO | TARJETA_CREDITO | TARJETA_DEBITO | TRANSFERENCIA)
- `monto` (BigDecimal)
- `vuelto` (BigDecimal)
- `registradoEn` (LocalDateTime)

## 🔐 Reglas de Negocio

### Productos
- SKU único en el catálogo
- Precio unitario > 0
- Stock ≥ 0

### Ventas
- Estado inicial: ABIERTA
- Transiciones válidas:
  - ABIERTA → CONFIRMADA (confirmar)
  - ABIERTA → CANCELADA (cancelar)
  - CONFIRMADA → PAGADA (pagar)
  - CONFIRMADA → CANCELADA (cancelar)
- Solo se pueden modificar items en estado ABIERTA
- Descuento: 0-100%

### Pagos
- Solo ventas CONFIRMADAS pueden ser pagadas
- Monto ≥ Total de la venta
- Vuelto = Monto - Total
- Al pagar, se decrementa el stock

### Cálculos
- `totalBruto` = Σ(precioUnitario × cantidad)
- `totalDescuentos` = totalBruto × (descuentoPct / 100)
- `totalNeto` = totalBruto - totalDescuentos
- `totalImpuestos` = totalNeto × tasaImpuesto
- `totalFinal` = totalNeto + totalImpuestos

Todos los cálculos usan `BigDecimal` con escala 2 y redondeo `HALF_UP`.

## 📝 Ejemplos de Uso

### Crear un producto
```bash
curl -X POST http://localhost:8080/api/v1/productos \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "COCA-500",
    "nombre": "Coca Cola 500ml",
    "descripcion": "Bebida gaseosa",
    "precioUnitario": 3.50,
    "stock": 100
  }'
```

### Crear una venta
```bash
curl -X POST http://localhost:8080/api/v1/ventas \
  -H "Content-Type: application/json" \
  -d '{
    "items": [
      {"sku": "COCA-500", "cantidad": 2}
    ],
    "descuentoPct": 0
  }'
```

## 🐛 Troubleshooting

### Error: "SKU duplicado"
- Verificar que el SKU no exista en la base de datos
- Los SKUs son únicos en el sistema

### Error: "Stock insuficiente"
- Verificar el stock disponible del producto
- El stock se verifica al confirmar la venta

### Error: "Estado de venta inválido"
- Verificar el estado actual de la venta
- Solo ciertas transiciones de estado son permitidas

## 📄 Licencia

Este proyecto es parte de un workshop educativo sobre Spec-Driven Development (SDD).

## 👥 Contribución

Este es un proyecto educativo. Para contribuir:
1. Fork el repositorio
2. Crear una rama feature
3. Commit los cambios
4. Push a la rama
5. Crear un Pull Request

## 📞 Soporte

Para preguntas o issues, crear un issue en el repositorio del proyecto.
