package com.example.bankaccount.infrastructure.web;

import com.example.bankaccount.application.dto.AccountResponse;
import com.example.bankaccount.application.dto.AmountRequest;
import com.example.bankaccount.application.dto.CreateAccountRequest;
import com.example.bankaccount.application.usecase.CreateAccountUseCase;
import com.example.bankaccount.application.usecase.DepositUseCase;
import com.example.bankaccount.application.usecase.GetAccountUseCase;
import com.example.bankaccount.application.usecase.ListAccountsUseCase;
import com.example.bankaccount.application.usecase.WithdrawUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST: capa más externa de la arquitectura.
 *
 * Nótese que depende de las INTERFACES de los casos de uso
 * (CreateAccountUseCase, DepositUseCase, ...), no de sus implementaciones
 * concretas. Esto permite, en pruebas de integración tipo @WebMvcTest,
 * reemplazar estos casos de uso por mocks de Mockito muy fácilmente.
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final CreateAccountUseCase createAccountUseCase;
    private final DepositUseCase depositUseCase;
    private final WithdrawUseCase withdrawUseCase;
    private final GetAccountUseCase getAccountUseCase;
    private final ListAccountsUseCase listAccountsUseCase;

    public AccountController(CreateAccountUseCase createAccountUseCase,
                              DepositUseCase depositUseCase,
                              WithdrawUseCase withdrawUseCase,
                              GetAccountUseCase getAccountUseCase,
                              ListAccountsUseCase listAccountsUseCase) {
        this.createAccountUseCase = createAccountUseCase;
        this.depositUseCase = depositUseCase;
        this.withdrawUseCase = withdrawUseCase;
        this.getAccountUseCase = getAccountUseCase;
        this.listAccountsUseCase = listAccountsUseCase;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccountRequest request) {
        AccountResponse response = createAccountUseCase.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(getAccountUseCase.getAccount(id));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> listAll() {
        return ResponseEntity.ok(listAccountsUseCase.listAccounts());
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<AccountResponse> deposit(@PathVariable String id,
                                                     @Valid @RequestBody AmountRequest request) {
        return ResponseEntity.ok(depositUseCase.deposit(id, request.amount()));
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<AccountResponse> withdraw(@PathVariable String id,
                                                      @Valid @RequestBody AmountRequest request) {
        return ResponseEntity.ok(withdrawUseCase.withdraw(id, request.amount()));
    }
}
