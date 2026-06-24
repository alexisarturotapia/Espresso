package com.example.bankaccount.application.usecase;

import com.example.bankaccount.application.dto.AccountResponse;

import java.util.List;

public interface ListAccountsUseCase {

    List<AccountResponse> listAccounts();
}
