package com.example.bankaccount.domain.model;

import com.example.bankaccount.domain.exception.InsufficientFundsException;
import com.example.bankaccount.domain.exception.InvalidAmountException;

import java.util.Objects;
import java.util.UUID;

/**
 * Entidad de dominio "Cuenta Bancaria".
 *
 * IMPORTANTE (Arquitectura Limpia): esta clase NO conoce JPA, ni Spring,
 * ni HTTP. Es un objeto de negocio puro (POJO) que encapsula sus propias
 * reglas (alta cohesión, encapsulamiento). Esto permite probarla con
 * pruebas unitarias ultrarrápidas, sin levantar contexto de Spring ni base
 * de datos.
 *
 * Aplica el principio de Responsabilidad Única (S de SOLID): su única
 * razón de cambio es "cómo se comporta una cuenta bancaria".
 */
public class Account {

    private final String id;
    private final String ownerName;
    private double balance;

    public Account(String id, String ownerName, double initialBalance) {
        if (initialBalance < 0) {
            throw new InvalidAmountException(initialBalance);
        }
        this.id = Objects.requireNonNull(id, "id no puede ser null");
        this.ownerName = Objects.requireNonNull(ownerName, "ownerName no puede ser null");
        this.balance = initialBalance;
    }

    public static Account createNew(String ownerName, double initialBalance) {
        return new Account(UUID.randomUUID().toString(), ownerName, initialBalance);
    }

    public void deposit(double amount) {
        validateAmount(amount);
        this.balance += amount;
    }

    public void withdraw(double amount) {
        validateAmount(amount);
        if (amount > this.balance) {
            throw new InsufficientFundsException(this.id, this.balance, amount);
        }
        this.balance -= amount;
    }

    private void validateAmount(double amount) {
        if (amount <= 0) {
            throw new InvalidAmountException(amount);
        }
    }

    public String getId() {
        return id;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public double getBalance() {
        return balance;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Account that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
