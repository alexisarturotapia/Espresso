package com.example.bankaccount.application.usecase.impl;

import com.example.bankaccount.application.dto.AccountResponse;
import com.example.bankaccount.application.usecase.ListAccountsUseCase;
import com.example.bankaccount.domain.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListAccountsService implements ListAccountsUseCase {

    private final AccountRepository accountRepository;

    public ListAccountsService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public List<AccountResponse> listAccounts() {
        return accountRepository.findAll().stream()
                .map(AccountResponse::from)
                .toList();
    }
}
