package com.pos.backend.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * DTO para registrar un pago en efectivo.
 */
public class RegistrarPagoCashRequest {
    
    @NotNull(message = "El monto recibido es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto recibido debe ser mayor a 0.00")
    private BigDecimal montoRecibido;

    // Constructores
    public RegistrarPagoCashRequest() {}

    public RegistrarPagoCashRequest(BigDecimal montoRecibido) {
        this.montoRecibido = montoRecibido;
    }

    // Getters y Setters
    public BigDecimal getMontoRecibido() {
        return montoRecibido;
    }

    public void setMontoRecibido(BigDecimal montoRecibido) {
        this.montoRecibido = montoRecibido;
    }
}
