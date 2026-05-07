package com.pos.backend.infrastructure.adapter.in.rest;

import com.pos.backend.domain.model.ItemVenta;
import com.pos.backend.domain.model.Producto;
import com.pos.backend.domain.model.Venta;
import com.pos.backend.domain.model.vo.Cantidad;
import com.pos.backend.domain.model.vo.SKU;
import com.pos.backend.domain.port.in.GestionProductoUseCase;
import com.pos.backend.domain.port.in.GestionVentaUseCase;
import com.pos.backend.infrastructure.adapter.in.rest.dto.AgregarItemRequest;
import com.pos.backend.infrastructure.adapter.in.rest.dto.CrearVentaRequest;
import com.pos.backend.infrastructure.adapter.in.rest.dto.ItemVentaRequest;
import com.pos.backend.infrastructure.adapter.in.rest.dto.VentaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador REST para la gestión de ventas.
 */
@RestController
@RequestMapping("/v1/ventas")
@Tag(name = "Ventas", description = "API para gestión de ventas")
public class VentaController {

    private final GestionVentaUseCase gestionVentaUseCase;
    private final GestionProductoUseCase gestionProductoUseCase;
    private final VentaDtoMapper mapper;

    public VentaController(GestionVentaUseCase gestionVentaUseCase,
                          GestionProductoUseCase gestionProductoUseCase,
                          VentaDtoMapper mapper) {
        this.gestionVentaUseCase = gestionVentaUseCase;
        this.gestionProductoUseCase = gestionProductoUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Crear venta", description = "Crea una nueva venta en estado ABIERTA")
    @ApiResponse(responseCode = "201", description = "Venta creada exitosamente")
    @ApiResponse(responseCode = "422", description = "Errores de validación")
    public ResponseEntity<VentaResponse> crearVenta(@Valid @RequestBody CrearVentaRequest request) {
        // Convertir los items del request a ItemVenta del dominio
        List<ItemVenta> items = new ArrayList<>();
        for (ItemVentaRequest itemRequest : request.getItems()) {
            Producto producto = gestionProductoUseCase.obtenerProducto(SKU.de(itemRequest.getSku()));
            ItemVenta item = new ItemVenta(
                    producto.getSku(),
                    producto.getNombre(),
                    producto.getPrecioUnitario(),
                    Cantidad.de(itemRequest.getCantidad())
            );
            items.add(item);
        }
        
        Venta venta = gestionVentaUseCase.crearVenta(items, request.getDescuentoPct());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(venta));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener venta", description = "Obtiene una venta por su ID")
    @ApiResponse(responseCode = "200", description = "Venta encontrada")
    @ApiResponse(responseCode = "404", description = "Venta no encontrada")
    public ResponseEntity<VentaResponse> obtenerVenta(@PathVariable String id) {
        Venta venta = gestionVentaUseCase.obtenerVenta(id);
        return ResponseEntity.ok(mapper.toResponse(venta));
    }

    @PostMapping("/{id}/items")
    @Operation(summary = "Agregar item", description = "Agrega un item a una venta abierta")
    @ApiResponse(responseCode = "200", description = "Item agregado exitosamente")
    @ApiResponse(responseCode = "404", description = "Venta no encontrada")
    @ApiResponse(responseCode = "422", description = "Venta no está en estado ABIERTA o stock insuficiente")
    public ResponseEntity<VentaResponse> agregarItem(
            @PathVariable String id,
            @Valid @RequestBody AgregarItemRequest request) {
        
        Venta venta = gestionVentaUseCase.agregarItem(
                id,
                SKU.de(request.getSku()),
                Cantidad.de(request.getCantidad())
        );
        return ResponseEntity.ok(mapper.toResponse(venta));
    }

    @DeleteMapping("/{id}/items/{itemId}")
    @Operation(summary = "Eliminar item", description = "Elimina un item de una venta abierta")
    @ApiResponse(responseCode = "200", description = "Item eliminado exitosamente")
    @ApiResponse(responseCode = "404", description = "Venta no encontrada")
    @ApiResponse(responseCode = "422", description = "Venta no está en estado ABIERTA")
    public ResponseEntity<VentaResponse> eliminarItem(
            @PathVariable String id,
            @PathVariable String itemId) {
        
        Venta venta = gestionVentaUseCase.eliminarItem(id, itemId);
        return ResponseEntity.ok(mapper.toResponse(venta));
    }

    @PostMapping("/{id}/confirmar")
    @Operation(summary = "Confirmar venta", description = "Confirma una venta verificando stock")
    @ApiResponse(responseCode = "200", description = "Venta confirmada exitosamente")
    @ApiResponse(responseCode = "404", description = "Venta no encontrada")
    @ApiResponse(responseCode = "422", description = "Stock insuficiente o estado inválido")
    public ResponseEntity<VentaResponse> confirmarVenta(@PathVariable String id) {
        Venta venta = gestionVentaUseCase.confirmarVenta(id);
        return ResponseEntity.ok(mapper.toResponse(venta));
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar venta", description = "Cancela una venta")
    @ApiResponse(responseCode = "200", description = "Venta cancelada exitosamente")
    @ApiResponse(responseCode = "404", description = "Venta no encontrada")
    @ApiResponse(responseCode = "422", description = "Estado inválido para cancelar")
    public ResponseEntity<VentaResponse> cancelarVenta(@PathVariable String id) {
        Venta venta = gestionVentaUseCase.cancelarVenta(id);
        return ResponseEntity.ok(mapper.toResponse(venta));
    }
}
