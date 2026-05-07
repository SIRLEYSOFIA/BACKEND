package com.pos.backend.application.exception;

/**
 * Excepción lanzada cuando se intenta crear un producto con un SKU duplicado.
 */
public class SkuDuplicadoException extends PosException {
    private final String sku;

    public SkuDuplicadoException(String sku) {
        super(String.format("Ya existe un producto con el SKU '%s'", sku));
        this.sku = sku;
    }

    public String getSku() {
        return sku;
    }
}
