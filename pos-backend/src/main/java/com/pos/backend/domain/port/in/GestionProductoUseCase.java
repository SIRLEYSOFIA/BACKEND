package com.pos.backend.domain.port.in;

import com.pos.backend.domain.model.Producto;
import com.pos.backend.domain.model.vo.SKU;
import java.util.List;

/**
 * Puerto de entrada (Use Case) para la gestión de productos.
 * Define las operaciones que se pueden realizar sobre el catálogo de productos.
 */
public interface GestionProductoUseCase {
    /**
     * Retorna todos los productos con paginación.
     * 
     * @param page número de página (0-indexed)
     * @param size tamaño de página
     * @return página de productos
     */
    Page<Producto> listarProductos(int page, int size);

    /**
     * Obtiene un producto por su SKU.
     * 
     * @param sku el SKU del producto
     * @return el producto encontrado
     * @throws ProductoNoEncontradoException si el producto no existe
     */
    Producto obtenerProducto(SKU sku);

    /**
     * Crea un nuevo producto.
     * 
     * @param producto el producto a crear
     * @return el producto creado con ID asignado
     * @throws SkuDuplicadoException si el SKU ya existe
     */
    Producto crearProducto(Producto producto);

    /**
     * Actualiza un producto existente.
     * 
     * @param sku el SKU del producto a actualizar
     * @param producto los nuevos datos del producto
     * @return el producto actualizado
     * @throws ProductoNoEncontradoException si el producto no existe
     */
    Producto actualizarProducto(SKU sku, Producto producto);
}
