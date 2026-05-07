package com.pos.backend.infrastructure.adapter.in.rest;

import com.pos.backend.domain.model.Pago;
import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.MetodoPago;
import com.pos.backend.domain.port.in.ProcesarPagoUseCase;
import com.pos.backend.infrastructure.adapter.in.rest.dto.PagoResponse;
import com.pos.backend.infrastructure.adapter.in.rest.dto.RegistrarPagoCashRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para el procesamiento de pagos.
 */
@RestController
@RequestMapping("/v1/ventas/{ventaId}/pagos")
@Tag(name = "Pagos", description = "API para procesamiento de pagos")
public class PagoController {

    private final ProcesarPagoUseCase procesarPagoUseCase;
    private final PagoDtoMapper mapper;

    public PagoController(ProcesarPagoUseCase procesarPagoUseCase, PagoDtoMapper mapper) {
        this.procesarPagoUseCase = procesarPagoUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Registrar pago", description = "Registra el pago de una venta confirmada")
    @ApiResponse(responseCode = "201", description = "Pago registrado exitosamente")
    @ApiResponse(responseCode = "404", description = "Venta no encontrada")
    @ApiResponse(responseCode = "422", description = "Venta no confirmada o monto insuficiente")
    public ResponseEntity<PagoResponse> registrarPago(
            @PathVariable String ventaId,
            @Valid @RequestBody RegistrarPagoCashRequest request) {
        
        Pago pago = procesarPagoUseCase.registrarPago(
                ventaId,
                MetodoPago.EFECTIVO,
                Dinero.de(request.getMontoRecibido())
        );
        
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(pago));
    }
}
