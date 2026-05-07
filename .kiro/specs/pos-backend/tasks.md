# Plan de Implementación — POS Backend

## Resumen

Este documento define las tareas de implementación del backend POS, organizadas en fases incrementales. Cada fase produce un incremento funcional y verificable. Las tareas siguen la arquitectura hexagonal definida en el diseño técnico.

---

## Fase 1: Estructura Base del Proyecto

- [ ] 1.1 Inicializar proyecto Spring Boot con Maven
  - Crear `pom.xml` con dependencias: Spring Web, Spring Data JPA, Hibernate Validator, MapStruct, SpringDoc OpenAPI, jqwik, JUnit 5, Mockito, H2, PostgreSQL driver
  - Configurar estructura de paquetes según el diseño: `domain`, `application`, `infrastructure`, `shared`
  - Crear `application.properties` con propiedades configurables: `pos.impuesto.tasa`, `pos.paginacion.size-por-defecto`, `pos.paginacion.size-maximo`
  - Crear perfil `test` con H2 en memoria

- [ ] 1.2 Definir Value Objects del dominio
  - Implementar `SKU`: encapsula el código de producto, validación de formato alfanumérico
  - Implementar `Dinero`: encapsula `BigDecimal` con escala 2 y `RoundingMode.HALF_UP`, operaciones aritméticas seguras
  - Implementar `Cantidad`: encapsula entero positivo mayor a 0
  - Implementar enum `EstadoVenta`: `ABIERTA`, `CONFIRMADA`, `PAGADA`, `CANCELADA`
  - Implementar enum `MetodoPago`: `EFECTIVO`, `TARJETA_CREDITO`, `TARJETA_DEBITO`, `TRANSFERENCIA`

- [ ] 1.3 Definir entidades de dominio
  - Implementar `Producto` con campos: `sku`, `nombre`, `descripcion`, `precioUnitario`, `stock`, `activo`
  - Implementar `ItemVenta` con campos: `id`, `sku`, `nombreProducto`, `precioUnitario`, `cantidad`, `subtotal`
  - Implementar `Venta` con campos: `id`, `items`, `estado`, `descuentoPct`, `totalBruto`, `totalDescuentos`, `totalImpuestos`, `totalFinal`, `creadoEn`, `actualizadoEn`
  - Implementar `Pago` con campos: `id`, `ventaId`, `metodoPago`, `monto`, `vuelto`, `registradoEn`

- [ ] 1.4 Definir puertos (interfaces) del dominio
  - Definir puerto de entrada `GestionProductoUseCase`: métodos `listarProductos`, `obtenerProducto`, `crearProducto`, `actualizarProducto`
  - Definir puerto de entrada `GestionVentaUseCase`: métodos `crearVenta`, `obtenerVenta`, `agregarItem`, `eliminarItem`, `confirmarVenta`, `cancelarVenta`
  - Definir puerto de entrada `ProcesarPagoUseCase`: método `registrarPago`
  - Definir puerto de salida `ProductoRepository`: métodos `findBySku`, `save`, `findAll`, `existsBySku`
  - Definir puerto de salida `VentaRepository`: métodos `findById`, `save`
  - Definir puerto de salida `PagoRepository`: método `save`

---

## Fase 2: Lógica de Dominio y Servicios

- [ ] 2.1 Implementar `CalculadorTotalesService`
  - Implementar cálculo de `totalBruto` como suma de subtotales de ítems
  - Implementar cálculo de `totalDescuentos` como `totalBruto × (descuentoPct / 100)`
  - Implementar cálculo de `totalNeto` como `totalBruto - totalDescuentos`
  - Implementar cálculo de `totalImpuestos` como `totalNeto × tasa_impuesto`
  - Implementar cálculo de `totalFinal` como `totalNeto + totalImpuestos`
  - Garantizar que todos los resultados usen `BigDecimal` con `RoundingMode.HALF_UP` y escala 2

- [ ] 2.2 Implementar `GestorEstadoVentaService`
  - Implementar validación de transiciones permitidas según la máquina de estados
  - Lanzar `EstadoVentaInvalidoException` para transiciones no permitidas
  - Cubrir todas las transiciones: `ABIERTA→CONFIRMADA`, `ABIERTA→CANCELADA`, `CONFIRMADA→PAGADA`, `CONFIRMADA→CANCELADA`

- [ ] 2.3 Definir excepciones de aplicación
  - Implementar `ProductoNoEncontradoException` (extiende `RuntimeException`)
  - Implementar `VentaNoEncontradaException` (extiende `RuntimeException`)
  - Implementar `StockInsuficienteException` con campos `sku` y `stockDisponible`
  - Implementar `EstadoVentaInvalidoException` con campo `estadoActual`
  - Implementar `PagoInsuficienteException` con campo `montoFaltante`
  - Implementar `SkuDuplicadoException` con campo `sku`

- [ ] 2.4 Escribir tests unitarios para servicios de dominio
  - Tests para `CalculadorTotalesService`: descuento 0%, descuento 50%, descuento 100%, múltiples ítems, precio mínimo
  - Tests para `GestorEstadoVentaService`: todas las transiciones válidas e inválidas

---

## Fase 3: Casos de Uso (Capa de Aplicación)

- [ ] 3.1 Implementar `GestionProductoUseCaseImpl`
  - Implementar `listarProductos(page, size)`: delegar a `ProductoRepository.findAll` con paginación
  - Implementar `obtenerProducto(sku)`: delegar a `ProductoRepository.findBySku`, lanzar `ProductoNoEncontradoException` si no existe
  - Implementar `crearProducto(producto)`: verificar unicidad de SKU, lanzar `SkuDuplicadoException` si existe, persistir
  - Implementar `actualizarProducto(sku, producto)`: verificar existencia, actualizar campos, persistir

- [ ] 3.2 Implementar `GestionVentaUseCaseImpl`
  - Implementar `crearVenta(items, descuentoPct)`: validar SKUs, crear `Venta` en estado `ABIERTA`, calcular totales, persistir
  - Implementar `obtenerVenta(id)`: delegar a `VentaRepository.findById`, lanzar `VentaNoEncontradaException` si no existe
  - Implementar `agregarItem(ventaId, sku, cantidad)`: verificar estado `ABIERTA`, verificar SKU, agregar ítem con snapshot de precio, recalcular totales
  - Implementar `eliminarItem(ventaId, itemId)`: verificar estado `ABIERTA`, eliminar ítem, recalcular totales
  - Implementar `confirmarVenta(ventaId)`: verificar estado `ABIERTA`, verificar stock de cada ítem, cambiar estado a `CONFIRMADA`, reservar stock
  - Implementar `cancelarVenta(ventaId)`: verificar estado `ABIERTA` o `CONFIRMADA`, cambiar estado a `CANCELADA`, liberar stock si estaba `CONFIRMADA`

- [ ] 3.3 Implementar `ProcesarPagoUseCaseImpl`
  - Implementar `registrarPago(ventaId, metodoPago, monto)`: verificar estado `CONFIRMADA`, verificar monto suficiente, calcular vuelto, crear `Pago`, cambiar estado a `PAGADA`, decrementar stock, persistir

- [ ] 3.4 Escribir tests unitarios para casos de uso
  - Tests con Mockito para cada método de los tres casos de uso
  - Cubrir caminos felices y casos de error (excepciones esperadas)

---

## Fase 4: Adaptador de Persistencia (Infraestructura)

- [ ] 4.1 Implementar entidades JPA
  - Implementar `ProductoEntity` con anotaciones JPA, campo `@Version` para bloqueo optimista
  - Implementar `VentaEntity` con relación `@OneToMany` a `ItemVentaEntity`
  - Implementar `ItemVentaEntity` con relación `@ManyToOne` a `VentaEntity`
  - Implementar `PagoEntity` con referencia a `ventaId`

- [ ] 4.2 Implementar repositorios JPA
  - Implementar `ProductoJpaRepository` extendiendo `JpaRepository` con método `findBySku`
  - Implementar `VentaJpaRepository` extendiendo `JpaRepository`
  - Implementar `PagoJpaRepository` extendiendo `JpaRepository`
  - Implementar adaptadores que implementen los puertos de salida del dominio

- [ ] 4.3 Implementar mappers de persistencia
  - Implementar `ProductoMapper` (MapStruct): `Producto` ↔ `ProductoEntity`
  - Implementar `VentaMapper` (MapStruct): `Venta` ↔ `VentaEntity`, incluyendo `ItemVenta` ↔ `ItemVentaEntity`
  - Implementar `PagoMapper` (MapStruct): `Pago` ↔ `PagoEntity`

- [ ] 4.4 Configurar esquema de base de datos
  - Crear script SQL de inicialización con tablas: `productos`, `ventas`, `items_venta`, `pagos`
  - Definir constraints: PKs, FKs, checks de valores positivos, índice único en `productos.sku`
  - Configurar Flyway o Liquibase para migraciones de esquema

---

## Fase 5: Adaptador REST (Infraestructura)

- [ ] 5.1 Definir DTOs de request y response
  - Crear `CrearProductoRequest`, `ActualizarProductoRequest`, `ProductoResponse`
  - Crear `CrearVentaRequest`, `AgregarItemRequest`, `VentaResponse`, `ItemVentaResponse`
  - Crear `RegistrarPagoRequest`, `PagoResponse`
  - Crear `PageResponse<T>` genérico para respuestas paginadas
  - Crear `ErrorResponse` con campos `timestamp`, `status`, `error`, `message`, `path`, `errors`
  - Agregar anotaciones de Bean Validation en todos los requests

- [ ] 5.2 Implementar `ProductoController`
  - Implementar `GET /api/v1/productos` con parámetros `page` y `size`
  - Implementar `GET /api/v1/productos/{sku}`
  - Implementar `POST /api/v1/productos` con `@Valid`
  - Implementar `PUT /api/v1/productos/{sku}` con `@Valid`

- [ ] 5.3 Implementar `VentaController`
  - Implementar `POST /api/v1/ventas` con `@Valid`
  - Implementar `GET /api/v1/ventas/{id}`
  - Implementar `POST /api/v1/ventas/{id}/items` con `@Valid`
  - Implementar `DELETE /api/v1/ventas/{id}/items/{itemId}`
  - Implementar `POST /api/v1/ventas/{id}/confirmar`
  - Implementar `POST /api/v1/ventas/{id}/cancelar`

- [ ] 5.4 Implementar `PagoController`
  - Implementar `POST /api/v1/ventas/{id}/pagos` con `@Valid`

- [ ] 5.5 Implementar `HealthController`
  - Implementar `GET /api/v1/health` retornando estado y timestamp

- [ ] 5.6 Implementar mappers REST
  - Implementar `ProductoMapper` (MapStruct): `Producto` ↔ `ProductoResponse`, `CrearProductoRequest` → `Producto`
  - Implementar `VentaMapper` (MapStruct): `Venta` ↔ `VentaResponse`, `CrearVentaRequest` → datos de entrada
  - Implementar `PagoMapper` (MapStruct): `Pago` ↔ `PagoResponse`

- [ ] 5.7 Implementar manejador global de excepciones
  - Implementar `GlobalExceptionHandler` con `@RestControllerAdvice`
  - Mapear cada excepción de aplicación al código HTTP correspondiente
  - Mapear `MethodArgumentNotValidException` a HTTP 422 con lista de errores
  - Mapear `Exception` genérica a HTTP 500 sin exponer detalles internos

---

## Fase 6: Configuración y Ensamblaje

- [ ] 6.1 Configurar inyección de dependencias
  - Crear `BeanConfig` con definición de beans de casos de uso
  - Asegurar que los adaptadores de persistencia implementen los puertos de salida
  - Verificar que no existan dependencias circulares

- [ ] 6.2 Configurar SpringDoc OpenAPI
  - Agregar anotaciones `@Operation`, `@ApiResponse`, `@Schema` en controladores y DTOs
  - Configurar información general de la API: título, versión, descripción
  - Verificar que Swagger UI esté disponible en `/swagger-ui.html` en perfil de desarrollo

- [ ] 6.3 Configurar Docker
  - Crear `Dockerfile` multi-stage para la aplicación Spring Boot
  - Crear `docker-compose.yml` con servicios: `app` y `postgres`
  - Configurar variables de entorno para conexión a base de datos

---

## Fase 7: Tests de Integración

- [ ] 7.1 Escribir tests de integración para el flujo completo de venta
  - Test: crear venta → confirmar → pagar (flujo feliz completo)
  - Test: crear venta → agregar ítems → confirmar → pagar
  - Test: crear venta → confirmar → cancelar (verificar liberación de stock)
  - Test: crear venta → cancelar (desde estado ABIERTA)
  - Usar `@SpringBootTest` con perfil `test` y H2

- [ ] 7.2 Escribir tests de integración para gestión de productos
  - Test: crear producto → listar → obtener por SKU
  - Test: crear producto con SKU duplicado (esperar HTTP 409)
  - Test: actualizar producto existente
  - Test: obtener producto inexistente (esperar HTTP 404)

- [ ] 7.3 Escribir tests de integración para validaciones y errores
  - Test: confirmar venta con stock insuficiente (esperar HTTP 422 con SKU afectado)
  - Test: pagar venta con monto insuficiente (esperar HTTP 422 con monto faltante)
  - Test: transiciones de estado inválidas (esperar HTTP 422)
  - Test: requests con campos inválidos (esperar HTTP 422 con lista de errores)

---

## Fase 8: Property-Based Tests (jqwik)

- [ ] 8.1 Escribir PBT para aditividad del cálculo de totales
  - Generar listas arbitrarias de ítems con precios y cantidades válidos
  - Verificar que `totalFinal` = Σ(precio_i × cant_i) × (1 - desc%) × (1 + tasa) con tolerancia de redondeo

- [ ] 8.2 Escribir PBT para round-trip de Producto (crear/leer)
  - Generar productos con datos arbitrarios válidos
  - Verificar que crear y luego leer por SKU retorna datos idénticos

- [ ] 8.3 Escribir PBT para consistencia de inventario post-pago
  - Generar ventas con ítems arbitrarios y stock suficiente
  - Verificar que stock_final = stock_inicial - Σ(cantidad_i) para cada producto

- [ ] 8.4 Escribir PBT para reversibilidad de stock (confirmar/cancelar)
  - Generar ventas con ítems arbitrarios
  - Verificar que confirmar y luego cancelar deja el stock igual al valor inicial

- [ ] 8.5 Escribir PBT para no negatividad de totales
  - Generar combinaciones arbitrarias de ítems y descuentos válidos (0-100%)
  - Verificar que `totalFinal` ≥ 0 en todos los casos

- [ ] 8.6 Escribir PBT para idempotencia de modificación de ítems
  - Generar ventas abiertas con ítems arbitrarios
  - Verificar que agregar un ítem y luego eliminarlo retorna el `totalFinal` al valor previo

- [ ] 8.7 Escribir PBT para unicidad de SKU
  - Generar secuencias arbitrarias de creaciones de productos
  - Verificar que el catálogo nunca contiene dos productos con el mismo SKU

---

## Criterios de Completitud

Una fase se considera completa cuando:
1. Todos los tests unitarios y de integración de esa fase pasan.
2. No hay errores de compilación.
3. Los contratos de API definidos en `design.md` son respetados.
4. Los property-based tests de la Fase 8 pasan con al menos 100 iteraciones por propiedad.
