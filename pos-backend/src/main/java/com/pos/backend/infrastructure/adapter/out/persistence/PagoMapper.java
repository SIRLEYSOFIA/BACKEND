package com.pos.backend.infrastructure.adapter.out.persistence;

import com.pos.backend.domain.model.Pago;
import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.MetodoPago;
import org.springframework.stereotype.Component;

/**
 * Mapper manual para convertir entre Pago (dominio) y PagoEntity (persistencia).
 */
@Component
public class PagoMapper {
    
    public PagoEntity toEntity(Pago pago) {
        if (pago == null) {
            return null;
        }
        
        return new PagoEntity(
            pago.getId(),
            pago.getVentaId(),
            pago.getMetodoPago().name(),
            pago.getMonto().getValor(),
            pago.getVuelto().getValor(),
            pago.getRegistradoEn()
        );
    }

    public Pago toDomain(PagoEntity entity) {
        if (entity == null) {
            return null;
        }
        
        return Pago.reconstituir(
            entity.getId(),
            entity.getVentaId(),
            MetodoPago.valueOf(entity.getMetodoPago()),
            Dinero.de(entity.getMonto()),
            Dinero.de(entity.getVuelto()),
            entity.getRegistradoEn()
        );
    }
}
