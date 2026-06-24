package com.example.bankaccount.application.dto;

import jakarta.validation.constraints.Positive;

public record AmountRequest(

        @Positive(message = "El monto debe ser mayor a cero")
        double amount
) {
}
