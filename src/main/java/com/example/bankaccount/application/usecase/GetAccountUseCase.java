package com.example.bankaccount.application.usecase;

import com.example.bankaccount.application.dto.AccountResponse;

public interface GetAccountUseCase {

    AccountResponse getAccount(String accountId);
}
