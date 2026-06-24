package com.example.bankaccount.application.usecase.impl;

import com.example.bankaccount.application.dto.AccountResponse;
import com.example.bankaccount.application.usecase.GetAccountUseCase;
import com.example.bankaccount.domain.exception.AccountNotFoundException;
import com.example.bankaccount.domain.repository.AccountRepository;
import org.springframework.stereotype.Service;

@Service
public class GetAccountService implements GetAccountUseCase {

    private final AccountRepository accountRepository;

    public GetAccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public AccountResponse getAccount(String accountId) {
        return accountRepository.findById(accountId)
                .map(AccountResponse::from)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}
