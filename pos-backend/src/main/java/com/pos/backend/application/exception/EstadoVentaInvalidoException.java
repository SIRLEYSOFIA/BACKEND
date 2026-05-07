package com.pos.backend.application.exception;

import com.pos.backend.domain.model.vo.EstadoVenta;

/**
 * Excepción lanzada cuando se intenta una operación inválida según el estado de la venta.
 */
public class EstadoVentaInvalidoException extends PosException {
    private final EstadoVenta estadoActual;

    public EstadoVentaInvalidoException(String message, EstadoVenta estadoActual) {
        super(message);
        this.estadoActual = estadoActual;
    }

    public EstadoVentaInvalidoException(EstadoVenta estadoActual, String operacion) {
        super(String.format("No se puede %s una venta en estado %s", operacion, estadoActual));
        this.estadoActual = estadoActual;
    }

    public EstadoVenta getEstadoActual() {
        return estadoActual;
    }
}
