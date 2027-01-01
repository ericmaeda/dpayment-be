package com.erico.dpayment.payment.dtos.Payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PayOrderRequest(
        @NotBlank(message = "Idempotence Key wajib diisi")
        @Size(max = 255, message = "Idempotence Key maksimal 255 karakter")
        String idempotenceKey
) {}
