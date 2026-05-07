package com.pos.backend.domain.model.vo;

import java.util.Objects;

/**
 * Value Object que encapsula una cantidad positiva.
 * Validación: La cantidad debe ser mayor a cero.
 */
public class Cantidad {
    private final Integer valor;

    private Cantidad(Integer valor) {
        this.valor = Objects.requireNonNull(valor, "La cantidad no puede ser nula");
        validar();
    }

    public static Cantidad de(Integer valor) {
        return new Cantidad(valor);
    }

    public static Cantidad de(int valor) {
        return de(Integer.valueOf(valor));
    }

    private void validar() {
        if (valor <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
    }

    public Cantidad sumar(Cantidad otra) {
        Objects.requireNonNull(otra, "La cantidad a sumar no puede ser nula");
        return new Cantidad(this.valor + otra.valor);
    }

    public Cantidad restar(Cantidad otra) {
        Objects.requireNonNull(otra, "La cantidad a restar no puede ser nula");
        int resultado = this.valor - otra.valor;
        if (resultado <= 0) {
            throw new IllegalArgumentException("La cantidad resultante debe ser mayor a cero");
        }
        return new Cantidad(resultado);
    }

    public Cantidad multiplicar(int factor) {
        if (factor <= 0) {
            throw new IllegalArgumentException("El factor debe ser positivo");
        }
        return new Cantidad(this.valor * factor);
    }

    public boolean esMayorOIgualA(Cantidad otra) {
        Objects.requireNonNull(otra, "La cantidad a comparar no puede ser nula");
        return this.valor >= otra.valor;
    }

    public boolean esMenorOIgualA(Cantidad otra) {
        Objects.requireNonNull(otra, "La cantidad a comparar no puede ser nula");
        return this.valor <= otra.valor;
    }

    public Integer getValor() {
        return valor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cantidad cantidad = (Cantidad) o;
        return Objects.equals(valor, cantidad.valor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor);
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
