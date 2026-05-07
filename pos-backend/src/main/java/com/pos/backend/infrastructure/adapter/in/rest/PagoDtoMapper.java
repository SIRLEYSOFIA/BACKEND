package com.pos.backend.infrastructure.adapter.in.rest;

import com.pos.backend.domain.model.Pago;
import com.pos.backend.infrastructure.adapter.in.rest.dto.PagoResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper para convertir entre DTOs REST y modelos de dominio de Pago.
 */
@Component
public class PagoDtoMapper {
    
    public PagoResponse toResponse(Pago pago) {
        if (pago == null) {
            return null;
        }
        
        return new PagoResponse(
            pago.getId(),
            pago.getVentaId(),
            pago.getMetodoPago().name(),
            pago.getMonto().getValor(),
            pago.getVuelto().getValor(),
            pago.getRegistradoEn()
        );
    }
}
