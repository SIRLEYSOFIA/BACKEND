package com.pos.backend.domain.model.vo;

/**
 * Enumeración que representa los estados posibles de una Venta.
 * 
 * ABIERTA: Venta en construcción, se pueden agregar/quitar items
 * CONFIRMADA: Venta confirmada con stock reservado, lista para pago
 * PAGADA: Venta pagada y completada
 * CANCELADA: Venta cancelada
 */
public enum EstadoVenta {
    ABIERTA,
    CONFIRMADA,
    PAGADA,
    CANCELADA
}
