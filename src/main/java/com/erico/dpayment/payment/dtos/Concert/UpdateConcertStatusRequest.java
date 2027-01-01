package com.erico.dpayment.payment.dtos.Concert;

import com.erico.dpayment.payment.enums.ConcertStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateConcertStatusRequest(
        @NotNull(message = "Status konser wajib diisi")
        ConcertStatus status
) {
}
