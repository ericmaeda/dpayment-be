package com.erico.dpayment.payment.dtos.Order;

import com.erico.dpayment.payment.enums.OrderStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        UUID ordererId,
        UUID concertId,
        Integer quantity,
        Long unitPrice,
        Long totalAmount,
        OrderStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
