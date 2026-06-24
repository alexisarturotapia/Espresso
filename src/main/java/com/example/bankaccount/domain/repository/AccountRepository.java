package com.example.bankaccount.domain.repository;

import com.example.bankaccount.domain.model.Account;

import java.util.List;
import java.util.Optional;

/**
 * "Puerto" del dominio: define QUÉ necesita el negocio de la persistencia,
 * sin decir CÓMO se implementa (JPA, Mongo, en memoria, etc.).
 *
 * Esto es la Inversión de Dependencias (D de SOLID) aplicada a nivel
 * arquitectónico: el dominio y la capa de aplicación dependen de esta
 * abstracción, y es la infraestructura (capa externa) la que la implementa.
 * Gracias a esto, en los tests unitarios de los casos de uso podemos
 * "mockear" este puerto con Mockito sin tocar ninguna base de datos real.
 */
public interface AccountRepository {

    Account save(Account account);

    Optional<Account> findById(String id);

    List<Account> findAll();

    boolean existsById(String id);

    void deleteById(String id);
}
