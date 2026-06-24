package com.example.bankaccount.infrastructure.persistence;

import com.example.bankaccount.domain.model.Account;

/**
 * Convierte entre el modelo de dominio (Account) y la entidad de
 * persistencia (AccountEntity). Mantener este mapeo explícito evita que
 * los detalles de JPA "se filtren" hacia el dominio.
 */
public final class AccountMapper {

    private AccountMapper() {
    }

    public static AccountEntity toEntity(Account account) {
        return new AccountEntity(account.getId(), account.getOwnerName(), account.getBalance());
    }

    public static Account toDomain(AccountEntity entity) {
        return new Account(entity.getId(), entity.getOwnerName(), entity.getBalance());
    }
}
