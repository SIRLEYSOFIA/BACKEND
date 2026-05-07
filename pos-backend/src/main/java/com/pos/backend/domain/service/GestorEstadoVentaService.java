package com.pos.backend.domain.service;

import com.pos.backend.domain.model.vo.EstadoVenta;

/**
 * Servicio de dominio que gestiona las transiciones de estado de una venta.
 * Valida que las transiciones sean permitidas según la máquina de estados.
 */
public class GestorEstadoVentaService {

    /**
     * Valida si es posible transicionar de un estado a otro.
     * 
     * Transiciones válidas:
     * - ABIERTA → CONFIRMADA (confirmar venta)
     * - ABIERTA → CANCELADA (cancelar venta)
     * - CONFIRMADA → PAGADA (registrar pago)
     * - CONFIRMADA → CANCELADA (cancelar venta confirmada)
     * - PAGADA → (final, no se puede transicionar)
     * - CANCELADA → (final, no se puede transicionar)
     * 
     * @param estadoActual el estado actual de la venta
     * @param estadoDestino el estado destino
     * @return true si la transición es válida
     * @throws IllegalStateException si la transición no es válida
     */
    public boolean validarTransicion(EstadoVenta estadoActual, EstadoVenta estadoDestino) {
        if (estadoActual == estadoDestino) {
            throw new IllegalStateException(
                String.format("La venta ya está en estado %s", estadoActual)
            );
        }

        return switch (estadoActual) {
            case ABIERTA -> estadoDestino == EstadoVenta.CONFIRMADA || estadoDestino == EstadoVenta.CANCELADA;
            case CONFIRMADA -> estadoDestino == EstadoVenta.PAGADA || estadoDestino == EstadoVenta.CANCELADA;
            case PAGADA, CANCELADA -> throw new IllegalStateException(
                String.format("No se puede realizar transición desde estado %s", estadoActual)
            );
        };
    }

    /**
     * Obtiene el siguiente estado permitido tras la confirmación de una venta.
     * 
     * @return el estado CONFIRMADA
     */
    public EstadoVenta getEstadoAlConfirmar() {
        return EstadoVenta.CONFIRMADA;
    }

    /**
     * Obtiene el siguiente estado permitido tras el pago de una venta.
     * 
     * @return el estado PAGADA
     */
    public EstadoVenta getEstadoAlPagar() {
        return EstadoVenta.PAGADA;
    }

    /**
     * Obtiene el siguiente estado permitido al cancelar una venta.
     * 
     * @return el estado CANCELADA
     */
    public EstadoVenta getEstadoAlCancelar() {
        return EstadoVenta.CANCELADA;
    }
}
