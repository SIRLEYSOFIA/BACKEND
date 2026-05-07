package com.pos.backend.domain.port.out;

import com.pos.backend.domain.model.Producto;
import com.pos.backend.domain.model.vo.SKU;
import java.util.Optional;

/**
 * Puerto de salida (Repositorio) para productos.
 * Define las operaciones de persistencia para productos.
 */
public interface ProductoRepository {
    /**
     * Busca un producto por su SKU.
     * 
     * @param sku el SKU del producto
     * @return Optional con el producto si existe
     */
    Optional<Producto> findBySku(SKU sku);

    /**
     * Verifica si un SKU ya existe.
     * 
     * @param sku el SKU a verificar
     * @return true si existe, false en caso contrario
     */
    boolean existsBySku(SKU sku);

    /**
     * Obtiene todos los productos con paginación.
     * 
     * @param page número de página (0-indexed)
     * @param size tamaño de página
     * @return página de productos
     */
    com.pos.backend.domain.port.in.Page<Producto> findAll(int page, int size);

    /**
     * Persiste un nuevo producto.
     * 
     * @param producto el producto a guardar
     * @return el producto guardado con ID asignado
     */
    Producto save(Producto producto);

    /**
     * Actualiza un producto existente.
     * 
     * @param producto el producto a actualizar
     * @return el producto actualizado
     */
    Producto update(Producto producto);

    /**
     * Obtiene un producto por su ID.
     * 
     * @param id el ID del producto
     * @return Optional con el producto si existe
     */
    Optional<Producto> findById(String id);
}
