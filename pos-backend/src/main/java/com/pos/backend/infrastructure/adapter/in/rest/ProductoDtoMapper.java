package com.pos.backend.infrastructure.adapter.in.rest;

import com.pos.backend.domain.model.Producto;
import com.pos.backend.domain.model.vo.Cantidad;
import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.SKU;
import com.pos.backend.infrastructure.adapter.in.rest.dto.CrearProductoRequest;
import com.pos.backend.infrastructure.adapter.in.rest.dto.ProductoResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper para convertir entre DTOs REST y modelos de dominio de Producto.
 */
@Component
public class ProductoDtoMapper {
    
    public Producto toDomain(CrearProductoRequest request) {
        if (request == null) {
            return null;
        }
        
        return new Producto(
            SKU.de(request.getSku()),
            request.getNombre(),
            request.getDescripcion(),
            Dinero.de(request.getPrecioUnitario()),
            Cantidad.de(request.getStock())
        );
    }

    public ProductoResponse toResponse(Producto producto) {
        if (producto == null) {
            return null;
        }
        
        return new ProductoResponse(
            producto.getId(),
            producto.getSku().getValor(),
            producto.getNombre(),
            producto.getDescripcion(),
            producto.getPrecioUnitario().getValor(),
            producto.getStock().getValor(),
            producto.isActivo()
        );
    }
}
