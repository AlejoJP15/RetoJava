package com.banco.api.dto;

import java.math.BigDecimal;

public record CuentaResponse(
        Long cuentaId,
        String numeroCuenta,
        String tipoCuenta,
        BigDecimal saldoInicial,
        BigDecimal saldoDisponible,
        Boolean estado,
        Long clienteId,
        String cliente
) {
}
