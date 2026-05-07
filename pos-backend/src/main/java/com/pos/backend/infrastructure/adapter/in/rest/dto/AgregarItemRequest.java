package com.pos.backend.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * DTO para agregar un item a una venta.
 */
public class AgregarItemRequest {
    
    @NotBlank(message = "El SKU del producto es obligatorio")
    private String sku;

    @NotNull(message = "La cantidad es obligatoria")
    private Integer cantidad;

    // Constructores
    public AgregarItemRequest() {}

    public AgregarItemRequest(String sku, Integer cantidad) {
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
