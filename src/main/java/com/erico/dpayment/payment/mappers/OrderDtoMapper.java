package com.erico.dpayment.payment.mappers;

import com.erico.dpayment.payment.dtos.Order.OrderResponse;
import com.erico.dpayment.payment.models.Order;

public final class OrderDtoMapper {

    private OrderDtoMapper() {
    }

    public static OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getOrdererId(),
                order.getConcertId(),
                order.getQuantity(),
                order.getUnitPrice(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

}
