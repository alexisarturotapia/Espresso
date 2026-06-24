package com.example.bankaccount.application;

import com.example.bankaccount.application.dto.AccountResponse;
import com.example.bankaccount.application.dto.CreateAccountRequest;
import com.example.bankaccount.application.usecase.impl.CreateAccountService;
import com.example.bankaccount.domain.model.Account;
import com.example.bankaccount.domain.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * PRUEBA UNITARIA del caso de uso con MOCKITO.
 *
 * Aquí @Mock crea un "doble de prueba" del puerto AccountRepository.
 * No se levanta ninguna base de datos real ni el contexto de Spring
 * (no usamos @SpringBootTest) -> el test sigue siendo rápido y aislado,
 * pero ahora valida la orquestación del caso de uso (no la regla de
 * negocio en sí, que ya está cubierta en AccountTest).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CreateAccountService - Pruebas Unitarias con Mockito")
class CreateAccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    private CreateAccountService createAccountService;

    @BeforeEach
    void setUp() {
        createAccountService = new CreateAccountService(accountRepository);
    }

    @Test
    @DisplayName("Debe crear una cuenta y delegar la persistencia al repositorio")
    void shouldCreateAccountAndDelegatePersistence() {
        // Arrange
        CreateAccountRequest request = new CreateAccountRequest("Juan Soto", 200.0);

        // Mockito "stub": cuando se llame a save con cualquier Account, devolver el mismo objeto recibido
        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        AccountResponse response = createAccountService.createAccount(request);

        // Assert
        assertThat(response.ownerName()).isEqualTo("Juan Soto");
        assertThat(response.balance()).isEqualTo(200.0);
        assertThat(response.id()).isNotBlank();

        // Verificamos que el caso de uso efectivamente delegó la persistencia
        verify(accountRepository, times(1)).save(any(Account.class));
        verifyNoMoreInteractions(accountRepository);
    }

    @Test
    @DisplayName("Debe construir el Account de dominio con los datos correctos antes de guardarlo")
    void shouldBuildAccountWithCorrectDataBeforeSaving() {
        CreateAccountRequest request = new CreateAccountRequest("Lucía Gómez", 500.0);
        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        createAccountService.createAccount(request);

        // ArgumentCaptor: capturamos el objeto exacto que se pasó al mock
        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(captor.capture());

        Account captured = captor.getValue();
        assertThat(captured.getOwnerName()).isEqualTo("Lucía Gómez");
        assertThat(captured.getBalance()).isEqualTo(500.0);
    }
}
