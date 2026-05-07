package com.pos.backend.infrastructure.adapter.out.persistence;

import com.pos.backend.domain.model.Producto;
import com.pos.backend.domain.model.vo.Cantidad;
import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.SKU;
import org.springframework.stereotype.Component;

/**
 * Mapper manual para convertir entre Producto (dominio) y ProductoEntity (persistencia).
 */
@Component
public class ProductoMapper {
    
    public ProductoEntity toEntity(Producto producto) {
        if (producto == null) {
            return null;
        }
        
        return new ProductoEntity(
            producto.getId(),
            producto.getSku().getValor(),
            producto.getNombre(),
            producto.getDescripcion(),
            producto.getPrecioUnitario().getValor(),
            producto.getStock().getValor(),
            producto.isActivo()
        );
    }

    public Producto toDomain(ProductoEntity entity) {
        if (entity == null) {
            return null;
        }
        
        return Producto.reconstituir(
            entity.getId(),
            SKU.de(entity.getSku()),
            entity.getNombre(),
            entity.getDescripcion(),
            Dinero.de(entity.getPrecioUnitario()),
            Cantidad.de(entity.getStock()),
            entity.isActivo()
        );
    }
}
