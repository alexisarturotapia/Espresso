package com.example.bankaccount.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad de PERSISTENCIA (detalle técnico de infraestructura).
 *
 * Se mantiene separada de `domain.model.Account` a propósito: el dominio
 * no debe depender de anotaciones de JPA. Esta clase es el "adaptador" de
 * datos hacia la base de datos relacional.
 */
@Entity
@Table(name = "accounts")
public class AccountEntity {

    @Id
    private String id;

    private String ownerName;

    private double balance;

    protected AccountEntity() {
        // Requerido por JPA
    }

    public AccountEntity(String id, String ownerName, double balance) {
        this.id = id;
        this.ownerName = ownerName;
        this.balance = balance;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
}
