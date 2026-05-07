package com.pos.backend.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pos.backend.infrastructure.adapter.in.rest.dto.*;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de integración para la gestión de ventas.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VentaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String productoSku1;
    private String productoSku2;

    @BeforeEach
    void setUp() throws Exception {
        // Crear productos de prueba
        productoSku1 = "VENTA-PROD-001";
        productoSku2 = "VENTA-PROD-002";

        CrearProductoRequest producto1 = new CrearProductoRequest(
                productoSku1,
                "Producto Venta 1",
                "Descripción 1",
                new BigDecimal("100.00"),
                50
        );

        CrearProductoRequest producto2 = new CrearProductoRequest(
                productoSku2,
                "Producto Venta 2",
                "Descripción 2",
                new BigDecimal("50.00"),
                30
        );

        mockMvc.perform(post("/api/v1/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(producto1)));

        mockMvc.perform(post("/api/v1/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(producto2)));
    }

    @Test
    @DisplayName("Debe crear venta exitosamente")
    void debeCrearVentaExitosamente() throws Exception {
        // Given
        ItemVentaRequest item = new ItemVentaRequest(productoSku1, 2);
        CrearVentaRequest request = new CrearVentaRequest(
                List.of(item),
                BigDecimal.ZERO
        );

        // When & Then
        MvcResult result = mockMvc.perform(post("/api/v1/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ABIERTA"))
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items[0].sku").value(productoSku1))
                .andExpect(jsonPath("$.items[0].cantidad").value(2))
                .andExpect(jsonPath("$.totalBruto").value(200.00))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        VentaResponse response = objectMapper.readValue(responseBody, VentaResponse.class);
        assertNotNull(response.getId());
    }

    @Test
    @DisplayName("Debe completar flujo de venta: crear → confirmar → pagar")
    void debeCompletarFlujoVentaCompleto() throws Exception {
        // 1. Crear venta
        ItemVentaRequest item = new ItemVentaRequest(productoSku1, 1);
        CrearVentaRequest createRequest = new CrearVentaRequest(
                List.of(item),
                BigDecimal.ZERO
        );

        MvcResult createResult = mockMvc.perform(post("/api/v1/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        VentaResponse ventaCreada = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                VentaResponse.class
        );
        String ventaId = ventaCreada.getId();

        // 2. Confirmar venta
        mockMvc.perform(post("/api/v1/ventas/" + ventaId + "/confirmar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));

        // 3. Pagar venta
        RegistrarPagoCashRequest pagoRequest = new RegistrarPagoCashRequest(
                new BigDecimal("150.00")
        );

        mockMvc.perform(post("/api/v1/ventas/" + ventaId + "/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pagoRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.metodoPago").value("EFECTIVO"))
                .andExpect(jsonPath("$.monto").value(150.00))
                .andExpect(jsonPath("$.vuelto").exists());

        // 4. Verificar que la venta está pagada
        mockMvc.perform(get("/api/v1/ventas/" + ventaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PAGADA"));
    }

    @Test
    @DisplayName("Debe agregar item a venta abierta")
    void debeAgregarItemAVentaAbierta() throws Exception {
        // Given - Crear venta
        ItemVentaRequest item1 = new ItemVentaRequest(productoSku1, 1);
        CrearVentaRequest createRequest = new CrearVentaRequest(
                List.of(item1),
                BigDecimal.ZERO
        );

        MvcResult createResult = mockMvc.perform(post("/api/v1/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        VentaResponse ventaCreada = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                VentaResponse.class
        );

        // When - Agregar nuevo item
        AgregarItemRequest agregarRequest = new AgregarItemRequest(productoSku2, 2);

        // Then
        mockMvc.perform(post("/api/v1/ventas/" + ventaCreada.getId() + "/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(agregarRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items.length()").value(2));
    }

    @Test
    @DisplayName("Debe cancelar venta abierta")
    void debeCancelarVentaAbierta() throws Exception {
        // Given - Crear venta
        ItemVentaRequest item = new ItemVentaRequest(productoSku1, 1);
        CrearVentaRequest createRequest = new CrearVentaRequest(
                List.of(item),
                BigDecimal.ZERO
        );

        MvcResult createResult = mockMvc.perform(post("/api/v1/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        VentaResponse ventaCreada = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                VentaResponse.class
        );

        // When & Then - Cancelar venta
        mockMvc.perform(post("/api/v1/ventas/" + ventaCreada.getId() + "/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));
    }

    @Test
    @DisplayName("Debe retornar 422 si stock es insuficiente al confirmar")
    void debeRetornar422SiStockInsuficienteAlConfirmar() throws Exception {
        // Given - Crear venta con cantidad mayor al stock
        ItemVentaRequest item = new ItemVentaRequest(productoSku1, 100); // Stock es 50
        CrearVentaRequest createRequest = new CrearVentaRequest(
                List.of(item),
                BigDecimal.ZERO
        );

        MvcResult createResult = mockMvc.perform(post("/api/v1/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        VentaResponse ventaCreada = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                VentaResponse.class
        );

        // When & Then - Intentar confirmar
        mockMvc.perform(post("/api/v1/ventas/" + ventaCreada.getId() + "/confirmar"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.details.sku").value(productoSku1));
    }

    @Test
    @DisplayName("Debe retornar 422 si se intenta pagar venta no confirmada")
    void debeRetornar422SiPagarVentaNoConfirmada() throws Exception {
        // Given - Crear venta (estado ABIERTA)
        ItemVentaRequest item = new ItemVentaRequest(productoSku1, 1);
        CrearVentaRequest createRequest = new CrearVentaRequest(
                List.of(item),
                BigDecimal.ZERO
        );

        MvcResult createResult = mockMvc.perform(post("/api/v1/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        VentaResponse ventaCreada = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                VentaResponse.class
        );

        // When & Then - Intentar pagar sin confirmar
        RegistrarPagoCashRequest pagoRequest = new RegistrarPagoCashRequest(
                new BigDecimal("150.00")
        );

        mockMvc.perform(post("/api/v1/ventas/" + ventaCreada.getId() + "/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pagoRequest)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    @DisplayName("Debe calcular totales correctamente con descuento")
    void debeCalcularTotalesConDescuento() throws Exception {
        // Given
        ItemVentaRequest item = new ItemVentaRequest(productoSku1, 2); // 2 x 100 = 200
        CrearVentaRequest request = new CrearVentaRequest(
                List.of(item),
                new BigDecimal("10.00") // 10% descuento
        );

        // When & Then
        mockMvc.perform(post("/api/v1/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalBruto").value(200.00))
                .andExpect(jsonPath("$.totalDescuentos").value(20.00))
                .andExpect(jsonPath("$.totalImpuestos").value(34.20)) // (200-20) * 0.19
                .andExpect(jsonPath("$.totalFinal").value(214.20)); // 200 - 20 + 34.20
    }
}
