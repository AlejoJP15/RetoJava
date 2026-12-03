package com.banco.api.dto;

/** Respuesta de cliente. No se expone la contrasena. */
public record ClienteResponse(
        Long clienteId,
        String nombre,
        String genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        Boolean estado
) {
}
