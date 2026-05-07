package com.pos.backend.domain.port.out;

import com.pos.backend.domain.model.Venta;
import java.util.Optional;

/**
 * Puerto de salida (Repositorio) para ventas.
 * Define las operaciones de persistencia para ventas.
 */
public interface VentaRepository {
    /**
     * Obtiene una venta por su ID.
     * 
     * @param id el ID de la venta
     * @return Optional con la venta si existe
     */
    Optional<Venta> findById(String id);

    /**
     * Persiste una nueva venta.
     * 
     * @param venta la venta a guardar
     * @return la venta guardada
     */
    Venta save(Venta venta);

    /**
     * Actualiza una venta existente.
     * 
     * @param venta la venta a actualizar
     * @return la venta actualizada
     */
    Venta update(Venta venta);
}
