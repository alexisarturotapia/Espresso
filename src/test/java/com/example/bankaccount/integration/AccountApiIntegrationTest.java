package com.example.bankaccount.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * PRUEBA DE INTEGRACIÓN END-TO-END.
 *
 * Aquí NO se mockea nada: se levanta el contexto completo de Spring Boot
 * (@SpringBootTest) con MockMvc apuntando a la aplicación real, que a su
 * vez usa los casos de uso reales, el repositorio real y la base de datos
 * H2 real. Esto valida que TODAS las capas (web -> aplicación -> dominio
 * -> infraestructura) colaboran correctamente de extremo a extremo,
 * exactamente como ocurriría en producción (salvo por la base de datos).
 *
 * Estas pruebas son las más "realistas" pero también las más lentas y
 * costosas de mantener, por eso en la pirámide de testing son las menos
 * numerosas: se reservan para validar los flujos críticos de negocio.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Flujo completo de cuenta bancaria - Prueba de Integración End-to-End")
class AccountApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Flujo completo: crear cuenta -> depositar -> retirar -> consultar saldo final")
    void shouldHandleFullAccountLifecycle() throws Exception {
        // 1. Crear cuenta
        String createBody = """
                {"ownerName": "Sofía Méndez", "initialBalance": 100.0}
                """;

        String responseJson = mockMvc.perform(post("/api/accounts")
                        .contentType("application/json")
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balance").value(100.0))
                .andReturn().getResponse().getContentAsString();

        String accountId = responseJson.replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        // 2. Depositar
        mockMvc.perform(post("/api/accounts/" + accountId + "/deposit")
                        .contentType("application/json")
                        .content("{\"amount\": 50.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(150.0));

        // 3. Retirar
        mockMvc.perform(post("/api/accounts/" + accountId + "/withdraw")
                        .contentType("application/json")
                        .content("{\"amount\": 30.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(120.0));

        // 4. Consultar estado final
        mockMvc.perform(get("/api/accounts/" + accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerName").value("Sofía Méndez"))
                .andExpect(jsonPath("$.balance").value(120.0));
    }

    @Test
    @DisplayName("Intentar retirar más del saldo disponible debe devolver 422 a través de toda la pila")
    void shouldReturn422WhenWithdrawingMoreThanBalanceEndToEnd() throws Exception {
        String createBody = """
                {"ownerName": "Diego Torres", "initialBalance": 20.0}
                """;

        String responseJson = mockMvc.perform(post("/api/accounts")
                        .contentType("application/json")
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String accountId = responseJson.replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        mockMvc.perform(post("/api/accounts/" + accountId + "/withdraw")
                        .contentType("application/json")
                        .content("{\"amount\": 9999.0}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Fondos insuficientes")));
    }

    @Test
    @DisplayName("Consultar una cuenta inexistente debe devolver 404 a través de toda la pila")
    void shouldReturn404ForNonExistentAccountEndToEnd() throws Exception {
        mockMvc.perform(get("/api/accounts/no-existe-123"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/accounts debe listar las cuentas creadas")
    void shouldListCreatedAccounts() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .contentType("application/json")
                        .content("{\"ownerName\": \"Valentina Cruz\", \"initialBalance\": 10.0}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
