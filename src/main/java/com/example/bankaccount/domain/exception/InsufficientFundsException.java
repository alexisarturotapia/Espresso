package com.example.bankaccount.domain.exception;

/**
 * Excepción de dominio lanzada cuando se intenta retirar o transferir
 * un monto mayor al saldo disponible en la cuenta.
 *
 * Vive en el dominio porque representa una REGLA DE NEGOCIO,
 * no un detalle técnico (HTTP, JPA, etc.).
 */
public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(String accountId, double balance, double requestedAmount) {
        super(String.format(
                "Fondos insuficientes en la cuenta %s. Saldo disponible: %.2f, monto solicitado: %.2f",
                accountId, balance, requestedAmount));
    }
}
