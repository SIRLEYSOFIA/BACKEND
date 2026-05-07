package com.pos.backend.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * DTO para crear una venta con sus items iniciales.
 */
public class CrearVentaRequest {
    
    @NotNull(message = "Los items son obligatorios")
    private java.util.List<ItemVentaRequest> items;

    @DecimalMin(value = "0", message = "El descuento no puede ser negativo")
    private BigDecimal descuentoPct = BigDecimal.ZERO;

    // Constructores
    public CrearVentaRequest() {}

    public CrearVentaRequest(java.util.List<ItemVentaRequest> items, BigDecimal descuentoPct) {
        this.items = items;
        this.descuentoPct = descuentoPct;
    }

    // Getters y Setters
    public java.util.List<ItemVentaRequest> getItems() {
        return items;
    }

    public void setItems(java.util.List<ItemVentaRequest> items) {
        this.items = items;
    }

    public BigDecimal getDescuentoPct() {
        return descuentoPct;
    }

    public void setDescuentoPct(BigDecimal descuentoPct) {
        this.descuentoPct = descuentoPct;
    }
}
