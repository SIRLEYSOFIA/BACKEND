package com.pos.backend.infrastructure.adapter.in.rest;

import com.pos.backend.domain.model.ItemVenta;
import com.pos.backend.domain.model.Venta;
import com.pos.backend.infrastructure.adapter.in.rest.dto.CrearVentaRequest;
import com.pos.backend.infrastructure.adapter.in.rest.dto.ItemVentaRequest;
import com.pos.backend.infrastructure.adapter.in.rest.dto.ItemVentaResponse;
import com.pos.backend.infrastructure.adapter.in.rest.dto.VentaResponse;
import com.pos.backend.domain.model.vo.Cantidad;
import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.SKU;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper para convertir entre DTOs REST y modelos de dominio de Venta.
 */
@Component
public class VentaDtoMapper {
    
    public List<ItemVenta> toDomainItems(List<ItemVentaRequest> requests) {
        if (requests == null) {
            return List.of();
        }
        
        return requests.stream()
            .map(this::toDomainItem)
            .toList();
    }

    private ItemVenta toDomainItem(ItemVentaRequest request) {
        // Nota: Estos items no tendrán precio ni nombre porque vienen del request
        // El precio y nombre se obtendrán del catálogo en el use case
        return null; // Será ignorado en el caso de uso
    }

    public VentaResponse toResponse(Venta venta) {
        if (venta == null) {
            return null;
        }
        
        List<ItemVentaResponse> items = venta.getItems().stream()
            .map(this::toResponseItem)
            .toList();
        
        return new VentaResponse(
            venta.getId(),
            items,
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

    private ItemVentaResponse toResponseItem(ItemVenta item) {
        return new ItemVentaResponse(
            item.getId(),
            item.getSku().getValor(),
            item.getNombreProducto(),
            item.getPrecioUnitario().getValor(),
            item.getCantidad().getValor(),
            item.getSubtotal().getValor()
        );
    }
}
