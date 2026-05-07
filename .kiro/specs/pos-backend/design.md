# Documento de Diseño Técnico — POS Backend

## Introducción

Este documento describe el diseño técnico del backend del sistema POS. Define la arquitectura, la estructura de capas, los contratos de API, los modelos de dominio y las decisiones de diseño. No contiene código fuente; sirve como guía estructural para la implementación.

---

## 1. Arquitectura General

### 1.1 Patrón Arquitectónico: Hexagonal (Ports & Adapters)

El sistema se organiza en tres zonas concéntricas:

```
┌─────────────────────────────────────────────────────────┐
│                    ADAPTADORES (Infraestructura)         │
│  ┌───────────────────────────────────────────────────┐  │
│  │                  PUERTOS (Interfaces)              │  │
│  │  ┌─────────────────────────────────────────────┐  │  │
│  │  │              DOMINIO (Core)                  │  │  │
│  │  │  Entidades · Servicios · Value Objects       │  │  │
│  │  └─────────────────────────────────────────────┘  │  │
│  │  Puertos de Entrada  │  Puertos de Salida          │  │
│  └───────────────────────────────────────────────────┘  │
│  Adaptadores REST  │  Adaptadores JPA / Repositorios    │
└─────────────────────────────────────────────────────────┘
```

**Zona de Dominio (Core):**
- Entidades de negocio: `Producto`, `Venta`, `ItemVenta`, `Pago`
- Servicios de dominio: lógica de cálculo de totales, transiciones de estado
- Value Objects: `Dinero`, `Cantidad`, `SKU`, `EstadoVenta`, `MetodoPago`
- Puertos de entrada (interfaces que el dominio expone): `GestionProductoUseCase`, `GestionVentaUseCase`, `ProcesarPagoUseCase`
- Puertos de salida (interfaces que el dominio requiere): `ProductoRepository`, `VentaRepository`, `PagoRepository`

**Zona de Aplicación:**
- Casos de uso (implementan los puertos de entrada)
- Orquestación de entidades de dominio
- Manejo de transacciones

**Zona de Infraestructura (Adaptadores):**
- Adaptador REST: controladores Spring MVC, DTOs de request/response, mappers
- Adaptador de Persistencia: implementaciones JPA de los repositorios
- Configuración de Spring Boot, beans, seguridad básica

### 1.2 Principios de Diseño

- **Inversión de Dependencias (DIP):** El dominio no depende de infraestructura. Los adaptadores dependen del dominio.
- **Responsabilidad Única (SRP):** Cada clase tiene una única razón para cambiar.
- **Abierto/Cerrado (OCP):** Nuevos métodos de pago o tipos de descuento se agregan sin modificar el núcleo.
- **Separación de DTOs:** Los objetos de transferencia de datos (request/response) nunca entran al dominio.

---

## 2. Estructura de Paquetes

```
com.pos.backend
├── domain
│   ├── model
│   │   ├── Producto.java
│   │   ├── Venta.java
│   │   ├── ItemVenta.java
│   │   ├── Pago.java
│   │   └── vo
│   │       ├── Dinero.java
│   │       ├── Cantidad.java
│   │       ├── SKU.java
│   │       ├── EstadoVenta.java
│   │       └── MetodoPago.java
│   ├── port
│   │   ├── in
│   │   │   ├── GestionProductoUseCase.java
│   │   │   ├── GestionVentaUseCase.java
│   │   │   └── ProcesarPagoUseCase.java
│   │   └── out
│   │       ├── ProductoRepository.java
│   │       ├── VentaRepository.java
│   │       └── PagoRepository.java
│   └── service
│       ├── CalculadorTotalesService.java
│       └── GestorEstadoVentaService.java
├── application
│   ├── usecase
│   │   ├── GestionProductoUseCaseImpl.java
│   │   ├── GestionVentaUseCaseImpl.java
│   │   └── ProcesarPagoUseCaseImpl.java
│   └── exception
│       ├── ProductoNoEncontradoException.java
│       ├── VentaNoEncontradaException.java
│       ├── StockInsuficienteException.java
│       ├── EstadoVentaInvalidoException.java
│       └── PagoInsuficienteException.java
├── infrastructure
│   ├── adapter
│   │   ├── in
│   │   │   └── rest
│   │   │       ├── ProductoController.java
│   │   │       ├── VentaController.java
│   │   │       ├── PagoController.java
│   │   │       └── HealthController.java
│   │   └── out
│   │       └── persistence
│   │           ├── ProductoJpaRepository.java
│   │           ├── VentaJpaRepository.java
│   │           ├── PagoJpaRepository.java
│   │           └── entity
│   │               ├── ProductoEntity.java
│   │               ├── VentaEntity.java
│   │               ├── ItemVentaEntity.java
│   │               └── PagoEntity.java
│   └── config
│       ├── BeanConfig.java
│       └── ExceptionHandlerConfig.java
└── shared
    └── mapper
        ├── ProductoMapper.java
        ├── VentaMapper.java
        └── PagoMapper.java
```

---

## 3. Modelos de Dominio

### 3.1 Producto

| Campo          | Tipo     | Restricciones                        |
|----------------|----------|--------------------------------------|
| `sku`          | `SKU`    | Único, no nulo, formato alfanumérico |
| `nombre`       | `String` | No nulo, no vacío, máx. 200 chars    |
| `descripcion`  | `String` | Opcional, máx. 500 chars             |
| `precioUnitario` | `Dinero` | Mayor a 0                          |
| `stock`        | `int`    | Mayor o igual a 0                    |
| `activo`       | `boolean`| Por defecto `true`                   |

### 3.2 Venta

| Campo            | Tipo            | Restricciones                          |
|------------------|-----------------|----------------------------------------|
| `id`             | `UUID`          | Generado automáticamente               |
| `items`          | `List<ItemVenta>` | Al menos 1 ítem al confirmar         |
| `estado`         | `EstadoVenta`   | `ABIERTA` al crear                     |
| `descuentoPct`   | `BigDecimal`    | Entre 0 y 100, por defecto 0           |
| `totalBruto`     | `Dinero`        | Calculado, no nulo                     |
| `totalDescuentos`| `Dinero`        | Calculado, no nulo                     |
| `totalImpuestos` | `Dinero`        | Calculado, no nulo                     |
| `totalFinal`     | `Dinero`        | Calculado, mayor o igual a 0           |
| `creadoEn`       | `Instant`       | Generado automáticamente               |
| `actualizadoEn`  | `Instant`       | Actualizado en cada modificación       |

### 3.3 ItemVenta

| Campo          | Tipo       | Restricciones                  |
|----------------|------------|--------------------------------|
| `id`           | `UUID`     | Generado automáticamente       |
| `sku`          | `SKU`      | Referencia a Producto existente|
| `nombreProducto`| `String`  | Snapshot del nombre al agregar |
| `precioUnitario`| `Dinero`  | Snapshot del precio al agregar |
| `cantidad`     | `Cantidad` | Mayor a 0                      |
| `subtotal`     | `Dinero`   | Calculado: precio × cantidad   |

### 3.4 Pago

| Campo        | Tipo          | Restricciones                    |
|--------------|---------------|----------------------------------|
| `id`         | `UUID`        | Generado automáticamente         |
| `ventaId`    | `UUID`        | Referencia a Venta existente     |
| `metodoPago` | `MetodoPago`  | Uno de los valores aceptados     |
| `monto`      | `Dinero`      | Mayor o igual al Total_Final     |
| `vuelto`     | `Dinero`      | monto - Total_Final, mínimo 0    |
| `registradoEn`| `Instant`    | Generado automáticamente         |

### 3.5 Ciclo de Vida de la Venta (Máquina de Estados)

```
  [ABIERTA] ──── confirmar() ────► [CONFIRMADA] ──── pagar() ────► [PAGADA]
      │                                  │
      └──── cancelar() ────► [CANCELADA] ┘
```

Transiciones válidas:
- `ABIERTA` → `CONFIRMADA`: vía `POST /ventas/{id}/confirmar`
- `ABIERTA` → `CANCELADA`: vía `POST /ventas/{id}/cancelar`
- `CONFIRMADA` → `PAGADA`: vía `POST /ventas/{id}/pagos`
- `CONFIRMADA` → `CANCELADA`: vía `POST /ventas/{id}/cancelar`

Transiciones inválidas (retornan HTTP 422):
- Cualquier transición desde `PAGADA`
- Cualquier transición desde `CANCELADA`
- `CONFIRMADA` → `ABIERTA`

---

## 4. Contratos de API REST

### 4.1 Convenciones Generales

- **Base URL:** `/api/v1`
- **Formato:** JSON (`Content-Type: application/json`)
- **Identificadores:** UUID v4
- **Fechas:** ISO 8601 (`2024-01-15T10:30:00Z`)
- **Montos:** `BigDecimal` con 2 decimales como `String` en JSON (ej: `"150.00"`)
- **Paginación:** parámetros `page` (0-indexed) y `size` (por defecto 20)

### 4.2 Estructura de Respuesta de Error

```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 422,
  "error": "Unprocessable Entity",
  "message": "El stock del producto SKU-001 es insuficiente. Disponible: 3, Solicitado: 5",
  "path": "/api/v1/ventas/abc-123/confirmar",
  "errors": []
}
```

Para errores de validación múltiple, el campo `errors` contiene:
```json
{
  "errors": [
    { "field": "precioUnitario", "message": "debe ser mayor que 0" },
    { "field": "nombre", "message": "no debe estar vacío" }
  ]
}
```

---

### 4.3 Endpoints de Productos

#### `GET /api/v1/productos`

**Descripción:** Lista todos los productos del catálogo con paginación.

**Query Params:**
| Parámetro | Tipo    | Requerido | Por defecto | Descripción              |
|-----------|---------|-----------|-------------|--------------------------|
| `page`    | integer | No        | 0           | Número de página         |
| `size`    | integer | No        | 20          | Elementos por página     |

**Response 200:**
```json
{
  "content": [
    {
      "sku": "PROD-001",
      "nombre": "Coca Cola 500ml",
      "descripcion": "Bebida gaseosa",
      "precioUnitario": "3.50",
      "stock": 100,
      "activo": true
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

---

#### `GET /api/v1/productos/{sku}`

**Descripción:** Obtiene un producto por su SKU.

**Path Params:** `sku` — SKU del producto.

**Response 200:**
```json
{
  "sku": "PROD-001",
  "nombre": "Coca Cola 500ml",
  "descripcion": "Bebida gaseosa",
  "precioUnitario": "3.50",
  "stock": 100,
  "activo": true
}
```

**Response 404:** Error estándar con mensaje descriptivo.

---

#### `POST /api/v1/productos`

**Descripción:** Crea un nuevo producto en el catálogo.

**Request Body:**
```json
{
  "sku": "PROD-001",
  "nombre": "Coca Cola 500ml",
  "descripcion": "Bebida gaseosa",
  "precioUnitario": "3.50",
  "stock": 100
}
```

**Validaciones:**
- `sku`: requerido, alfanumérico con guiones, máx. 50 chars
- `nombre`: requerido, máx. 200 chars
- `precioUnitario`: requerido, mayor a 0
- `stock`: requerido, mayor o igual a 0

**Response 201:** Objeto Producto creado.
**Response 409:** SKU ya existe.
**Response 422:** Errores de validación.

---

#### `PUT /api/v1/productos/{sku}`

**Descripción:** Actualiza un producto existente.

**Request Body:** Mismo esquema que `POST /api/v1/productos` (sin `sku`).

**Response 200:** Objeto Producto actualizado.
**Response 404:** Producto no encontrado.
**Response 422:** Errores de validación.

---

### 4.4 Endpoints de Ventas

#### `POST /api/v1/ventas`

**Descripción:** Crea una nueva venta en estado `ABIERTA`.

**Request Body:**
```json
{
  "items": [
    {
      "sku": "PROD-001",
      "cantidad": 2
    }
  ],
  "descuentoPct": 10.00
}
```

**Validaciones:**
- `items`: requerido, al menos 1 elemento
- `items[].sku`: requerido, debe existir en el catálogo
- `items[].cantidad`: requerido, mayor a 0
- `descuentoPct`: opcional, entre 0 y 100, por defecto 0

**Response 201:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "estado": "ABIERTA",
  "items": [
    {
      "id": "660e8400-e29b-41d4-a716-446655440001",
      "sku": "PROD-001",
      "nombreProducto": "Coca Cola 500ml",
      "precioUnitario": "3.50",
      "cantidad": 2,
      "subtotal": "7.00"
    }
  ],
  "descuentoPct": "10.00",
  "totalBruto": "7.00",
  "totalDescuentos": "0.70",
  "totalImpuestos": "1.13",
  "totalFinal": "7.43",
  "creadoEn": "2024-01-15T10:30:00Z",
  "actualizadoEn": "2024-01-15T10:30:00Z"
}
```

---

#### `GET /api/v1/ventas/{id}`

**Descripción:** Obtiene una venta por su identificador.

**Response 200:** Objeto Venta completo (mismo esquema que el response de creación).
**Response 404:** Venta no encontrada.

---

#### `POST /api/v1/ventas/{id}/items`

**Descripción:** Agrega un ítem a una venta abierta.

**Request Body:**
```json
{
  "sku": "PROD-002",
  "cantidad": 3
}
```

**Response 200:** Objeto Venta actualizado con el nuevo ítem y totales recalculados.
**Response 404:** Venta no encontrada.
**Response 422:** Venta no está en estado `ABIERTA`, SKU no existe, o cantidad inválida.

---

#### `DELETE /api/v1/ventas/{id}/items/{itemId}`

**Descripción:** Elimina un ítem de una venta abierta.

**Response 200:** Objeto Venta actualizado con totales recalculados.
**Response 404:** Venta o ítem no encontrado.
**Response 422:** Venta no está en estado `ABIERTA`.

---

#### `POST /api/v1/ventas/{id}/confirmar`

**Descripción:** Confirma una venta, verificando stock disponible.

**Response 200:** Objeto Venta con estado `CONFIRMADA`.
**Response 404:** Venta no encontrada.
**Response 422:** Stock insuficiente o estado inválido.

---

#### `POST /api/v1/ventas/{id}/cancelar`

**Descripción:** Cancela una venta en estado `ABIERTA` o `CONFIRMADA`.

**Response 200:** Objeto Venta con estado `CANCELADA`.
**Response 404:** Venta no encontrada.
**Response 422:** Estado inválido para cancelar.

---

### 4.5 Endpoints de Pagos

#### `POST /api/v1/ventas/{id}/pagos`

**Descripción:** Registra el pago de una venta confirmada.

**Request Body:**
```json
{
  "metodoPago": "EFECTIVO",
  "monto": "10.00"
}
```

**Validaciones:**
- `metodoPago`: requerido, uno de `EFECTIVO`, `TARJETA_CREDITO`, `TARJETA_DEBITO`, `TRANSFERENCIA`
- `monto`: requerido, mayor a 0

**Response 201:**
```json
{
  "id": "770e8400-e29b-41d4-a716-446655440002",
  "ventaId": "550e8400-e29b-41d4-a716-446655440000",
  "metodoPago": "EFECTIVO",
  "monto": "10.00",
  "vuelto": "2.57",
  "registradoEn": "2024-01-15T10:35:00Z"
}
```

**Response 404:** Venta no encontrada.
**Response 422:** Venta no confirmada, monto insuficiente, o método de pago inválido.

---

### 4.6 Endpoint de Salud

#### `GET /api/v1/health`

**Response 200:**
```json
{
  "status": "UP",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

---

## 5. Lógica de Cálculo de Totales

### 5.1 Fórmulas

```
Total_Bruto     = Σ (precioUnitario_i × cantidad_i)
Total_Descuentos = Total_Bruto × (descuentoPct / 100)
Total_Neto      = Total_Bruto - Total_Descuentos
Total_Impuestos = Total_Neto × tasa_impuesto          (ej: IGV = 0.18)
Total_Final     = Total_Neto + Total_Impuestos
```

### 5.2 Precisión Numérica

- Todos los cálculos monetarios usan `BigDecimal` con `RoundingMode.HALF_UP`.
- El resultado final se redondea a 2 decimales.
- La tasa de impuesto es configurable vía `application.properties` (`pos.impuesto.tasa=0.18`).

### 5.3 Snapshot de Precios

Al agregar un `ItemVenta`, el sistema captura el `precioUnitario` y `nombreProducto` del Producto en ese momento. Cambios posteriores al Producto no afectan ventas ya creadas.

---

## 6. Gestión de Stock

### 6.1 Flujo de Stock

```
Creación de Venta    → Stock sin cambios
Confirmación         → Stock reservado (no decrementado aún)
Pago                 → Stock decrementado definitivamente
Cancelación (ABIERTA)  → Sin efecto en stock
Cancelación (CONFIRMADA) → Reserva liberada (stock restaurado)
```

### 6.2 Concurrencia

Para evitar condiciones de carrera en la verificación y reserva de stock, se utiliza bloqueo optimista (`@Version` en la entidad `ProductoEntity`). Si ocurre un conflicto de versión, la operación retorna HTTP 409.

---

## 7. Manejo de Excepciones

| Excepción                     | HTTP Status | Descripción                                      |
|-------------------------------|-------------|--------------------------------------------------|
| `ProductoNoEncontradoException` | 404       | SKU no existe en el catálogo                     |
| `VentaNoEncontradaException`  | 404         | ID de venta no existe                            |
| `StockInsuficienteException`  | 422         | Stock disponible menor a cantidad solicitada     |
| `EstadoVentaInvalidoException`| 422         | Transición de estado no permitida                |
| `PagoInsuficienteException`   | 422         | Monto de pago menor al Total_Final               |
| `SkuDuplicadoException`       | 409         | SKU ya existe al crear un producto               |
| `MethodArgumentNotValidException` | 422    | Errores de validación de Bean Validation         |
| `Exception` (genérica)        | 500         | Error interno no controlado                      |

El manejo centralizado se implementa con `@RestControllerAdvice`.

---

## 8. Tecnologías y Dependencias

| Componente          | Tecnología                          |
|---------------------|-------------------------------------|
| Framework           | Spring Boot 3.x                     |
| Persistencia        | Spring Data JPA + Hibernate         |
| Base de datos       | PostgreSQL (producción), H2 (tests) |
| Validación          | Jakarta Bean Validation (Hibernate Validator) |
| Mapeo de objetos    | MapStruct                           |
| Documentación API   | SpringDoc OpenAPI (Swagger UI)      |
| Testing unitario    | JUnit 5 + Mockito                   |
| Property-Based Testing | jqwik                            |
| Build               | Maven                               |
| Contenedores        | Docker + Docker Compose             |

---

## 9. Propiedades de Corrección y Estrategia de Testing

### 9.1 Propiedades para Property-Based Testing (jqwik)

Las siguientes propiedades se implementan como tests con jqwik, generando entradas arbitrarias:

| Propiedad                        | Tipo          | Descripción                                                                 |
|----------------------------------|---------------|-----------------------------------------------------------------------------|
| Aditividad del cálculo           | Invariante    | Total_Final = Σ(precio_i × cant_i) × (1 - desc%) × (1 + tasa)             |
| Round-trip Producto crear/leer   | Round-trip    | Crear producto → leer por SKU → datos idénticos                             |
| Consistencia de inventario       | Invariante    | Stock post-pago = stock_inicial - Σ(cantidad_i)                             |
| Reversibilidad de stock          | Round-trip    | Confirmar → cancelar → stock igual al inicial                               |
| No negatividad de totales        | Invariante    | Total_Final ≥ 0 para cualquier combinación válida                           |
| Idempotencia de ítems            | Idempotencia  | Agregar ítem → eliminar ítem → Total_Final igual al previo                  |
| Unicidad de SKU                  | Invariante    | No existen dos productos con el mismo SKU en el catálogo                    |

### 9.2 Tests de Integración

Para comportamientos que no varían con la entrada (flujos de estado, configuración de endpoints), se usan tests de integración con Spring Boot Test + H2:

- Flujo completo: crear venta → confirmar → pagar
- Flujo de cancelación desde cada estado válido
- Validación de respuestas HTTP y estructura JSON
- Endpoint de salud

### 9.3 Tests Unitarios

- `CalculadorTotalesService`: casos límite (descuento 0%, 100%, precio mínimo)
- `GestorEstadoVentaService`: todas las transiciones válidas e inválidas
- Mappers: conversión dominio ↔ DTO ↔ entidad JPA

---

## 10. Configuración de la Aplicación

### 10.1 Propiedades Configurables (`application.properties`)

```
pos.impuesto.tasa=0.18
pos.paginacion.size-por-defecto=20
pos.paginacion.size-maximo=100
spring.datasource.url=...
spring.jpa.hibernate.ddl-auto=validate
```

### 10.2 Perfil de Tests

El perfil `test` usa H2 en memoria con `ddl-auto=create-drop` para aislar los tests de integración.

---

## 11. Documentación de API

La API se documenta automáticamente con SpringDoc OpenAPI. El Swagger UI estará disponible en `/swagger-ui.html` en entornos de desarrollo. En producción, la documentación puede deshabilitarse vía configuración.
