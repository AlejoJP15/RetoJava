package com.banco.api.exception;

/** Errores de reglas de negocio (datos duplicados, cuenta inactiva, etc.) -> 400. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
