package com.banco.api.exception;

/** Se lanza cuando no existe el recurso buscado (404). */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
