package com.pos.backend.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO para un item dentro de una venta (request).
 */
public class ItemVentaRequest {
    
    @NotBlank(message = "El SKU del producto es obligatorio")
    private String sku;

    @NotNull(message = "La cantidad es obligatoria")
    private Integer cantidad;

    // Constructores
    public ItemVentaRequest() {}

    public ItemVentaRequest(String sku, Integer cantidad) {
        this.sku = sku;
        this.cantidad = cantidad;
    }

    // Getters y Setters
    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
