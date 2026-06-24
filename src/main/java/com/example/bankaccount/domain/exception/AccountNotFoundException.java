package com.example.bankaccount.domain.exception;

public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(String accountId) {
        super("No se encontró la cuenta con id: " + accountId);
    }
}
