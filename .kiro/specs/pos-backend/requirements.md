# Documento de Requisitos — POS Backend

## Introducción

Este documento especifica los requisitos funcionales del backend de un sistema de Punto de Venta (POS). El sistema expone una API REST que permite al frontend gestionar productos, crear transacciones de venta, calcular totales con impuestos y descuentos, y registrar pagos. La arquitectura sigue el patrón Hexagonal (Ports & Adapters) con principios SOLID y Spring Boot como framework de implementación.

---

## Glosario

- **POS_System**: El backend del sistema de Punto de Venta, implementado en Java/Spring Boot.
- **Producto**: Artículo disponible para la venta, identificado por un código único (SKU), con nombre, precio unitario y stock disponible.
- **Venta**: Transacción comercial que agrupa uno o más ítems de productos, tiene un estado y un total calculado.
- **Item_Venta**: Línea dentro de una Venta que referencia un Producto con una cantidad determinada.
- **Pago**: Registro del cobro asociado a una Venta, con método de pago y monto.
- **Carrito**: Estado transitorio de una Venta antes de ser confirmada.
- **SKU**: Código único de identificación de un Producto (Stock Keeping Unit).
- **Total_Bruto**: Suma de (precio_unitario × cantidad) de todos los ítems de una Venta.
- **Total_Neto**: Total_Bruto después de aplicar descuentos y antes de impuestos.
- **Total_Final**: Total_Neto más impuestos aplicables.
- **Estado_Venta**: Ciclo de vida de una Venta: `ABIERTA` → `CONFIRMADA` → `PAGADA` → `CANCELADA`.
- **Metodo_Pago**: Forma de pago aceptada: `EFECTIVO`, `TARJETA_CREDITO`, `TARJETA_DEBITO`, `TRANSFERENCIA`.
- **Catalogo**: Conjunto de todos los Productos disponibles para la venta.
- **API_Contract**: Contrato de interfaz REST que define los endpoints, formatos de request y response.

---

## Requisitos

### Requisito 1: Gestión del Catálogo de Productos

**User Story:** Como operador del POS, quiero gestionar el catálogo de productos, para que el sistema tenga disponibles los artículos que se pueden vender.

#### Criterios de Aceptación

1. THE POS_System SHALL exponer un endpoint `GET /api/v1/productos` que retorne la lista completa de Productos del Catálogo con código HTTP 200.
2. WHEN se solicita un Producto por su SKU mediante `GET /api/v1/productos/{sku}`, THE POS_System SHALL retornar el Producto correspondiente con código HTTP 200.
3. IF el SKU solicitado no existe en el Catálogo, THEN THE POS_System SHALL retornar una respuesta de error con código HTTP 404 y un mensaje descriptivo.
4. WHEN se envía una solicitud `POST /api/v1/productos` con datos válidos de un Producto, THE POS_System SHALL persistir el Producto y retornar el recurso creado con código HTTP 201.
5. IF el SKU del Producto a crear ya existe en el Catálogo, THEN THE POS_System SHALL retornar una respuesta de error con código HTTP 409 y un mensaje descriptivo.
6. WHEN se envía una solicitud `PUT /api/v1/productos/{sku}` con datos válidos, THE POS_System SHALL actualizar el Producto existente y retornar el recurso actualizado con código HTTP 200.
7. IF el precio unitario de un Producto es menor o igual a cero, THEN THE POS_System SHALL rechazar la operación con código HTTP 422 y un mensaje de validación.
8. IF el stock de un Producto es un valor negativo, THEN THE POS_System SHALL rechazar la operación con código HTTP 422 y un mensaje de validación.
9. THE POS_System SHALL soportar paginación en `GET /api/v1/productos` mediante los parámetros `page` y `size`, retornando metadatos de paginación en la respuesta.

---

### Requisito 2: Creación y Gestión de Ventas

**User Story:** Como cajero, quiero crear y gestionar ventas, para que pueda registrar las transacciones de los clientes.

#### Criterios de Aceptación

1. WHEN se envía una solicitud `POST /api/v1/ventas` con al menos un Item_Venta válido, THE POS_System SHALL crear una Venta en estado `ABIERTA` y retornar el recurso con código HTTP 201.
2. THE POS_System SHALL asignar un identificador único (UUID) a cada Venta en el momento de su creación.
3. WHEN se solicita una Venta por su identificador mediante `GET /api/v1/ventas/{id}`, THE POS_System SHALL retornar la Venta con todos sus ítems y el Total_Final calculado con código HTTP 200.
4. IF el identificador de Venta solicitado no existe, THEN THE POS_System SHALL retornar una respuesta de error con código HTTP 404 y un mensaje descriptivo.
5. WHEN se envía una solicitud `POST /api/v1/ventas/{id}/items` con un Item_Venta válido, THE POS_System SHALL agregar el ítem a la Venta y recalcular el Total_Final, siempre que la Venta esté en estado `ABIERTA`.
6. IF se intenta agregar un Item_Venta a una Venta que no está en estado `ABIERTA`, THEN THE POS_System SHALL retornar una respuesta de error con código HTTP 422 y un mensaje descriptivo del estado actual.
7. IF la cantidad de un Item_Venta es menor o igual a cero, THEN THE POS_System SHALL rechazar la operación con código HTTP 422 y un mensaje de validación.
8. IF el SKU referenciado en un Item_Venta no existe en el Catálogo, THEN THE POS_System SHALL rechazar la operación con código HTTP 422 y un mensaje de validación.
9. WHEN se envía una solicitud `DELETE /api/v1/ventas/{id}/items/{itemId}`, THE POS_System SHALL eliminar el Item_Venta de la Venta y recalcular el Total_Final, siempre que la Venta esté en estado `ABIERTA`.
10. WHEN se envía una solicitud `POST /api/v1/ventas/{id}/cancelar`, THE POS_System SHALL cambiar el estado de la Venta a `CANCELADA`, siempre que la Venta esté en estado `ABIERTA` o `CONFIRMADA`.

---

### Requisito 3: Cálculo de Totales

**User Story:** Como cajero, quiero que el sistema calcule automáticamente los totales de la venta, para que el monto a cobrar sea siempre correcto.

#### Criterios de Aceptación

1. THE POS_System SHALL calcular el Total_Bruto de una Venta como la suma de (precio_unitario × cantidad) de cada Item_Venta.
2. THE POS_System SHALL calcular el Total_Final de una Venta como el Total_Bruto más el impuesto configurado (IGV/IVA), expresado con exactamente dos decimales.
3. WHEN se modifica cualquier Item_Venta de una Venta, THE POS_System SHALL recalcular el Total_Bruto y el Total_Final de forma inmediata.
4. THE POS_System SHALL incluir en la respuesta de una Venta el desglose: `totalBruto`, `totalDescuentos`, `totalImpuestos` y `totalFinal`.
5. WHERE se aplica un descuento porcentual a una Venta, THE POS_System SHALL calcular el Total_Neto como Total_Bruto × (1 - porcentaje_descuento / 100) y el Total_Final como Total_Neto × (1 + tasa_impuesto).
6. IF el porcentaje de descuento aplicado es mayor a 100 o menor a 0, THEN THE POS_System SHALL rechazar la operación con código HTTP 422 y un mensaje de validación.
7. THE POS_System SHALL garantizar que el Total_Final de una Venta sea siempre mayor o igual a cero.
8. FOR ALL Ventas con los mismos ítems y descuentos, THE POS_System SHALL producir el mismo Total_Final (propiedad de determinismo del cálculo).

---

### Requisito 4: Confirmación de Venta y Verificación de Stock

**User Story:** Como cajero, quiero confirmar una venta antes de cobrar, para que el sistema verifique la disponibilidad de stock y reserve los productos.

#### Criterios de Aceptación

1. WHEN se envía una solicitud `POST /api/v1/ventas/{id}/confirmar`, THE POS_System SHALL verificar que el stock disponible de cada Producto sea suficiente para cubrir la cantidad de cada Item_Venta.
2. IF el stock disponible de algún Producto es insuficiente para la cantidad solicitada en un Item_Venta, THEN THE POS_System SHALL rechazar la confirmación con código HTTP 422 e indicar el SKU y el stock disponible del Producto afectado.
3. WHEN la verificación de stock es exitosa, THE POS_System SHALL cambiar el estado de la Venta a `CONFIRMADA` y retornar el recurso actualizado con código HTTP 200.
4. WHILE una Venta está en estado `CONFIRMADA`, THE POS_System SHALL mantener reservado el stock de los Productos involucrados.
5. IF se cancela una Venta en estado `CONFIRMADA`, THEN THE POS_System SHALL liberar el stock reservado de todos los Productos involucrados.

---

### Requisito 5: Registro de Pagos

**User Story:** Como cajero, quiero registrar el pago de una venta, para que la transacción quede completamente cerrada en el sistema.

#### Criterios de Aceptación

1. WHEN se envía una solicitud `POST /api/v1/ventas/{id}/pagos` con un Metodo_Pago válido y un monto, THE POS_System SHALL registrar el Pago y cambiar el estado de la Venta a `PAGADA`, siempre que la Venta esté en estado `CONFIRMADA`.
2. IF se intenta registrar un Pago en una Venta que no está en estado `CONFIRMADA`, THEN THE POS_System SHALL retornar una respuesta de error con código HTTP 422 y un mensaje descriptivo del estado actual.
3. IF el monto del Pago es menor al Total_Final de la Venta, THEN THE POS_System SHALL retornar una respuesta de error con código HTTP 422 indicando el monto faltante.
4. WHEN el monto del Pago es mayor al Total_Final de la Venta, THE POS_System SHALL calcular y retornar el vuelto (monto_pago - Total_Final) en la respuesta del Pago.
5. IF el Metodo_Pago enviado no corresponde a ninguno de los valores aceptados (`EFECTIVO`, `TARJETA_CREDITO`, `TARJETA_DEBITO`, `TRANSFERENCIA`), THEN THE POS_System SHALL retornar una respuesta de error con código HTTP 422 y un mensaje de validación.
6. WHEN el estado de la Venta cambia a `PAGADA`, THE POS_System SHALL decrementar el stock de cada Producto según la cantidad de cada Item_Venta.
7. THE POS_System SHALL retornar en la respuesta del Pago: el identificador del pago, el método de pago, el monto pagado, el vuelto y la fecha/hora del registro.

---

### Requisito 6: Contrato de API y Manejo de Errores

**User Story:** Como desarrollador frontend, quiero que la API tenga un contrato consistente y mensajes de error claros, para que la integración sea predecible y el manejo de errores sea uniforme.

#### Criterios de Aceptación

1. THE POS_System SHALL retornar todas las respuestas en formato JSON con el header `Content-Type: application/json`.
2. THE POS_System SHALL utilizar códigos de estado HTTP estándar: 200 (OK), 201 (Created), 400 (Bad Request), 404 (Not Found), 409 (Conflict), 422 (Unprocessable Entity), 500 (Internal Server Error).
3. IF ocurre un error de validación, THEN THE POS_System SHALL retornar un objeto de error con los campos: `timestamp`, `status`, `error`, `message` y `path`.
4. IF ocurre un error de validación con múltiples campos inválidos, THEN THE POS_System SHALL retornar todos los errores de validación en un arreglo `errors` dentro del objeto de error.
5. THE POS_System SHALL versionar la API bajo el prefijo `/api/v1/`.
6. IF ocurre un error interno no controlado, THEN THE POS_System SHALL retornar código HTTP 500 con un mensaje genérico, sin exponer detalles internos del sistema.
7. THE POS_System SHALL exponer un endpoint `GET /api/v1/health` que retorne el estado operativo del sistema con código HTTP 200.

---

### Requisito 7: Propiedades de Corrección del Sistema (Property-Based Testing)

**User Story:** Como equipo de desarrollo, quiero que el sistema garantice propiedades matemáticas y de consistencia en sus operaciones core, para que el comportamiento sea correcto ante cualquier combinación válida de entradas.

#### Criterios de Aceptación

1. FOR ALL Ventas con N ítems válidos, THE POS_System SHALL garantizar que el Total_Final calculado sea igual a la suma individual de (precio_unitario_i × cantidad_i) multiplicada por (1 + tasa_impuesto) menos los descuentos aplicados (propiedad de aditividad del cálculo).
2. FOR ALL operaciones de creación de Producto seguidas de consulta por SKU, THE POS_System SHALL retornar un Producto con los mismos datos que fueron enviados en la creación (propiedad de round-trip crear/leer).
3. FOR ALL Ventas en estado `PAGADA`, THE POS_System SHALL garantizar que el stock de cada Producto involucrado haya sido decrementado exactamente en la cantidad del Item_Venta correspondiente (propiedad de consistencia de inventario).
4. FOR ALL operaciones de confirmación de Venta exitosas seguidas de cancelación, THE POS_System SHALL garantizar que el stock de cada Producto quede en el mismo valor que tenía antes de la confirmación (propiedad de reversibilidad de stock).
5. FOR ALL Ventas, THE POS_System SHALL garantizar que el Total_Final sea siempre mayor o igual a cero, independientemente de la combinación de ítems y descuentos aplicados (propiedad de no negatividad).
6. FOR ALL secuencias de agregar y luego eliminar el mismo Item_Venta de una Venta `ABIERTA`, THE POS_System SHALL garantizar que el Total_Final retorne al valor previo a la adición (propiedad de idempotencia de modificación de ítems).
7. FOR ALL Productos con el mismo SKU, THE POS_System SHALL garantizar que no existan duplicados en el Catálogo (propiedad de unicidad de SKU).
