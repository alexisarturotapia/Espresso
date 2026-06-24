package com.example.bankaccount.domain;

import com.example.bankaccount.domain.exception.InsufficientFundsException;
import com.example.bankaccount.domain.exception.InvalidAmountException;
import com.example.bankaccount.domain.model.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * PRUEBA UNITARIA "pura" sobre la entidad de dominio.
 *
 * Características clave de este tipo de test:
 *  - No usa @SpringBootTest, no levanta contexto de Spring.
 *  - No usa Mockito porque Account no tiene colaboradores externos.
 *  - Es extremadamente rápida (milisegundos) y aísla SOLO la lógica de
 *    negocio de la entidad.
 *
 * Esta es la base de la pirámide de pruebas: muchas pruebas unitarias,
 * rápidas y baratas, que validan reglas de negocio de forma aislada.
 */
@DisplayName("Account - Pruebas Unitarias de dominio")
class AccountTest {

    @Nested
    @DisplayName("Creación de cuenta")
    class Creation {

        @Test
        @DisplayName("Debe crear una cuenta válida con saldo inicial")
        void shouldCreateAccountWithInitialBalance() {
            Account account = new Account("acc-1", "Ana Pérez", 100.0);

            assertThat(account.getId()).isEqualTo("acc-1");
            assertThat(account.getOwnerName()).isEqualTo("Ana Pérez");
            assertThat(account.getBalance()).isEqualTo(100.0);
        }

        @Test
        @DisplayName("Debe rechazar saldo inicial negativo")
        void shouldRejectNegativeInitialBalance() {
            assertThatThrownBy(() -> new Account("acc-1", "Ana Pérez", -50.0))
                    .isInstanceOf(InvalidAmountException.class);
        }

        @Test
        @DisplayName("createNew debe generar un id único automáticamente")
        void shouldGenerateUniqueIdOnCreateNew() {
            Account a1 = Account.createNew("Carlos", 0);
            Account a2 = Account.createNew("Carlos", 0);

            assertThat(a1.getId()).isNotBlank();
            assertThat(a1.getId()).isNotEqualTo(a2.getId());
        }
    }

    @Nested
    @DisplayName("Depósitos")
    class Deposits {

        @Test
        @DisplayName("Depositar un monto positivo debe incrementar el saldo")
        void shouldIncreaseBalanceOnDeposit() {
            Account account = new Account("acc-1", "Ana", 100.0);

            account.deposit(50.0);

            assertThat(account.getBalance()).isEqualTo(150.0);
        }

        @Test
        @DisplayName("Depositar un monto cero o negativo debe lanzar InvalidAmountException")
        void shouldRejectNonPositiveDeposit() {
            Account account = new Account("acc-1", "Ana", 100.0);

            assertThatThrownBy(() -> account.deposit(0))
                    .isInstanceOf(InvalidAmountException.class);

            assertThatThrownBy(() -> account.deposit(-10))
                    .isInstanceOf(InvalidAmountException.class);

            // El saldo no debe haberse modificado tras los intentos fallidos
            assertThat(account.getBalance()).isEqualTo(100.0);
        }
    }

    @Nested
    @DisplayName("Retiros")
    class Withdrawals {

        @Test
        @DisplayName("Retirar un monto menor o igual al saldo debe descontarlo correctamente")
        void shouldDecreaseBalanceOnWithdraw() {
            Account account = new Account("acc-1", "Ana", 100.0);

            account.withdraw(40.0);

            assertThat(account.getBalance()).isEqualTo(60.0);
        }

        @Test
        @DisplayName("Retirar exactamente el saldo disponible debe dejar la cuenta en cero")
        void shouldAllowWithdrawingExactBalance() {
            Account account = new Account("acc-1", "Ana", 100.0);

            account.withdraw(100.0);

            assertThat(account.getBalance()).isZero();
        }

        @Test
        @DisplayName("Retirar más del saldo disponible debe lanzar InsufficientFundsException")
        void shouldRejectWithdrawWhenInsufficientFunds() {
            Account account = new Account("acc-1", "Ana", 100.0);

            assertThatThrownBy(() -> account.withdraw(150.0))
                    .isInstanceOf(InsufficientFundsException.class)
                    .hasMessageContaining("Fondos insuficientes");

            // Regla importante: una operación fallida NO debe alterar el estado
            assertThat(account.getBalance()).isEqualTo(100.0);
        }

        @Test
        @DisplayName("Retirar un monto negativo debe lanzar InvalidAmountException")
        void shouldRejectNegativeWithdraw() {
            Account account = new Account("acc-1", "Ana", 100.0);

            assertThatThrownBy(() -> account.withdraw(-1))
                    .isInstanceOf(InvalidAmountException.class);
        }
    }
}
