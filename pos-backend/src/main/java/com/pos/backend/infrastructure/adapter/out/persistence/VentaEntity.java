package com.pos.backend.infrastructure.adapter.out.persistence;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA que persiste una Venta.
 */
@Entity
@Table(name = "ventas")
public class VentaEntity {
    
    @Id
    private String id;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "venta_id", nullable = false)
    private List<ItemVentaEntity> items = new ArrayList<>();

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal descuentoPct;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalBruto;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalDescuentos;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalImpuestos;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalFinal;

    @Column(nullable = false)
    private LocalDateTime creadoEn;

    @Column(nullable = false)
    private LocalDateTime actualizadoEn;

    @Version
    private Long version;

    // Constructores
    public VentaEntity() {}

    public VentaEntity(String id, List<ItemVentaEntity> items, String estado, BigDecimal descuentoPct,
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

    public List<ItemVentaEntity> getItems() {
        return items;
    }

    public void setItems(List<ItemVentaEntity> items) {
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

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
