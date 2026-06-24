package com.example.bankaccount.application.usecase;

import com.example.bankaccount.application.dto.AccountResponse;
import com.example.bankaccount.application.dto.CreateAccountRequest;

/**
 * Interface Segregation (I de SOLID): en vez de una única interfaz gigante
 * "AccountService" con todos los métodos posibles, separamos cada caso de
 * uso en su propio contrato. Quien consuma este puerto solo conoce el
 * método que realmente necesita.
 */
public interface CreateAccountUseCase {

    AccountResponse createAccount(CreateAccountRequest request);
}
