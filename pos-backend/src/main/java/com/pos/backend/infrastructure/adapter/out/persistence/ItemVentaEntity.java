package com.pos.backend.infrastructure.adapter.out.persistence;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Entidad JPA que persiste un Item de Venta.
 */
@Entity
@Table(name = "items_venta")
public class ItemVentaEntity {
    
    @Id
    private String id;

    @Column(name = "venta_id", nullable = false, insertable = false, updatable = false)
    private String ventaId;

    @Column(nullable = false, length = 50)
    private String sku;

    @Column(nullable = false, length = 255)
    private String nombreProducto;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal precioUnitario;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal subtotal;

    // Constructores
    public ItemVentaEntity() {}

    public ItemVentaEntity(String id, String ventaId, String sku, String nombreProducto,
                          BigDecimal precioUnitario, Integer cantidad, BigDecimal subtotal) {
        this.id = id;
        this.ventaId = ventaId;
        this.sku = sku;
        this.nombreProducto = nombreProducto;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
        this.subtotal = subtotal;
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

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
