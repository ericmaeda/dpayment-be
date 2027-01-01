package com.erico.dpayment.payment.dtos.Wallet;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DebitWalletRequest(
        @NotNull(message = "Nominal debit wajib diisi")
        @Positive(message = "Nominal debit harus lebih dari 0")
        Long amount
) {
}
