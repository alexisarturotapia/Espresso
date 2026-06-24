package com.example.bankaccount.integration;

import com.example.bankaccount.domain.model.Account;
import com.example.bankaccount.domain.repository.AccountRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * PRUEBA DE INTEGRACIÓN de la capa de persistencia.
 *
 * A diferencia de los tests unitarios anteriores (que mockeaban
 * AccountRepository), aquí usamos el contexto REAL de Spring
 * (@SpringBootTest) con una base de datos H2 real en memoria. Esto
 * verifica que:
 *   - El mapeo JPA (AccountEntity <-> Account) funciona correctamente.
 *   - Las consultas generadas por Spring Data realmente persisten y
 *     recuperan los datos como se espera.
 *
 * Es más lenta que un test unitario, pero da confianza de que las piezas
 * reales (dominio + JPA + base de datos) funcionan juntas.
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("AccountRepositoryImpl - Prueba de Integración con H2")
class AccountRepositoryIntegrationTest {

    @Autowired
    private AccountRepository accountRepository;

    @Test
    @DisplayName("Debe guardar y recuperar una cuenta desde la base de datos real")
    void shouldSaveAndRetrieveAccount() {
        Account account = Account.createNew("Marta Ríos", 250.0);

        accountRepository.save(account);

        var found = accountRepository.findById(account.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getOwnerName()).isEqualTo("Marta Ríos");
        assertThat(found.get().getBalance()).isEqualTo(250.0);
    }

    @Test
    @DisplayName("Debe reflejar actualizaciones de saldo tras guardar de nuevo la cuenta")
    void shouldPersistUpdatedBalance() {
        Account account = Account.createNew("Pedro Luna", 100.0);
        accountRepository.save(account);

        account.deposit(50.0);
        accountRepository.save(account);

        var found = accountRepository.findById(account.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getBalance()).isEqualTo(150.0);
    }

    @Test
    @DisplayName("findById debe devolver vacío si la cuenta no existe")
    void shouldReturnEmptyWhenAccountDoesNotExist() {
        var found = accountRepository.findById("id-inexistente");

        assertThat(found).isEmpty();
    }
}
