package com.pos.backend.domain.port.in;

import com.pos.backend.domain.model.Pago;
import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.MetodoPago;

/**
 * Puerto de entrada (Use Case) para el procesamiento de pagos.
 */
public interface ProcesarPagoUseCase {
    /**
     * Registra un pago para una venta confirmada.
     * 
     * @param ventaId el ID de la venta a pagar
     * @param metodoPago el método de pago
     * @param monto el monto a pagar
     * @return el pago registrado
     * @throws VentaNoEncontradaException si la venta no existe
     * @throws EstadoVentaInvalidoException si la venta no está en estado CONFIRMADA
     * @throws PagoInsuficienteException si el monto es menor al total de la venta
     */
    Pago registrarPago(String ventaId, MetodoPago metodoPago, Dinero monto);
}
