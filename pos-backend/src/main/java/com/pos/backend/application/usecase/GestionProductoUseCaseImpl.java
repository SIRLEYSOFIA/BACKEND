package com.pos.backend.application.usecase;

import com.pos.backend.application.exception.ProductoNoEncontradoException;
import com.pos.backend.application.exception.SkuDuplicadoException;
import com.pos.backend.domain.model.Producto;
import com.pos.backend.domain.model.vo.SKU;
import com.pos.backend.domain.port.in.GestionProductoUseCase;
import com.pos.backend.domain.port.in.Page;
import com.pos.backend.domain.port.out.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación del caso de uso de gestión de productos.
 */
@Service
@Transactional
public class GestionProductoUseCaseImpl implements GestionProductoUseCase {
    
    private final ProductoRepository productoRepository;

    public GestionProductoUseCaseImpl(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Producto> listarProductos(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("El número de página debe ser mayor o igual a 0");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("El tamaño de página debe ser mayor a 0");
        }
        return productoRepository.findAll(page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public Producto obtenerProducto(SKU sku) {
        return productoRepository.findBySku(sku)
            .orElseThrow(() -> new ProductoNoEncontradoException(sku.getValor()));
    }

    @Override
    public Producto crearProducto(Producto producto) {
        if (productoRepository.existsBySku(producto.getSku())) {
            throw new SkuDuplicadoException(producto.getSku().getValor());
        }
        return productoRepository.save(producto);
    }

    @Override
    public Producto actualizarProducto(SKU sku, Producto productoActualizado) {
        Producto productoExistente = obtenerProducto(sku);
        productoExistente.actualizarDatos(
            productoActualizado.getNombre(),
            productoActualizado.getDescripcion(),
            productoActualizado.getPrecioUnitario()
        );
        return productoRepository.update(productoExistente);
    }
}
