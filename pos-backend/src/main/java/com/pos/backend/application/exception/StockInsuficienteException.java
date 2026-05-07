package com.pos.backend.application.exception;

/**
 * Excepción lanzada cuando hay stock insuficiente de un producto.
 */
public class StockInsuficienteException extends PosException {
    private final String sku;
    private final Integer stockDisponible;
    private final Integer stockSolicitado;

    public StockInsuficienteException(String sku, Integer stockDisponible, Integer stockSolicitado) {
        super(String.format("Stock insuficiente para SKU '%s'. Disponible: %d, Solicitado: %d",
                sku, stockDisponible, stockSolicitado));
        this.sku = sku;
        this.stockDisponible = stockDisponible;
        this.stockSolicitado = stockSolicitado;
    }

    public String getSku() {
        return sku;
    }

    public Integer getStockDisponible() {
        return stockDisponible;
    }

    public Integer getStockSolicitado() {
        return stockSolicitado;
    }
}
