package com.pos.backend.infrastructure.adapter.out.persistence;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad JPA que persiste un Pago.
 */
@Entity
@Table(name = "pagos")
public class PagoEntity {
    
    @Id
    private String id;

    @Column(nullable = false, length = 36)
    private String ventaId;

    @Column(nullable = false, length = 30)
    private String metodoPago;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal monto;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal vuelto;

    @Column(nullable = false)
    private LocalDateTime registradoEn;

    @Version
    private Long version;

    // Constructores
    public PagoEntity() {}

    public PagoEntity(String id, String ventaId, String metodoPago, BigDecimal monto,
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

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
