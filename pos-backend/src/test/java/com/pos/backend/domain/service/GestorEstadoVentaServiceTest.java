package com.pos.backend.domain.service;

import com.pos.backend.domain.model.vo.EstadoVenta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para GestorEstadoVentaService.
 */
class GestorEstadoVentaServiceTest {

    private GestorEstadoVentaService gestorEstado;

    @BeforeEach
    void setUp() {
        gestorEstado = new GestorEstadoVentaService();
    }

    @Test
    @DisplayName("Debe permitir transición de ABIERTA a CONFIRMADA")
    void debePermitirTransicionAbertaAConfirmada() {
        assertTrue(gestorEstado.validarTransicion(EstadoVenta.ABIERTA, EstadoVenta.CONFIRMADA));
    }

    @Test
    @DisplayName("Debe permitir transición de ABIERTA a CANCELADA")
    void debePermitirTransicionAbertaACancelada() {
        assertTrue(gestorEstado.validarTransicion(EstadoVenta.ABIERTA, EstadoVenta.CANCELADA));
    }

    @Test
    @DisplayName("Debe permitir transición de CONFIRMADA a PAGADA")
    void debePermitirTransicionConfirmadaAPagada() {
        assertTrue(gestorEstado.validarTransicion(EstadoVenta.CONFIRMADA, EstadoVenta.PAGADA));
    }

    @Test
    @DisplayName("Debe permitir transición de CONFIRMADA a CANCELADA")
    void debePermitirTransicionConfirmadaACancelada() {
        assertTrue(gestorEstado.validarTransicion(EstadoVenta.CONFIRMADA, EstadoVenta.CANCELADA));
    }

    @Test
    @DisplayName("No debe permitir transición de ABIERTA a PAGADA")
    void noDebePermitirTransicionAbertaAPagada() {
        assertFalse(gestorEstado.validarTransicion(EstadoVenta.ABIERTA, EstadoVenta.PAGADA));
    }

    @Test
    @DisplayName("No debe permitir transición de CONFIRMADA a ABIERTA")
    void noDebePermitirTransicionConfirmadaAAbierta() {
        assertFalse(gestorEstado.validarTransicion(EstadoVenta.CONFIRMADA, EstadoVenta.ABIERTA));
    }

    @Test
    @DisplayName("No debe permitir transición desde PAGADA")
    void noDebePermitirTransicionDesdePagada() {
        assertThrows(IllegalStateException.class, () ->
                gestorEstado.validarTransicion(EstadoVenta.PAGADA, EstadoVenta.ABIERTA)
        );
        assertThrows(IllegalStateException.class, () ->
                gestorEstado.validarTransicion(EstadoVenta.PAGADA, EstadoVenta.CONFIRMADA)
        );
        assertThrows(IllegalStateException.class, () ->
                gestorEstado.validarTransicion(EstadoVenta.PAGADA, EstadoVenta.CANCELADA)
        );
    }

    @Test
    @DisplayName("No debe permitir transición desde CANCELADA")
    void noDebePermitirTransicionDesdeCancelada() {
        assertThrows(IllegalStateException.class, () ->
                gestorEstado.validarTransicion(EstadoVenta.CANCELADA, EstadoVenta.ABIERTA)
        );
        assertThrows(IllegalStateException.class, () ->
                gestorEstado.validarTransicion(EstadoVenta.CANCELADA, EstadoVenta.CONFIRMADA)
        );
        assertThrows(IllegalStateException.class, () ->
                gestorEstado.validarTransicion(EstadoVenta.CANCELADA, EstadoVenta.PAGADA)
        );
    }

    @Test
    @DisplayName("No debe permitir transición al mismo estado")
    void noDebePermitirTransicionAlMismoEstado() {
        assertThrows(IllegalStateException.class, () ->
                gestorEstado.validarTransicion(EstadoVenta.ABIERTA, EstadoVenta.ABIERTA)
        );
        assertThrows(IllegalStateException.class, () ->
                gestorEstado.validarTransicion(EstadoVenta.CONFIRMADA, EstadoVenta.CONFIRMADA)
        );
    }

    @Test
    @DisplayName("Debe retornar estado CONFIRMADA al confirmar")
    void debeRetornarEstadoConfirmadaAlConfirmar() {
        assertEquals(EstadoVenta.CONFIRMADA, gestorEstado.getEstadoAlConfirmar());
    }

    @Test
    @DisplayName("Debe retornar estado PAGADA al pagar")
    void debeRetornarEstadoPagadaAlPagar() {
        assertEquals(EstadoVenta.PAGADA, gestorEstado.getEstadoAlPagar());
    }

    @Test
    @DisplayName("Debe retornar estado CANCELADA al cancelar")
    void debeRetornarEstadoCanceladaAlCancelar() {
        assertEquals(EstadoVenta.CANCELADA, gestorEstado.getEstadoAlCancelar());
    }
}
