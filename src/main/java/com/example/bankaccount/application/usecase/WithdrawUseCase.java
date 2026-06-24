package com.example.bankaccount.application.usecase;

import com.example.bankaccount.application.dto.AccountResponse;

public interface WithdrawUseCase {

    AccountResponse withdraw(String accountId, double amount);
}
