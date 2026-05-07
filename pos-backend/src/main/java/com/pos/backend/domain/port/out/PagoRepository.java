package com.pos.backend.domain.port.out;

import com.pos.backend.domain.model.Pago;

/**
 * Puerto de salida (Repositorio) para pagos.
 * Define las operaciones de persistencia para pagos.
 */
public interface PagoRepository {
    /**
     * Persiste un nuevo pago.
     * 
     * @param pago el pago a guardar
     * @return el pago guardado
     */
    Pago save(Pago pago);
}
