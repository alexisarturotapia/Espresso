package com.example.bankaccount.application.usecase.impl;

import com.example.bankaccount.application.dto.AccountResponse;
import com.example.bankaccount.application.usecase.DepositUseCase;
import com.example.bankaccount.domain.exception.AccountNotFoundException;
import com.example.bankaccount.domain.model.Account;
import com.example.bankaccount.domain.repository.AccountRepository;
import org.springframework.stereotype.Service;

@Service
public class DepositService implements DepositUseCase {

    private final AccountRepository accountRepository;

    public DepositService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public AccountResponse deposit(String accountId, double amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        account.deposit(amount); // la regla de negocio vive en el dominio, no aquí

        Account updated = accountRepository.save(account);
        return AccountResponse.from(updated);
    }
}
