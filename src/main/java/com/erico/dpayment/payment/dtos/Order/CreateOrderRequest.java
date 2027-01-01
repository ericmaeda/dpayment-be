package com.erico.dpayment.payment.dtos.Order;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateOrderRequest(
        @NotNull(message = "Id pemesan wajib diisi")
        UUID ordererId,

        @NotNull(message = "Id konser wajib diisi")
        UUID concertId,

        @NotNull(message = "Jumlah tiket wajib diisi")
        @Min(value = 1, message = "Jumlah tiket minimal 1")
        @Max(value = 3, message = "Jumlah tiket maksimal 3")
        Integer quantity
) {
}
