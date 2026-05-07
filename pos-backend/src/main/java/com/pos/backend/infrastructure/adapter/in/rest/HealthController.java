package com.pos.backend.infrastructure.adapter.in.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Controlador REST para verificar el estado de salud de la aplicación.
 */
@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Health", description = "API para verificar el estado del sistema")
public class HealthController {

    @GetMapping
    @Operation(summary = "Health check", description = "Verifica el estado operativo del sistema")
    @ApiResponse(responseCode = "200", description = "Sistema operativo")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(response);
    }
}
