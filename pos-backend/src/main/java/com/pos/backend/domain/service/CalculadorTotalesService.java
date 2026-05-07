package com.pos.backend.domain.service;

import com.pos.backend.domain.model.Venta;
import com.pos.backend.domain.model.vo.Dinero;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Servicio de dominio para cálculo de totales de ventas.
 * Responsable de calcular todos los montos: bruto, descuentos, impuestos y final.
 */
@Service
public class CalculadorTotalesService {
    
    private final BigDecimal tasaImpuesto;

    public CalculadorTotalesService(@Value("${pos.impuesto.tasa:0.19}") BigDecimal tasaImpuesto) {
        this.tasaImpuesto = tasaImpuesto;
    }

    /**
     * Calcula todos los totales de una venta y los asigna a la misma.
     * 
     * Proceso:
     * 1. Calcula totalBruto como suma de subtotales de items
     * 2. Calcula totalDescuentos basado en el porcentaje
     * 3. Calcula totalNeto (bruto - descuentos)
     * 4. Calcula totalImpuestos basado en totalNeto
     * 5. Calcula totalFinal (totalNeto + totalImpuestos)
     * 
     * @param venta la venta a calcular
     */
    public void recalcularTotales(Venta venta) {
        // 1. Calcular totalBruto
        Dinero totalBruto = venta.getItems().stream()
            .map(item -> item.getSubtotal())
            .reduce(Dinero.cero(), Dinero::sumar);

        // 2. Calcular totalDescuentos
        BigDecimal descuentoPct = venta.getDescuentoPct();
        Dinero totalDescuentos = totalBruto.multiplicar(descuentoPct.divide(new BigDecimal("100"), 10, java.math.RoundingMode.HALF_UP));

        // 3. Calcular totalNeto
        Dinero totalNeto = totalBruto.restar(totalDescuentos);

        // 4. Calcular totalImpuestos
        Dinero totalImpuestos = totalNeto.multiplicar(tasaImpuesto);

        // 5. Calcular totalFinal
        Dinero totalFinal = totalNeto.sumar(totalImpuestos);

        // Asignar los totales calculados a la venta
        venta.setTotales(totalBruto, totalDescuentos, totalImpuestos, totalFinal);
    }

    /**
     * Retorna la tasa de impuesto configurada.
     * 
     * @return la tasa de impuesto
     */
    public BigDecimal getTasaImpuesto() {
        return tasaImpuesto;
    }
}
