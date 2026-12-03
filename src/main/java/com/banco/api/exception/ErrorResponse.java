package com.banco.api.exception;

import java.time.LocalDateTime;
import java.util.List;

/** Formato unico de error que devuelve la API. */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String mensaje,
        String path,
        List<String> detalles
) {
}
