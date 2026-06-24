package com.example.bankaccount.application;

import com.example.bankaccount.application.dto.AccountResponse;
import com.example.bankaccount.application.usecase.impl.DepositService;
import com.example.bankaccount.domain.exception.AccountNotFoundException;
import com.example.bankaccount.domain.exception.InvalidAmountException;
import com.example.bankaccount.domain.model.Account;
import com.example.bankaccount.domain.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DepositService - Pruebas Unitarias con Mockito")
class DepositServiceTest {

    @Mock
    private AccountRepository accountRepository;

    private DepositService depositService;

    @BeforeEach
    void setUp() {
        depositService = new DepositService(accountRepository);
    }

    @Test
    @DisplayName("Debe depositar correctamente cuando la cuenta existe")
    void shouldDepositWhenAccountExists() {
        Account existing = new Account("acc-1", "Ana", 100.0);

        when(accountRepository.findById("acc-1")).thenReturn(Optional.of(existing));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        AccountResponse response = depositService.deposit("acc-1", 50.0);

        assertThat(response.balance()).isEqualTo(150.0);
        verify(accountRepository).findById("acc-1");
        verify(accountRepository).save(existing);
    }

    @Test
    @DisplayName("Debe lanzar AccountNotFoundException si la cuenta no existe")
    void shouldThrowWhenAccountNotFound() {
        when(accountRepository.findById("acc-x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> depositService.deposit("acc-x", 50.0))
                .isInstanceOf(AccountNotFoundException.class);

        // Importante: si la cuenta no existe, NUNCA debe intentar guardar
        verify(accountRepository, never()).save(any());
    }

    @Test
    @DisplayName("No debe guardar la cuenta si el monto del depósito es inválido")
    void shouldNotSaveWhenAmountIsInvalid() {
        Account existing = new Account("acc-1", "Ana", 100.0);
        when(accountRepository.findById("acc-1")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> depositService.deposit("acc-1", -10.0))
                .isInstanceOf(InvalidAmountException.class);

        verify(accountRepository, never()).save(any());
    }
}
