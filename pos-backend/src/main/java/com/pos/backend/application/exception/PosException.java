package com.pos.backend.application.exception;

/**
 * Excepción base para todas las excepciones de la aplicación POS.
 */
public class PosException extends RuntimeException {
    public PosException(String message) {
        super(message);
    }

    public PosException(String message, Throwable cause) {
        super(message, cause);
    }
}
