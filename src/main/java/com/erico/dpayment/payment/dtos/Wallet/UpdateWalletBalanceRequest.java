package com.erico.dpayment.payment.dtos.Wallet;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateWalletBalanceRequest(
        @NotNull(message = "Saldo wallet wajib diisi")
        @Min(value = 0, message = "Saldo wallet tidak boleh negatif")
        Long balance
) {
}
