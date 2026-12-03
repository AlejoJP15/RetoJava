package com.banco.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * tipoMovimiento: "Deposito" o "Retiro".
 * valor: puede venir positivo o negativo. Un "Retiro" siempre se guarda en negativo
 * y un "Deposito" siempre en positivo.
 * fecha: opcional; si no se envia se usa la fecha/hora actual.
 */
public record MovimientoRequest(
        @NotBlank(message = "El numero de cuenta es obligatorio") String numeroCuenta,
        @NotBlank(message = "El tipo de movimiento es obligatorio") String tipoMovimiento,
        @NotNull(message = "El valor es obligatorio") BigDecimal valor,
        LocalDateTime fecha
) {
}
