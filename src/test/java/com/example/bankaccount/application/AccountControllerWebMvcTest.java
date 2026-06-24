package com.example.bankaccount.application;

import com.example.bankaccount.application.dto.AccountResponse;
import com.example.bankaccount.application.usecase.CreateAccountUseCase;
import com.example.bankaccount.application.usecase.DepositUseCase;
import com.example.bankaccount.application.usecase.GetAccountUseCase;
import com.example.bankaccount.application.usecase.ListAccountsUseCase;
import com.example.bankaccount.application.usecase.WithdrawUseCase;
import com.example.bankaccount.domain.exception.AccountNotFoundException;
import com.example.bankaccount.domain.exception.InsufficientFundsException;
import com.example.bankaccount.infrastructure.web.AccountController;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Prueba de tipo "slice" (@WebMvcTest): levanta SOLO la capa web de
 * Spring (controlador, serialización JSON, manejo de excepciones), sin
 * iniciar el contexto completo de la aplicación ni la base de datos.
 *
 * Los casos de uso se sustituyen por @MockBean (Mockito), por lo que esto
 * sigue siendo una prueba rápida y aislada — un punto intermedio muy útil
 * entre la prueba unitaria pura y la prueba de integración end-to-end.
 */
@WebMvcTest(AccountController.class)
@DisplayName("AccountController - Pruebas de capa Web (WebMvcTest + Mockito)")
class AccountControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreateAccountUseCase createAccountUseCase;

    @MockBean
    private DepositUseCase depositUseCase;

    @MockBean
    private WithdrawUseCase withdrawUseCase;

    @MockBean
    private GetAccountUseCase getAccountUseCase;

    @MockBean
    private ListAccountsUseCase listAccountsUseCase;

    @Test
    @DisplayName("GET /api/accounts/{id} debe devolver 200 y el cuerpo esperado")
    void shouldReturnAccountById() throws Exception {
        AccountResponse response = new AccountResponse("acc-1", "Ana", 100.0);
        when(getAccountUseCase.getAccount("acc-1")).thenReturn(response);

        mockMvc.perform(get("/api/accounts/acc-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("acc-1"))
                .andExpect(jsonPath("$.ownerName").value("Ana"))
                .andExpect(jsonPath("$.balance").value(100.0));
    }

    @Test
    @DisplayName("GET /api/accounts/{id} debe devolver 404 cuando la cuenta no existe")
    void shouldReturn404WhenAccountNotFound() throws Exception {
        when(getAccountUseCase.getAccount("acc-x"))
                .thenThrow(new AccountNotFoundException("acc-x"));

        mockMvc.perform(get("/api/accounts/acc-x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("POST /api/accounts debe devolver 201 al crear una cuenta válida")
    void shouldCreateAccount() throws Exception {
        AccountResponse response = new AccountResponse("acc-2", "Bruno", 300.0);
        when(createAccountUseCase.createAccount(any())).thenReturn(response);

        String body = """
                {"ownerName": "Bruno", "initialBalance": 300.0}
                """;

        mockMvc.perform(post("/api/accounts")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("acc-2"));
    }

    @Test
    @DisplayName("POST /api/accounts debe devolver 400 si el nombre del titular está vacío")
    void shouldReturn400WhenOwnerNameIsBlank() throws Exception {
        String body = """
                {"ownerName": "", "initialBalance": 100.0}
                """;

        mockMvc.perform(post("/api/accounts")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/accounts/{id}/withdraw debe devolver 422 si hay fondos insuficientes")
    void shouldReturn422WhenInsufficientFunds() throws Exception {
        when(withdrawUseCase.withdraw(eq("acc-1"), anyDouble()))
                .thenThrow(new InsufficientFundsException("acc-1", 10.0, 999.0));

        String body = """
                {"amount": 999.0}
                """;

        mockMvc.perform(post("/api/accounts/acc-1/withdraw")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isUnprocessableEntity());
    }
}
