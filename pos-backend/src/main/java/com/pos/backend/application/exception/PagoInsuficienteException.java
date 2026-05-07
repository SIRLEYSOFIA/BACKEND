package com.pos.backend.application.exception;

import com.pos.backend.domain.model.vo.Dinero;

/**
 * Excepción lanzada cuando el monto pagado es insuficiente.
 */
public class PagoInsuficienteException extends PosException {
    private final Dinero montoSolicitado;
    private final Dinero montoFaltante;

    public PagoInsuficienteException(Dinero montoSolicitado, Dinero montoRecibido) {
        super(String.format("Pago insuficiente. Solicitado: %s, Recibido: %s",
                montoSolicitado, montoRecibido));
        this.montoSolicitado = montoSolicitado;
        this.montoFaltante = montoSolicitado.restar(montoRecibido);
    }

    public Dinero getMontoSolicitado() {
        return montoSolicitado;
    }

    public Dinero getMontoFaltante() {
        return montoFaltante;
    }
}
