package com.example.bankaccount.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateAccountRequest(

        @NotBlank(message = "El nombre del titular es obligatorio")
        String ownerName,

        @PositiveOrZero(message = "El saldo inicial no puede ser negativo")
        double initialBalance
) {
}
