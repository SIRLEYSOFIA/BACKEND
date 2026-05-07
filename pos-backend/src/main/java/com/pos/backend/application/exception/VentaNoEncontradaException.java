package com.pos.backend.application.exception;

/**
 * Excepción lanzada cuando no se encuentra una venta.
 */
public class VentaNoEncontradaException extends PosException {
    public VentaNoEncontradaException(String ventaId) {
        super(String.format("Venta con ID '%s' no encontrada", ventaId));
    }
}
