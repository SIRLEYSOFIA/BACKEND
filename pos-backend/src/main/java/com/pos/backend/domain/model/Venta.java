package com.pos.backend.domain.model;

import com.pos.backend.domain.model.vo.Cantidad;
import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.EstadoVenta;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Entidad de dominio que representa una Venta.
 * Encapsula la lógica de gestión del carrito y cálculo de totales.
 */
public class Venta {
    private final String id;
    private final List<ItemVenta> items;
    private EstadoVenta estado;
    private BigDecimal descuentoPct;
    private Dinero totalBruto;
    private Dinero totalDescuentos;
    private Dinero totalImpuestos;
    private Dinero totalFinal;
    private final LocalDateTime creadoEn;
    private LocalDateTime actualizadoEn;

    // Para uso interno
    private static final BigDecimal BD_CIEN = new BigDecimal("100");

    public Venta(List<ItemVenta> items, BigDecimal descuentoPct) {
        this.id = UUID.randomUUID().toString();
        this.items = new ArrayList<>(items);
        this.estado = EstadoVenta.ABIERTA;
        this.descuentoPct = descuentoPct;
        this.creadoEn = LocalDateTime.now();
        this.actualizadoEn = LocalDateTime.now();
        
        if (this.items.isEmpty()) {
            throw new IllegalArgumentException("Una venta debe contener al menos un item");
        }
        
        if (descuentoPct.compareTo(BigDecimal.ZERO) < 0 || 
            descuentoPct.compareTo(BD_CIEN) > 0) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100");
        }
    }

    // Constructor privado para reconstitución desde persistencia
    private Venta(String id, List<ItemVenta> items, EstadoVenta estado, 
                 BigDecimal descuentoPct, Dinero totalBruto, Dinero totalDescuentos,
                 Dinero totalImpuestos, Dinero totalFinal, LocalDateTime creadoEn, LocalDateTime actualizadoEn) {
        this.id = id;
        this.items = new ArrayList<>(items);
        this.estado = estado;
        this.descuentoPct = descuentoPct;
        this.totalBruto = totalBruto;
        this.totalDescuentos = totalDescuentos;
        this.totalImpuestos = totalImpuestos;
        this.totalFinal = totalFinal;
        this.creadoEn = creadoEn;
        this.actualizadoEn = actualizadoEn;
    }

    public static Venta reconstituir(String id, List<ItemVenta> items, EstadoVenta estado,
                                    BigDecimal descuentoPct, Dinero totalBruto, 
                                    Dinero totalDescuentos, Dinero totalImpuestos, Dinero totalFinal,
                                    LocalDateTime creadoEn, LocalDateTime actualizadoEn) {
        return new Venta(id, items, estado, descuentoPct, totalBruto, totalDescuentos, 
                        totalImpuestos, totalFinal, creadoEn, actualizadoEn);
    }

    public void agregarItem(ItemVenta itemVenta) {
        if (!estado.equals(EstadoVenta.ABIERTA)) {
            throw new IllegalStateException(
                String.format("No se puede agregar ítems a una venta en estado %s", estado)
            );
        }
        
        Optional<ItemVenta> existente = items.stream()
            .filter(i -> i.getSku().equals(itemVenta.getSku()))
            .findFirst();
        
        if (existente.isPresent()) {
            existente.get().actualizarCantidad(
                existente.get().getCantidad().sumar(itemVenta.getCantidad())
            );
        } else {
            items.add(itemVenta);
        }
        
        actualizadoEn = LocalDateTime.now();
    }

    public void eliminarItem(String itemId) {
        if (!estado.equals(EstadoVenta.ABIERTA)) {
            throw new IllegalStateException(
                String.format("No se puede eliminar ítems de una venta en estado %s", estado)
            );
        }
        
        items.removeIf(i -> i.getId().equals(itemId));
        
        if (items.isEmpty()) {
            throw new IllegalStateException("Una venta debe contener al menos un item");
        }
        
        actualizadoEn = LocalDateTime.now();
    }

    public void actualizarCantidadItem(String itemId, Cantidad nuevaCantidad) {
        if (!estado.equals(EstadoVenta.ABIERTA)) {
            throw new IllegalStateException(
                String.format("No se puede modificar ítems de una venta en estado %s", estado)
            );
        }
        
        ItemVenta item = items.stream()
            .filter(i -> i.getId().equals(itemId))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Item no encontrado en la venta"));
        
        item.actualizarCantidad(nuevaCantidad);
        actualizadoEn = LocalDateTime.now();
    }

    public void confirmar() {
        if (!estado.equals(EstadoVenta.ABIERTA)) {
            throw new IllegalStateException(
                String.format("Solo se pueden confirmar ventas en estado ABIERTA, estado actual: %s", estado)
            );
        }
        this.estado = EstadoVenta.CONFIRMADA;
        actualizadoEn = LocalDateTime.now();
    }

    public void pagar() {
        if (!estado.equals(EstadoVenta.CONFIRMADA)) {
            throw new IllegalStateException(
                String.format("Solo se pueden pagar ventas en estado CONFIRMADA, estado actual: %s", estado)
            );
        }
        this.estado = EstadoVenta.PAGADA;
        actualizadoEn = LocalDateTime.now();
    }

    public void cancelar() {
        if (estado.equals(EstadoVenta.PAGADA)) {
            throw new IllegalStateException("No se pueden cancelar ventas pagadas");
        }
        this.estado = EstadoVenta.CANCELADA;
        actualizadoEn = LocalDateTime.now();
    }

    // Getters
    public String getId() {
        return id;
    }

    public List<ItemVenta> getItems() {
        return Collections.unmodifiableList(items);
    }

    public EstadoVenta getEstado() {
        return estado;
    }

    public BigDecimal getDescuentoPct() {
        return descuentoPct;
    }

    public Dinero getTotalBruto() {
        return totalBruto;
    }

    public Dinero getTotalDescuentos() {
        return totalDescuentos;
    }

    public Dinero getTotalImpuestos() {
        return totalImpuestos;
    }

    public Dinero getTotalFinal() {
        return totalFinal;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }

    public void setTotales(Dinero totalBruto, Dinero totalDescuentos, Dinero totalImpuestos, Dinero totalFinal) {
        this.totalBruto = totalBruto;
        this.totalDescuentos = totalDescuentos;
        this.totalImpuestos = totalImpuestos;
        this.totalFinal = totalFinal;
    }
}
