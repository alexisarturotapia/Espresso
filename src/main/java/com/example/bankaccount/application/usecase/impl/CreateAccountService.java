package com.example.bankaccount.application.usecase.impl;

import com.example.bankaccount.application.dto.AccountResponse;
import com.example.bankaccount.application.dto.CreateAccountRequest;
import com.example.bankaccount.application.usecase.CreateAccountUseCase;
import com.example.bankaccount.domain.model.Account;
import com.example.bankaccount.domain.repository.AccountRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del caso de uso "crear cuenta".
 *
 * Depende únicamente de la ABSTRACCIÓN AccountRepository (puerto del
 * dominio), nunca de una implementación concreta como JPA. Esto es lo que
 * hace que esta clase sea trivialmente testeable con un mock de Mockito,
 * sin necesidad de levantar Spring ni una base de datos real.
 */
@Service
public class CreateAccountService implements CreateAccountUseCase {

    private final AccountRepository accountRepository;

    public CreateAccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public AccountResponse createAccount(CreateAccountRequest request) {
        Account account = Account.createNew(request.ownerName(), request.initialBalance());
        Account saved = accountRepository.save(account);
        return AccountResponse.from(saved);
    }
}
