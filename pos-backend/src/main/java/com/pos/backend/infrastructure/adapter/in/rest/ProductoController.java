package com.pos.backend.infrastructure.adapter.in.rest;

import com.pos.backend.domain.model.Producto;
import com.pos.backend.domain.model.vo.SKU;
import com.pos.backend.domain.port.in.GestionProductoUseCase;
import com.pos.backend.domain.port.in.Page;
import com.pos.backend.infrastructure.adapter.in.rest.dto.CrearProductoRequest;
import com.pos.backend.infrastructure.adapter.in.rest.dto.PageResponse;
import com.pos.backend.infrastructure.adapter.in.rest.dto.ProductoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la gestión de productos.
 */
@RestController
@RequestMapping("/v1/productos")
@Tag(name = "Productos", description = "API para gestión del catálogo de productos")
public class ProductoController {

    private final GestionProductoUseCase gestionProductoUseCase;
    private final ProductoDtoMapper mapper;

    public ProductoController(GestionProductoUseCase gestionProductoUseCase, ProductoDtoMapper mapper) {
        this.gestionProductoUseCase = gestionProductoUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "Listar productos", description = "Obtiene todos los productos con paginación")
    @ApiResponse(responseCode = "200", description = "Lista de productos obtenida exitosamente")
    public ResponseEntity<PageResponse<ProductoResponse>> listarProductos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Page<Producto> productosPage = gestionProductoUseCase.listarProductos(page, size);
        
        PageResponse<ProductoResponse> response = new PageResponse<>(
                productosPage.getContent().stream()
                        .map(mapper::toResponse)
                        .toList(),
                productosPage.getPageNumber(),
                productosPage.getPageSize(),
                productosPage.getTotalElements(),
                productosPage.getTotalPages()
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{sku}")
    @Operation(summary = "Obtener producto por SKU", description = "Obtiene un producto específico por su SKU")
    @ApiResponse(responseCode = "200", description = "Producto encontrado")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    public ResponseEntity<ProductoResponse> obtenerProducto(@PathVariable String sku) {
        Producto producto = gestionProductoUseCase.obtenerProducto(SKU.de(sku));
        return ResponseEntity.ok(mapper.toResponse(producto));
    }

    @PostMapping
    @Operation(summary = "Crear producto", description = "Crea un nuevo producto en el catálogo")
    @ApiResponse(responseCode = "201", description = "Producto creado exitosamente")
    @ApiResponse(responseCode = "409", description = "SKU duplicado")
    @ApiResponse(responseCode = "422", description = "Errores de validación")
    public ResponseEntity<ProductoResponse> crearProducto(@Valid @RequestBody CrearProductoRequest request) {
        Producto producto = mapper.toDomain(request);
        Producto productoCreado = gestionProductoUseCase.crearProducto(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(productoCreado));
    }

    @PutMapping("/{sku}")
    @Operation(summary = "Actualizar producto", description = "Actualiza un producto existente")
    @ApiResponse(responseCode = "200", description = "Producto actualizado exitosamente")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    @ApiResponse(responseCode = "422", description = "Errores de validación")
    public ResponseEntity<ProductoResponse> actualizarProducto(
            @PathVariable String sku,
            @Valid @RequestBody CrearProductoRequest request) {
        
        Producto productoActualizado = mapper.toDomain(request);
        Producto producto = gestionProductoUseCase.actualizarProducto(SKU.de(sku), productoActualizado);
        return ResponseEntity.ok(mapper.toResponse(producto));
    }
}
