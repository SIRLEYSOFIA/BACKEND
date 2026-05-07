package com.pos.backend.infrastructure.adapter.out.persistence;

import com.pos.backend.domain.model.ItemVenta;
import com.pos.backend.domain.model.Venta;
import com.pos.backend.domain.model.vo.Cantidad;
import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.EstadoVenta;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper manual para convertir entre Venta (dominio) y VentaEntity (persistencia).
 */
@Component
public class VentaMapper {
    
    private final ItemVentaMapper itemVentaMapper;

    public VentaMapper(ItemVentaMapper itemVentaMapper) {
        this.itemVentaMapper = itemVentaMapper;
    }

    public VentaEntity toEntity(Venta venta) {
        if (venta == null) {
            return null;
        }
        
        List<ItemVentaEntity> itemsEntity = venta.getItems().stream()
            .map(itemVentaMapper::toEntity)
            .peek(item -> item.setVentaId(venta.getId()))
            .toList();
        
        return new VentaEntity(
            venta.getId(),
            itemsEntity,
            venta.getEstado().name(),
            venta.getDescuentoPct(),
            venta.getTotalBruto().getValor(),
            venta.getTotalDescuentos().getValor(),
            venta.getTotalImpuestos().getValor(),
            venta.getTotalFinal().getValor(),
            venta.getCreadoEn(),
            venta.getActualizadoEn()
        );
    }

    public Venta toDomain(VentaEntity entity) {
        if (entity == null) {
            return null;
        }
        
        List<ItemVenta> items = entity.getItems().stream()
            .map(itemVentaMapper::toDomain)
            .toList();
        
        return Venta.reconstituir(
            entity.getId(),
            items,
            EstadoVenta.valueOf(entity.getEstado()),
            entity.getDescuentoPct(),
            Dinero.de(entity.getTotalBruto()),
            Dinero.de(entity.getTotalDescuentos()),
            Dinero.de(entity.getTotalImpuestos()),
            Dinero.de(entity.getTotalFinal()),
            entity.getCreadoEn(),
            entity.getActualizadoEn()
        );
    }
}
