package com.erico.dpayment.payment.dtos.Wallet;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateWalletRequest(
        @NotNull(message = "Id pemilik wallet wajib diisi")
        UUID ownerId,

        @Min(value = 0, message = "Saldo wallet tidak boleh negatif")
        Long balance
) {
}
