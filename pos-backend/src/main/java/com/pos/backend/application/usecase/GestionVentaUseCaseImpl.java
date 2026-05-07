package com.pos.backend.application.usecase;

import com.pos.backend.application.exception.EstadoVentaInvalidoException;
import com.pos.backend.application.exception.ProductoNoEncontradoException;
import com.pos.backend.application.exception.StockInsuficienteException;
import com.pos.backend.application.exception.VentaNoEncontradaException;
import com.pos.backend.domain.model.ItemVenta;
import com.pos.backend.domain.model.Producto;
import com.pos.backend.domain.model.Venta;
import com.pos.backend.domain.model.vo.Cantidad;
import com.pos.backend.domain.model.vo.EstadoVenta;
import com.pos.backend.domain.model.vo.SKU;
import com.pos.backend.domain.port.in.GestionVentaUseCase;
import com.pos.backend.domain.port.out.ProductoRepository;
import com.pos.backend.domain.port.out.VentaRepository;
import com.pos.backend.domain.service.CalculadorTotalesService;
import com.pos.backend.domain.service.GestorEstadoVentaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Implementación del caso de uso de gestión de ventas.
 */
@Service
@Transactional
public class GestionVentaUseCaseImpl implements GestionVentaUseCase {
    
    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final CalculadorTotalesService calculadorTotales;
    private final GestorEstadoVentaService gestorEstado;

    public GestionVentaUseCaseImpl(VentaRepository ventaRepository,
                                  ProductoRepository productoRepository,
                                  CalculadorTotalesService calculadorTotales,
                                  GestorEstadoVentaService gestorEstado) {
        this.ventaRepository = ventaRepository;
        this.productoRepository = productoRepository;
        this.calculadorTotales = calculadorTotales;
        this.gestorEstado = gestorEstado;
    }

    @Override
    public Venta crearVenta(List<ItemVenta> items, BigDecimal descuentoPct) {
        Venta venta = new Venta(items, descuentoPct);
        calculadorTotales.recalcularTotales(venta);
        return ventaRepository.save(venta);
    }

    @Override
    @Transactional(readOnly = true)
    public Venta obtenerVenta(String id) {
        return ventaRepository.findById(id)
            .orElseThrow(() -> new VentaNoEncontradaException(id));
    }

    @Override
    public Venta agregarItem(String ventaId, SKU sku, Cantidad cantidad) {
        Venta venta = obtenerVenta(ventaId);
        
        if (!venta.getEstado().equals(EstadoVenta.ABIERTA)) {
            throw new EstadoVentaInvalidoException(venta.getEstado(), "agregar ítems a");
        }

        Producto producto = productoRepository.findBySku(sku)
            .orElseThrow(() -> new ProductoNoEncontradoException(sku.getValor()));

        if (!producto.tieneStockDisponible(cantidad)) {
            throw new StockInsuficienteException(
                sku.getValor(),
                producto.getStock().getValor(),
                cantidad.getValor()
            );
        }

        ItemVenta nuevoItem = new ItemVenta(
            sku,
            producto.getNombre(),
            producto.getPrecioUnitario(),
            cantidad
        );
        
        venta.agregarItem(nuevoItem);
        calculadorTotales.recalcularTotales(venta);
        
        return ventaRepository.update(venta);
    }

    @Override
    public Venta eliminarItem(String ventaId, String itemId) {
        Venta venta = obtenerVenta(ventaId);
        
        if (!venta.getEstado().equals(EstadoVenta.ABIERTA)) {
            throw new EstadoVentaInvalidoException(venta.getEstado(), "eliminar ítems de");
        }

        venta.eliminarItem(itemId);
        calculadorTotales.recalcularTotales(venta);
        
        return ventaRepository.update(venta);
    }

    @Override
    public Venta actualizarCantidadItem(String ventaId, String itemId, Cantidad nuevaCantidad) {
        Venta venta = obtenerVenta(ventaId);
        
        if (!venta.getEstado().equals(EstadoVenta.ABIERTA)) {
            throw new EstadoVentaInvalidoException(venta.getEstado(), "modificar ítems de");
        }

        ItemVenta item = venta.getItems().stream()
            .filter(i -> i.getId().equals(itemId))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Item no encontrado en la venta"));

        Producto producto = productoRepository.findBySku(item.getSku())
            .orElseThrow(() -> new ProductoNoEncontradoException(item.getSku().getValor()));

        if (!producto.tieneStockDisponible(nuevaCantidad)) {
            throw new StockInsuficienteException(
                item.getSku().getValor(),
                producto.getStock().getValor(),
                nuevaCantidad.getValor()
            );
        }

        venta.actualizarCantidadItem(itemId, nuevaCantidad);
        calculadorTotales.recalcularTotales(venta);
        
        return ventaRepository.update(venta);
    }

    @Override
    public Venta confirmarVenta(String ventaId) {
        Venta venta = obtenerVenta(ventaId);
        
        if (!venta.getEstado().equals(EstadoVenta.ABIERTA)) {
            throw new EstadoVentaInvalidoException(venta.getEstado(), "confirmar");
        }

        // Verificar stock para todos los items
        for (ItemVenta item : venta.getItems()) {
            Producto producto = productoRepository.findBySku(item.getSku())
                .orElseThrow(() -> new ProductoNoEncontradoException(item.getSku().getValor()));

            if (!producto.tieneStockDisponible(item.getCantidad())) {
                throw new StockInsuficienteException(
                    item.getSku().getValor(),
                    producto.getStock().getValor(),
                    item.getCantidad().getValor()
                );
            }
        }

        venta.confirmar();
        return ventaRepository.update(venta);
    }

    @Override
    public Venta cancelarVenta(String ventaId) {
        Venta venta = obtenerVenta(ventaId);
        
        if (venta.getEstado().equals(EstadoVenta.PAGADA)) {
            throw new EstadoVentaInvalidoException(venta.getEstado(), "cancelar");
        }

        if (venta.getEstado().equals(EstadoVenta.CANCELADA)) {
            throw new EstadoVentaInvalidoException(
                "La venta ya está cancelada",
                venta.getEstado()
            );
        }

        venta.cancelar();
        return ventaRepository.update(venta);
    }
}
