-- Schema para el sistema POS Backend
-- Compatible con PostgreSQL y H2 (modo PostgreSQL)

-- Tabla de productos
CREATE TABLE IF NOT EXISTS productos (
    id VARCHAR(36) PRIMARY KEY,
    sku VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(255) NOT NULL,
    descripcion VARCHAR(1000),
    precio_unitario DECIMAL(19, 2) NOT NULL CHECK (precio_unitario > 0),
    stock INTEGER NOT NULL CHECK (stock >= 0),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_productos_sku ON productos(sku);
CREATE INDEX idx_productos_activo ON productos(activo);

-- Tabla de ventas
CREATE TABLE IF NOT EXISTS ventas (
    id VARCHAR(36) PRIMARY KEY,
    estado VARCHAR(20) NOT NULL CHECK (estado IN ('ABIERTA', 'CONFIRMADA', 'PAGADA', 'CANCELADA')),
    descuento_pct DECIMAL(5, 2) NOT NULL DEFAULT 0 CHECK (descuento_pct >= 0 AND descuento_pct <= 100),
    total_bruto DECIMAL(19, 2) NOT NULL CHECK (total_bruto >= 0),
    total_descuentos DECIMAL(19, 2) NOT NULL CHECK (total_descuentos >= 0),
    total_impuestos DECIMAL(19, 2) NOT NULL CHECK (total_impuestos >= 0),
    total_final DECIMAL(19, 2) NOT NULL CHECK (total_final >= 0),
    creado_en TIMESTAMP NOT NULL,
    actualizado_en TIMESTAMP NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_ventas_estado ON ventas(estado);
CREATE INDEX idx_ventas_creado_en ON ventas(creado_en);

-- Tabla de items de venta
CREATE TABLE IF NOT EXISTS items_venta (
    id VARCHAR(36) PRIMARY KEY,
    venta_id VARCHAR(36) NOT NULL,
    sku VARCHAR(50) NOT NULL,
    nombre_producto VARCHAR(255) NOT NULL,
    precio_unitario DECIMAL(19, 2) NOT NULL CHECK (precio_unitario > 0),
    cantidad INTEGER NOT NULL CHECK (cantidad > 0),
    subtotal DECIMAL(19, 2) NOT NULL CHECK (subtotal >= 0),
    FOREIGN KEY (venta_id) REFERENCES ventas(id) ON DELETE CASCADE
);

CREATE INDEX idx_items_venta_venta_id ON items_venta(venta_id);
CREATE INDEX idx_items_venta_sku ON items_venta(sku);

-- Tabla de pagos
CREATE TABLE IF NOT EXISTS pagos (
    id VARCHAR(36) PRIMARY KEY,
    venta_id VARCHAR(36) NOT NULL,
    metodo_pago VARCHAR(30) NOT NULL CHECK (metodo_pago IN ('EFECTIVO', 'TARJETA_CREDITO', 'TARJETA_DEBITO', 'TRANSFERENCIA')),
    monto DECIMAL(19, 2) NOT NULL CHECK (monto > 0),
    vuelto DECIMAL(19, 2) NOT NULL CHECK (vuelto >= 0),
    registrado_en TIMESTAMP NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    FOREIGN KEY (venta_id) REFERENCES ventas(id)
);

CREATE INDEX idx_pagos_venta_id ON pagos(venta_id);
CREATE INDEX idx_pagos_registrado_en ON pagos(registrado_en);
