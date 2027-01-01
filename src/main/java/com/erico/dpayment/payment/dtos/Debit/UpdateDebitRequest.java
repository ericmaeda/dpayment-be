package com.erico.dpayment.payment.dtos.Debit;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record UpdateDebitRequest(
        @NotNull(message = "Id payment attempt wajib diisi")
        UUID paymentId,

        @NotNull(message = "Nominal debit wajib diisi")
        @Positive(message = "Nominal debit harus lebih dari 0")
        Long amount,

        @NotNull(message = "Saldo sebelum debit wajib diisi")
        @Min(value = 0, message = "Saldo sebelum debit tidak boleh negatif")
        Long balanceBefore,

        @NotNull(message = "Saldo sesudah debit wajib diisi")
        @Min(value = 0, message = "Saldo sesudah debit tidak boleh negatif")
        Long balanceAfter
) {
}
