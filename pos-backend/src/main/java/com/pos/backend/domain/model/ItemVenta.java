package com.pos.backend.domain.model;

import com.pos.backend.domain.model.vo.Cantidad;
import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.SKU;
import java.util.UUID;

/**
 * Entidad de dominio que representa un ítem dentro de una Venta.
 * Captura un snapshot del precio en el momento de la venta.
 */
public class ItemVenta {
    private final String id;
    private final SKU sku;
    private final String nombreProducto;
    private final Dinero precioUnitario;
    private Cantidad cantidad;
    private Dinero subtotal;

    public ItemVenta(SKU sku, String nombreProducto, Dinero precioUnitario, Cantidad cantidad) {
        this.id = UUID.randomUUID().toString();
        this.sku = sku;
        this.nombreProducto = nombreProducto;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
        this.subtotal = calcularSubtotal();
    }

    // Constructor privado para reconstitución desde persistencia
    private ItemVenta(String id, SKU sku, String nombreProducto, Dinero precioUnitario, Cantidad cantidad) {
        this.id = id;
        this.sku = sku;
        this.nombreProducto = nombreProducto;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
        this.subtotal = calcularSubtotal();
    }

    public static ItemVenta reconstituir(String id, SKU sku, String nombreProducto, 
                                         Dinero precioUnitario, Cantidad cantidad) {
        return new ItemVenta(id, sku, nombreProducto, precioUnitario, cantidad);
    }

    public void actualizarCantidad(Cantidad nuevaCantidad) {
        this.cantidad = nuevaCantidad;
        this.subtotal = calcularSubtotal();
    }

    private Dinero calcularSubtotal() {
        return precioUnitario.multiplicar(cantidad.getValor());
    }

    // Getters
    public String getId() {
        return id;
    }

    public SKU getSku() {
        return sku;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public Dinero getPrecioUnitario() {
        return precioUnitario;
    }

    public Cantidad getCantidad() {
        return cantidad;
    }

    public Dinero getSubtotal() {
        return subtotal;
    }
}
