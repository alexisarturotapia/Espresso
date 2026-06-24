package com.example.bankaccount.application.dto;

import com.example.bankaccount.domain.model.Account;

/**
 * DTO de salida. Desacopla la representación externa (API) del modelo
 * interno de dominio: si el modelo de dominio cambia, no necesariamente
 * rompe el contrato expuesto hacia afuera.
 */
public record AccountResponse(String id, String ownerName, double balance) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(account.getId(), account.getOwnerName(), account.getBalance());
    }
}
