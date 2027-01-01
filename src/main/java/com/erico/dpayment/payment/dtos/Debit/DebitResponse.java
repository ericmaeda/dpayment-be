package com.erico.dpayment.payment.dtos.Debit;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DebitResponse(
        UUID id,
        UUID paymentId,
        Long amount,
        Long balanceBefore,
        Long balanceAfter,
        OffsetDateTime createdAt
) {
}
