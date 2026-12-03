package com.banco.api.exception;

/** F3: se lanza cuando un movimiento dejaria la cuenta con saldo negativo. */
public class SaldoNoDisponibleException extends RuntimeException {
    public SaldoNoDisponibleException() {
        super("Saldo no disponible");
    }
}
