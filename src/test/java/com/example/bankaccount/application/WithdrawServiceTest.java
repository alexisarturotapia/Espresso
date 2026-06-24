package com.example.bankaccount.application;

import com.example.bankaccount.application.usecase.impl.WithdrawService;
import com.example.bankaccount.domain.exception.AccountNotFoundException;
import com.example.bankaccount.domain.exception.InsufficientFundsException;
import com.example.bankaccount.domain.model.Account;
import com.example.bankaccount.domain.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WithdrawService - Pruebas Unitarias con Mockito")
class WithdrawServiceTest {

    @Mock
    private AccountRepository accountRepository;

    private WithdrawService withdrawService;

    @BeforeEach
    void setUp() {
        withdrawService = new WithdrawService(accountRepository);
    }

    @Test
    @DisplayName("Debe retirar correctamente y guardar el nuevo estado, en el orden esperado")
    void shouldWithdrawAndSaveInOrder() {
        Account existing = new Account("acc-1", "Ana", 100.0);
        when(accountRepository.findById("acc-1")).thenReturn(Optional.of(existing));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = withdrawService.withdraw("acc-1", 30.0);

        assertThat(response.balance()).isEqualTo(70.0);

        // Verificamos el ORDEN de las interacciones con el mock: primero se busca, luego se guarda
        InOrder inOrder = inOrder(accountRepository);
        inOrder.verify(accountRepository).findById("acc-1");
        inOrder.verify(accountRepository).save(any(Account.class));
    }

    @Test
    @DisplayName("Debe propagar InsufficientFundsException sin guardar cambios")
    void shouldPropagateInsufficientFundsWithoutSaving() {
        Account existing = new Account("acc-1", "Ana", 50.0);
        when(accountRepository.findById("acc-1")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> withdrawService.withdraw("acc-1", 999.0))
                .isInstanceOf(InsufficientFundsException.class);

        verify(accountRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe lanzar AccountNotFoundException cuando la cuenta no existe, sin invocar al dominio")
    void shouldThrowNotFoundAndNeverCallSave() {
        when(accountRepository.findById("acc-x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> withdrawService.withdraw("acc-x", 10.0))
                .isInstanceOf(AccountNotFoundException.class);

        verify(accountRepository, never()).save(any());
    }
}
