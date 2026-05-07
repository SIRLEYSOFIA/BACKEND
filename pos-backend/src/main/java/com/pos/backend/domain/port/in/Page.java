package com.pos.backend.domain.port.in;

/**
 * Interfaz genérica para respuestas paginadas.
 */
public interface Page<T> {
    java.util.List<T> getContent();
    int getPageNumber();
    int getPageSize();
    long getTotalElements();
    int getTotalPages();
}
