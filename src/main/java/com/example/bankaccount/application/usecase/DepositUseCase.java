package com.example.bankaccount.application.usecase;

import com.example.bankaccount.application.dto.AccountResponse;

public interface DepositUseCase {

    AccountResponse deposit(String accountId, double amount);
}
