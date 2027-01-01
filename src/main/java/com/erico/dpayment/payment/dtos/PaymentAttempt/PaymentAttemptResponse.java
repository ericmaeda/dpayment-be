package com.erico.dpayment.payment.dtos.PaymentAttempt;

import com.erico.dpayment.payment.enums.PaymentStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentAttemptResponse(
        UUID id,
        UUID walletId,
        UUID orderId,
        Long amount,
        String idempotencyKey,
        PaymentStatus paymentStatus,
        String failureReason,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
