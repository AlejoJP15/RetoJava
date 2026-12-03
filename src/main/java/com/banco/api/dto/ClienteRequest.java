package com.banco.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Datos de entrada para crear / actualizar un cliente. */
public record ClienteRequest(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        String genero,
        @Min(value = 0, message = "La edad no puede ser negativa") Integer edad,
        @NotBlank(message = "La identificacion es obligatoria") String identificacion,
        String direccion,
        String telefono,
        @NotBlank(message = "La contrasena es obligatoria") String contrasena,
        @NotNull(message = "El estado es obligatorio") Boolean estado
) {
}
