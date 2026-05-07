package com.pos.backend.infrastructure.adapter.in.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO para respuestas de venta.
 */
public class VentaResponse {
    
    private String id;
    private List<ItemVentaResponse> items;
    private String estado;
    private BigDecimal descuentoPct;
    private BigDecimal totalBruto;
    private BigDecimal totalDescuentos;
    private BigDecimal totalImpuestos;
    private BigDecimal totalFinal;
    private LocalDateTime creadoEn;
    private LocalDateTime actualizadoEn;

    // Constructores
    public VentaResponse() {}

    public VentaResponse(String id, List<ItemVentaResponse> items, String estado, BigDecimal descuentoPct,
                        BigDecimal totalBruto, BigDecimal totalDescuentos, BigDecimal totalImpuestos,
                        BigDecimal totalFinal, LocalDateTime creadoEn, LocalDateTime actualizadoEn) {
        this.id = id;
        this.items = items;
        this.estado = estado;
        this.descuentoPct = descuentoPct;
        this.totalBruto = totalBruto;
        this.totalDescuentos = totalDescuentos;
        this.totalImpuestos = totalImpuestos;
        this.totalFinal = totalFinal;
        this.creadoEn = creadoEn;
        this.actualizadoEn = actualizadoEn;
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<ItemVentaResponse> getItems() {
        return items;
    }

    public void setItems(List<ItemVentaResponse> items) {
        this.items = items;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getDescuentoPct() {
        return descuentoPct;
    }

    public void setDescuentoPct(BigDecimal descuentoPct) {
        this.descuentoPct = descuentoPct;
    }

    public BigDecimal getTotalBruto() {
        return totalBruto;
    }

    public void setTotalBruto(BigDecimal totalBruto) {
        this.totalBruto = totalBruto;
    }

    public BigDecimal getTotalDescuentos() {
        return totalDescuentos;
    }

    public void setTotalDescuentos(BigDecimal totalDescuentos) {
        this.totalDescuentos = totalDescuentos;
    }

    public BigDecimal getTotalImpuestos() {
        return totalImpuestos;
    }

    public void setTotalImpuestos(BigDecimal totalImpuestos) {
        this.totalImpuestos = totalImpuestos;
    }

    public BigDecimal getTotalFinal() {
        return totalFinal;
    }

    public void setTotalFinal(BigDecimal totalFinal) {
        this.totalFinal = totalFinal;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }

    public void setActualizadoEn(LocalDateTime actualizadoEn) {
        this.actualizadoEn = actualizadoEn;
    }
}
