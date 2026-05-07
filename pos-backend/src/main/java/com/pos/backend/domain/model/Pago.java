package com.pos.backend.domain.model;

import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.MetodoPago;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidad de dominio que representa un Pago registrado en el sistema.
 */
public class Pago {
    private final String id;
    private final String ventaId;
    private final MetodoPago metodoPago;
    private final Dinero monto;
    private final Dinero vuelto;
    private final LocalDateTime registradoEn;

    public Pago(String ventaId, MetodoPago metodoPago, Dinero monto, Dinero vuelto) {
        this.id = UUID.randomUUID().toString();
        this.ventaId = ventaId;
        this.metodoPago = metodoPago;
        this.monto = monto;
        this.vuelto = vuelto;
        this.registradoEn = LocalDateTime.now();
    }

    // Constructor privado para reconstitución desde persistencia
    private Pago(String id, String ventaId, MetodoPago metodoPago, Dinero monto, Dinero vuelto, LocalDateTime registradoEn) {
        this.id = id;
        this.ventaId = ventaId;
        this.metodoPago = metodoPago;
        this.monto = monto;
        this.vuelto = vuelto;
        this.registradoEn = registradoEn;
    }

    public static Pago reconstituir(String id, String ventaId, MetodoPago metodoPago, Dinero monto, Dinero vuelto, LocalDateTime registradoEn) {
        return new Pago(id, ventaId, metodoPago, monto, vuelto, registradoEn);
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getVentaId() {
        return ventaId;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public Dinero getMonto() {
        return monto;
    }

    public Dinero getVuelto() {
        return vuelto;
    }

    public LocalDateTime getRegistradoEn() {
        return registradoEn;
    }
}
