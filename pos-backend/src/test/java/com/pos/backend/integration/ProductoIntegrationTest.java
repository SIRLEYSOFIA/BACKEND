package com.pos.backend.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pos.backend.infrastructure.adapter.in.rest.dto.CrearProductoRequest;
import com.pos.backend.infrastructure.adapter.in.rest.dto.ProductoResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de integración para la gestión de productos.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Debe crear producto exitosamente")
    void debeCrearProductoExitosamente() throws Exception {
        // Given
        CrearProductoRequest request = new CrearProductoRequest(
                "PROD-INT-001",
                "Producto Integración",
                "Descripción de prueba",
                new BigDecimal("50.00"),
                100
        );

        // When & Then
        MvcResult result = mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sku").value("PROD-INT-001"))
                .andExpect(jsonPath("$.nombre").value("Producto Integración"))
                .andExpect(jsonPath("$.precioUnitario").value(50.00))
                .andExpect(jsonPath("$.stock").value(100))
                .andExpect(jsonPath("$.activo").value(true))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        ProductoResponse response = objectMapper.readValue(responseBody, ProductoResponse.class);
        assertNotNull(response.getId());
    }

    @Test
    @DisplayName("Debe obtener producto por SKU")
    void debeObtenerProductoPorSku() throws Exception {
        // Given - Crear producto primero
        CrearProductoRequest request = new CrearProductoRequest(
                "PROD-INT-002",
                "Producto Test",
                "Descripción",
                new BigDecimal("75.50"),
                50
        );
        mockMvc.perform(post("/api/v1/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        // When & Then
        mockMvc.perform(get("/api/v1/productos/PROD-INT-002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("PROD-INT-002"))
                .andExpect(jsonPath("$.nombre").value("Producto Test"))
                .andExpect(jsonPath("$.precioUnitario").value(75.50));
    }

    @Test
    @DisplayName("Debe retornar 404 si producto no existe")
    void debeRetornar404SiProductoNoExiste() throws Exception {
        mockMvc.perform(get("/api/v1/productos/PROD-INEXISTENTE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    @DisplayName("Debe retornar 409 si SKU está duplicado")
    void debeRetornar409SiSkuDuplicado() throws Exception {
        // Given - Crear producto primero
        CrearProductoRequest request = new CrearProductoRequest(
                "PROD-INT-003",
                "Producto Original",
                "Descripción",
                new BigDecimal("100.00"),
                10
        );
        mockMvc.perform(post("/api/v1/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        // When & Then - Intentar crear con mismo SKU
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    @DisplayName("Debe actualizar producto exitosamente")
    void debeActualizarProductoExitosamente() throws Exception {
        // Given - Crear producto primero
        CrearProductoRequest createRequest = new CrearProductoRequest(
                "PROD-INT-004",
                "Producto Original",
                "Descripción original",
                new BigDecimal("100.00"),
                10
        );
        mockMvc.perform(post("/api/v1/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)));

        // When - Actualizar producto
        CrearProductoRequest updateRequest = new CrearProductoRequest(
                "PROD-INT-004",
                "Producto Actualizado",
                "Descripción actualizada",
                new BigDecimal("150.00"),
                20
        );

        // Then
        mockMvc.perform(put("/api/v1/productos/PROD-INT-004")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Producto Actualizado"))
                .andExpect(jsonPath("$.precioUnitario").value(150.00))
                .andExpect(jsonPath("$.stock").value(20));
    }

    @Test
    @DisplayName("Debe listar productos con paginación")
    void debeListarProductosConPaginacion() throws Exception {
        // Given - Crear varios productos
        for (int i = 1; i <= 3; i++) {
            CrearProductoRequest request = new CrearProductoRequest(
                    "PROD-PAGE-" + i,
                    "Producto " + i,
                    "Descripción " + i,
                    new BigDecimal("10.00"),
                    10
            );
            mockMvc.perform(post("/api/v1/productos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)));
        }

        // When & Then
        mockMvc.perform(get("/api/v1/productos")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10));
    }

    @Test
    @DisplayName("Debe retornar 422 si precio es inválido")
    void debeRetornar422SiPrecioInvalido() throws Exception {
        // Given
        CrearProductoRequest request = new CrearProductoRequest(
                "PROD-INT-005",
                "Producto Test",
                "Descripción",
                new BigDecimal("0.00"), // Precio inválido
                10
        );

        // When & Then
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }
}
