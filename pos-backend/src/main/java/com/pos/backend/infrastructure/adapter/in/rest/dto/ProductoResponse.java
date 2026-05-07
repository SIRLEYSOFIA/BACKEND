package com.pos.backend.infrastructure.adapter.in.rest.dto;

import java.math.BigDecimal;

/**
 * DTO para respuestas de productos.
 */
public class ProductoResponse {
    
    private String id;
    private String sku;
    private String nombre;
    private String descripcion;
    private BigDecimal precioUnitario;
    private Integer stock;
    private boolean activo;

    // Constructores
    public ProductoResponse() {}

    public ProductoResponse(String id, String sku, String nombre, String descripcion,
                           BigDecimal precioUnitario, Integer stock, boolean activo) {
        this.id = id;
        this.sku = sku;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioUnitario = precioUnitario;
        this.stock = stock;
        this.activo = activo;
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
