package com.erico.dpayment.payment.contracts;

import java.time.Instant;
import java.util.UUID;

public record PaymentSucceededEvent(
        UUID eventId,
        String eventType,
        int eventVersion,
        Instant occuredAt,
        UUID paymentId,
        UUID orderId,
        UUID concertId,
        UUID walletId,
        int quantity,
        long amount,
        String currency
) {}
