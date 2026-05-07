package com.pos.backend.domain.port.in;

import com.pos.backend.domain.model.Venta;
import com.pos.backend.domain.model.vo.Cantidad;
import com.pos.backend.domain.model.vo.SKU;
import java.math.BigDecimal;

/**
 * Puerto de entrada (Use Case) para la gestión de ventas.
 * Define las operaciones del ciclo de vida de una venta.
 */
public interface GestionVentaUseCase {
    /**
     * Crea una nueva venta.
     * 
     * @param items lista de items iniciales de la venta
     * @param descuentoPct porcentaje de descuento (0-100)
     * @return la venta creada en estado ABIERTA
     * @throws IllegalArgumentException si los items están vacíos o descuento inválido
     */
    Venta crearVenta(java.util.List<com.pos.backend.domain.model.ItemVenta> items, BigDecimal descuentoPct);

    /**
     * Obtiene una venta por su ID.
     * 
     * @param id el ID de la venta
     * @return la venta encontrada
     * @throws VentaNoEncontradaException si la venta no existe
     */
    Venta obtenerVenta(String id);

    /**
     * Agrega un item a una venta abierta.
     * 
     * @param ventaId el ID de la venta
     * @param sku el SKU del producto
     * @param cantidad la cantidad a agregar
     * @return la venta actualizada
     * @throws VentaNoEncontradaException si la venta no existe
     * @throws ProductoNoEncontradoException si el producto no existe
     * @throws EstadoVentaInvalidoException si la venta no está en estado ABIERTA
     * @throws StockInsuficienteException si no hay stock disponible
     */
    Venta agregarItem(String ventaId, SKU sku, Cantidad cantidad);

    /**
     * Elimina un item de una venta abierta.
     * 
     * @param ventaId el ID de la venta
     * @param itemId el ID del item a eliminar
     * @return la venta actualizada
     * @throws VentaNoEncontradaException si la venta no existe
     * @throws EstadoVentaInvalidoException si la venta no está en estado ABIERTA
     */
    Venta eliminarItem(String ventaId, String itemId);

    /**
     * Actualiza la cantidad de un item en una venta abierta.
     * 
     * @param ventaId el ID de la venta
     * @param itemId el ID del item
     * @param nuevaCantidad la nueva cantidad
     * @return la venta actualizada
     * @throws VentaNoEncontradaException si la venta no existe
     * @throws EstadoVentaInvalidoException si la venta no está en estado ABIERTA
     * @throws StockInsuficienteException si no hay stock disponible
     */
    Venta actualizarCantidadItem(String ventaId, String itemId, Cantidad nuevaCantidad);

    /**
     * Confirma una venta (verifica stock y cambia estado a CONFIRMADA).
     * 
     * @param ventaId el ID de la venta
     * @return la venta confirmada
     * @throws VentaNoEncontradaException si la venta no existe
     * @throws EstadoVentaInvalidoException si la venta no está en estado ABIERTA
     * @throws StockInsuficienteException si no hay stock disponible
     */
    Venta confirmarVenta(String ventaId);

    /**
     * Cancela una venta.
     * 
     * @param ventaId el ID de la venta
     * @return la venta cancelada
     * @throws VentaNoEncontradaException si la venta no existe
     * @throws EstadoVentaInvalidoException si la venta está en estado PAGADA
     */
    Venta cancelarVenta(String ventaId);
}
