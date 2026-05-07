package com.pos.backend.domain.model;

import com.pos.backend.domain.model.vo.Cantidad;
import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.SKU;
import java.util.UUID;

/**
 * Entidad de dominio que representa un Producto en el catálogo.
 */
public class Producto {
    private final String id;
    private final SKU sku;
    private String nombre;
    private String descripcion;
    private Dinero precioUnitario;
    private Cantidad stock;
    private boolean activo;

    public Producto(SKU sku, String nombre, String descripcion, Dinero precioUnitario, Cantidad stock) {
        this.id = UUID.randomUUID().toString();
        this.sku = sku;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioUnitario = precioUnitario;
        this.stock = stock;
        this.activo = true;
    }

    // Constructor privado para reconstitución desde persistencia
    private Producto(String id, SKU sku, String nombre, String descripcion, 
                    Dinero precioUnitario, Cantidad stock, boolean activo) {
        this.id = id;
        this.sku = sku;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioUnitario = precioUnitario;
        this.stock = stock;
        this.activo = activo;
    }

    public static Producto reconstituir(String id, SKU sku, String nombre, String descripcion,
                                        Dinero precioUnitario, Cantidad stock, boolean activo) {
        return new Producto(id, sku, nombre, descripcion, precioUnitario, stock, activo);
    }

    public void actualizarDatos(String nombre, String descripcion, Dinero precioUnitario) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioUnitario = precioUnitario;
    }

    public void actualizarStock(Cantidad nuevoStock) {
        this.stock = nuevoStock;
    }

    public boolean tieneStockDisponible(Cantidad cantidad) {
        return this.stock.esMayorOIgualA(cantidad);
    }

    public void decrementarStock(Cantidad cantidad) {
        if (!tieneStockDisponible(cantidad)) {
            throw new IllegalStateException(
                String.format("Stock insuficiente para el producto %s. Disponible: %d, Solicitado: %d",
                    sku, stock.getValor(), cantidad.getValor())
            );
        }
        this.stock = this.stock.restar(cantidad);
    }

    public void incrementarStock(Cantidad cantidad) {
        this.stock = this.stock.sumar(cantidad);
    }

    public void desactivar() {
        this.activo = false;
    }

    // Getters
    public String getId() {
        return id;
    }

    public SKU getSku() {
        return sku;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Dinero getPrecioUnitario() {
        return precioUnitario;
    }

    public Cantidad getStock() {
        return stock;
    }

    public boolean isActivo() {
        return activo;
    }
}
