package com.example.bankaccount.infrastructure.persistence;

import com.example.bankaccount.domain.model.Account;
import com.example.bankaccount.domain.repository.AccountRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador (capa de infraestructura) que IMPLEMENTA el puerto
 * `AccountRepository` definido en el dominio, usando Spring Data JPA.
 *
 * Esta es la pieza clave de la Inversión de Dependencias: el dominio
 * define el contrato, y aquí afuera "enchufamos" la tecnología concreta.
 * Si mañana cambiamos de JPA a MongoDB, solo se reemplaza esta clase;
 * el dominio y los casos de uso no se modifican.
 */
@Repository
public class AccountRepositoryImpl implements AccountRepository {

    private final AccountJpaRepository jpaRepository;

    public AccountRepositoryImpl(AccountJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Account save(Account account) {
        AccountEntity entity = AccountMapper.toEntity(account);
        AccountEntity saved = jpaRepository.save(entity);
        return AccountMapper.toDomain(saved);
    }

    @Override
    public Optional<Account> findById(String id) {
        return jpaRepository.findById(id).map(AccountMapper::toDomain);
    }

    @Override
    public List<Account> findAll() {
        return jpaRepository.findAll().stream()
                .map(AccountMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsById(String id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void deleteById(String id) {
        jpaRepository.deleteById(id);
    }
}
