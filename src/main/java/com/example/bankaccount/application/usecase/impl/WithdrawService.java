package com.example.bankaccount.application.usecase.impl;

import com.example.bankaccount.application.dto.AccountResponse;
import com.example.bankaccount.application.usecase.WithdrawUseCase;
import com.example.bankaccount.domain.exception.AccountNotFoundException;
import com.example.bankaccount.domain.model.Account;
import com.example.bankaccount.domain.repository.AccountRepository;
import org.springframework.stereotype.Service;

@Service
public class WithdrawService implements WithdrawUseCase {

    private final AccountRepository accountRepository;

    public WithdrawService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public AccountResponse withdraw(String accountId, double amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        account.withdraw(amount); // puede lanzar InsufficientFundsException

        Account updated = accountRepository.save(account);
        return AccountResponse.from(updated);
    }
}
