package com.pos.backend.application.exception;

/**
 * Excepción lanzada cuando no se encuentra un producto.
 */
public class ProductoNoEncontradoException extends PosException {
    public ProductoNoEncontradoException(String sku) {
        super(String.format("Producto con SKU '%s' no encontrado", sku));
    }
}
