package com.erico.dpayment.payment.dtos.PaymentAttempt;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreatePaymentAttemptRequest(
        @NotNull(message = "Id wallet wajib diisi")
        UUID walletId,

        @NotNull(message = "Id order wajib diisi")
        UUID orderId,

        @NotNull(message = "Nominal pembayaran wajib diisi")
        @Positive(message = "Nominal pembayaran harus lebih dari 0")
        Long amount,

        @NotBlank(message = "Idempotency key wajib diisi")
        @Size(max = 255, message = "Idempotency key maksimal 255 karakter")
        String idempotencyKey
) {
}
