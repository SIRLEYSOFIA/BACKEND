package com.pos.backend.infrastructure.adapter.out.persistence;

import com.pos.backend.domain.model.ItemVenta;
import com.pos.backend.domain.model.vo.Cantidad;
import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.SKU;
import org.springframework.stereotype.Component;

/**
 * Mapper manual para convertir entre ItemVenta (dominio) e ItemVentaEntity (persistencia).
 */
@Component
public class ItemVentaMapper {
    
    public ItemVentaEntity toEntity(ItemVenta itemVenta) {
        if (itemVenta == null) {
            return null;
        }
        
        return new ItemVentaEntity(
            itemVenta.getId(),
            null, // ventaId será seteado por Venta
            itemVenta.getSku().getValor(),
            itemVenta.getNombreProducto(),
            itemVenta.getPrecioUnitario().getValor(),
            itemVenta.getCantidad().getValor(),
            itemVenta.getSubtotal().getValor()
        );
    }

    public ItemVenta toDomain(ItemVentaEntity entity) {
        if (entity == null) {
            return null;
        }
        
        return ItemVenta.reconstituir(
            entity.getId(),
            SKU.de(entity.getSku()),
            entity.getNombreProducto(),
            Dinero.de(entity.getPrecioUnitario()),
            Cantidad.de(entity.getCantidad())
        );
    }
}
