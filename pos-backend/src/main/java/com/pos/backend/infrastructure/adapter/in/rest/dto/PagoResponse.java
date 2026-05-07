package com.pos.backend.infrastructure.adapter.in.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para respuesta de pago.
 */
public class PagoResponse {
    
    private String id;
    private String ventaId;
    private String metodoPago;
    private BigDecimal monto;
    private BigDecimal vuelto;
    private LocalDateTime registradoEn;

    // Constructores
    public PagoResponse() {}

    public PagoResponse(String id, String ventaId, String metodoPago, BigDecimal monto,
                       BigDecimal vuelto, LocalDateTime registradoEn) {
        this.id = id;
        this.ventaId = ventaId;
        this.metodoPago = metodoPago;
        this.monto = monto;
        this.vuelto = vuelto;
        this.registradoEn = registradoEn;
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getVentaId() {
        return ventaId;
    }

    public void setVentaId(String ventaId) {
        this.ventaId = ventaId;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public BigDecimal getVuelto() {
        return vuelto;
    }

    public void setVuelto(BigDecimal vuelto) {
        this.vuelto = vuelto;
    }

    public LocalDateTime getRegistradoEn() {
        return registradoEn;
    }

    public void setRegistradoEn(LocalDateTime registradoEn) {
        this.registradoEn = registradoEn;
    }
}
