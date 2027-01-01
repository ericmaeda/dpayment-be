package com.erico.dpayment.payment.dtos.Payment;

import com.erico.dpayment.payment.enums.OrderStatus;

import java.util.UUID;

public record PaymentResponse(
        UUID paymentId,
        UUID orderId,
        Long amount,
        String idempotenceKey,
        OrderStatus orderStatus,
        boolean replayed
) {}
