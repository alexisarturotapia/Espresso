package com.example.bankaccount.domain.exception;

public class InvalidAmountException extends RuntimeException {

    public InvalidAmountException(double amount) {
        super("El monto debe ser mayor a cero. Monto recibido: " + amount);
    }
}
