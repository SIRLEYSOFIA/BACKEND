package com.pos.backend.domain.model.vo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Value Object que encapsula un valor monetario.
 * Garantiza escala de 2 decimales y redondeo HALF_UP.
 */
public class Dinero {
    public static final BigDecimal ESCALA = new BigDecimal("0.01");
    private static final RoundingMode MODO_REDONDEO = RoundingMode.HALF_UP;

    private final BigDecimal cantidad;

    private Dinero(BigDecimal cantidad) {
        this.cantidad = Objects.requireNonNull(cantidad, "La cantidad no puede ser nula")
                .setScale(2, MODO_REDONDEO);
        validar();
    }

    public static Dinero de(BigDecimal cantidad) {
        return new Dinero(cantidad);
    }

    public static Dinero de(String cantidad) {
        return de(new BigDecimal(cantidad));
    }

    public static Dinero de(double cantidad) {
        return de(BigDecimal.valueOf(cantidad));
    }

    public static Dinero cero() {
        return new Dinero(BigDecimal.ZERO);
    }

    private void validar() {
        if (cantidad.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo");
        }
    }

    public Dinero sumar(Dinero otro) {
        Objects.requireNonNull(otro, "El dinero a sumar no puede ser nulo");
        return new Dinero(this.cantidad.add(otro.cantidad));
    }

    public Dinero restar(Dinero otro) {
        Objects.requireNonNull(otro, "El dinero a restar no puede ser nulo");
        BigDecimal resultado = this.cantidad.subtract(otro.cantidad);
        if (resultado.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("No se puede restar un monto mayor al actual");
        }
        return new Dinero(resultado);
    }

    public Dinero multiplicar(BigDecimal factor) {
        Objects.requireNonNull(factor, "El factor no puede ser nulo");
        if (factor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El factor no puede ser negativo");
        }
        return new Dinero(this.cantidad.multiply(factor));
    }

    public Dinero multiplicar(double factor) {
        return multiplicar(BigDecimal.valueOf(factor));
    }

    public Dinero dividir(BigDecimal divisor) {
        Objects.requireNonNull(divisor, "El divisor no puede ser nulo");
        if (divisor.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("No se puede dividir por cero");
        }
        return new Dinero(this.cantidad.divide(divisor, 2, MODO_REDONDEO));
    }

    public boolean esPositivo() {
        return this.cantidad.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean esCero() {
        return this.cantidad.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean esNegativo() {
        return this.cantidad.compareTo(BigDecimal.ZERO) < 0;
    }

    public boolean esMayorOIgualA(Dinero otro) {
        Objects.requireNonNull(otro, "El dinero a comparar no puede ser nulo");
        return this.cantidad.compareTo(otro.cantidad) >= 0;
    }

    public boolean esMenorOIgualA(Dinero otro) {
        Objects.requireNonNull(otro, "El dinero a comparar no puede ser nulo");
        return this.cantidad.compareTo(otro.cantidad) <= 0;
    }

    public BigDecimal getValor() {
        return cantidad;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Dinero dinero = (Dinero) o;
        return Objects.equals(cantidad, dinero.cantidad);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cantidad);
    }

    @Override
    public String toString() {
        return cantidad.toString();
    }
}
