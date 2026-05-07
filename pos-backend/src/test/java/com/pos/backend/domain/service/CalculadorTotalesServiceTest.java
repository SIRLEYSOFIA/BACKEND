package com.pos.backend.domain.service;

import com.pos.backend.domain.model.ItemVenta;
import com.pos.backend.domain.model.Venta;
import com.pos.backend.domain.model.vo.Cantidad;
import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.SKU;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para CalculadorTotalesService.
 */
class CalculadorTotalesServiceTest {

    private CalculadorTotalesService calculadorTotales;
    private static final BigDecimal TASA_IMPUESTO = new BigDecimal("0.19");

    @BeforeEach
    void setUp() {
        calculadorTotales = new CalculadorTotalesService(TASA_IMPUESTO);
    }

    @Test
    @DisplayName("Debe calcular totales correctamente con un solo item")
    void debeCalcularTotalesConUnSoloItem() {
        // Given
        ItemVenta item = new ItemVenta(
                SKU.de("PROD-001"),
                "Producto Test",
                Dinero.de("100.00"),
                Cantidad.de(2)
        );
        Venta venta = new Venta(List.of(item), BigDecimal.ZERO);

        // When
        calculadorTotales.recalcularTotales(venta);

        // Then
        assertEquals(new BigDecimal("200.00"), venta.getTotalBruto().getValor());
        assertEquals(new BigDecimal("0.00"), venta.getTotalDescuentos().getValor());
        assertEquals(new BigDecimal("38.00"), venta.getTotalImpuestos().getValor());
        assertEquals(new BigDecimal("238.00"), venta.getTotalFinal().getValor());
    }

    @Test
    @DisplayName("Debe calcular totales correctamente con múltiples items")
    void debeCalcularTotalesConMultiplesItems() {
        // Given
        ItemVenta item1 = new ItemVenta(
                SKU.de("PROD-001"),
                "Producto 1",
                Dinero.de("50.00"),
                Cantidad.de(2)
        );
        ItemVenta item2 = new ItemVenta(
                SKU.de("PROD-002"),
                "Producto 2",
                Dinero.de("30.00"),
                Cantidad.de(3)
        );
        Venta venta = new Venta(List.of(item1, item2), BigDecimal.ZERO);

        // When
        calculadorTotales.recalcularTotales(venta);

        // Then
        assertEquals(new BigDecimal("190.00"), venta.getTotalBruto().getValor());
        assertEquals(new BigDecimal("0.00"), venta.getTotalDescuentos().getValor());
        assertEquals(new BigDecimal("36.10"), venta.getTotalImpuestos().getValor());
        assertEquals(new BigDecimal("226.10"), venta.getTotalFinal().getValor());
    }

    @Test
    @DisplayName("Debe calcular totales con descuento del 10%")
    void debeCalcularTotalesConDescuento10Pct() {
        // Given
        ItemVenta item = new ItemVenta(
                SKU.de("PROD-001"),
                "Producto Test",
                Dinero.de("100.00"),
                Cantidad.de(1)
        );
        Venta venta = new Venta(List.of(item), new BigDecimal("10.00"));

        // When
        calculadorTotales.recalcularTotales(venta);

        // Then
        assertEquals(new BigDecimal("100.00"), venta.getTotalBruto().getValor());
        assertEquals(new BigDecimal("10.00"), venta.getTotalDescuentos().getValor());
        assertEquals(new BigDecimal("17.10"), venta.getTotalImpuestos().getValor());
        assertEquals(new BigDecimal("107.10"), venta.getTotalFinal().getValor());
    }

    @Test
    @DisplayName("Debe calcular totales con descuento del 50%")
    void debeCalcularTotalesConDescuento50Pct() {
        // Given
        ItemVenta item = new ItemVenta(
                SKU.de("PROD-001"),
                "Producto Test",
                Dinero.de("100.00"),
                Cantidad.de(2)
        );
        Venta venta = new Venta(List.of(item), new BigDecimal("50.00"));

        // When
        calculadorTotales.recalcularTotales(venta);

        // Then
        assertEquals(new BigDecimal("200.00"), venta.getTotalBruto().getValor());
        assertEquals(new BigDecimal("100.00"), venta.getTotalDescuentos().getValor());
        assertEquals(new BigDecimal("19.00"), venta.getTotalImpuestos().getValor());
        assertEquals(new BigDecimal("119.00"), venta.getTotalFinal().getValor());
    }

    @Test
    @DisplayName("Debe calcular totales con descuento del 100%")
    void debeCalcularTotalesConDescuento100Pct() {
        // Given
        ItemVenta item = new ItemVenta(
                SKU.de("PROD-001"),
                "Producto Test",
                Dinero.de("100.00"),
                Cantidad.de(1)
        );
        Venta venta = new Venta(List.of(item), new BigDecimal("100.00"));

        // When
        calculadorTotales.recalcularTotales(venta);

        // Then
        assertEquals(new BigDecimal("100.00"), venta.getTotalBruto().getValor());
        assertEquals(new BigDecimal("100.00"), venta.getTotalDescuentos().getValor());
        assertEquals(new BigDecimal("0.00"), venta.getTotalImpuestos().getValor());
        assertEquals(new BigDecimal("0.00"), venta.getTotalFinal().getValor());
    }

    @Test
    @DisplayName("Debe calcular totales con precio mínimo")
    void debeCalcularTotalesConPrecioMinimo() {
        // Given
        ItemVenta item = new ItemVenta(
                SKU.de("PROD-001"),
                "Producto Test",
                Dinero.de("0.01"),
                Cantidad.de(1)
        );
        Venta venta = new Venta(List.of(item), BigDecimal.ZERO);

        // When
        calculadorTotales.recalcularTotales(venta);

        // Then
        assertEquals(new BigDecimal("0.01"), venta.getTotalBruto().getValor());
        assertEquals(new BigDecimal("0.00"), venta.getTotalDescuentos().getValor());
        assertEquals(new BigDecimal("0.00"), venta.getTotalImpuestos().getValor());
        assertEquals(new BigDecimal("0.01"), venta.getTotalFinal().getValor());
    }

    @Test
    @DisplayName("Debe redondear correctamente a 2 decimales")
    void debeRedondearCorrectamenteA2Decimales() {
        // Given
        ItemVenta item = new ItemVenta(
                SKU.de("PROD-001"),
                "Producto Test",
                Dinero.de("10.33"),
                Cantidad.de(3)
        );
        Venta venta = new Venta(List.of(item), BigDecimal.ZERO);

        // When
        calculadorTotales.recalcularTotales(venta);

        // Then
        assertEquals(new BigDecimal("30.99"), venta.getTotalBruto().getValor());
        assertEquals(new BigDecimal("5.89"), venta.getTotalImpuestos().getValor());
        assertEquals(new BigDecimal("36.88"), venta.getTotalFinal().getValor());
    }

    @Test
    @DisplayName("Debe retornar la tasa de impuesto configurada")
    void debeRetornarTasaImpuestoConfigurada() {
        assertEquals(TASA_IMPUESTO, calculadorTotales.getTasaImpuesto());
    }
}
