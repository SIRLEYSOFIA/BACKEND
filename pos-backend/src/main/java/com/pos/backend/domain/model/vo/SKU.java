package com.pos.backend.domain.model.vo;

import java.util.Objects;

/**
 * Value Object que encapsula el código SKU de un producto.
 * Validación: El SKU debe ser alfanumérico y no vacío.
 */
public class SKU {
    private final String valor;

    private SKU(String valor) {
        this.valor = Objects.requireNonNull(valor, "SKU no puede ser nulo");
        validar();
    }

    public static SKU de(String valor) {
        return new SKU(valor.trim());
    }

    private void validar() {
        if (valor.isBlank()) {
            throw new IllegalArgumentException("SKU no puede estar vacío");
        }
        if (valor.length() > 50) {
            throw new IllegalArgumentException("SKU no puede exceder 50 caracteres");
        }
        if (!valor.matches("^[a-zA-Z0-9_-]+$")) {
            throw new IllegalArgumentException("SKU solo puede contener letras, números, guiones y guiones bajos");
        }
    }

    public String getValor() {
        return valor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SKU sku = (SKU) o;
        return Objects.equals(valor, sku.valor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor);
    }

    @Override
    public String toString() {
        return valor;
    }
}
