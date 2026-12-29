package com.erico.dpayment.payment.mappers;

import com.erico.dpayment.payment.enums.OrderStatus;
import com.erico.dpayment.payment.models.Order;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.UUID;

public class OrderMapper implements RowMapper<Order> {

    @Override
    public Order mapRow(ResultSet rs, int rowNum) throws SQLException {
        return Order.builder()
                .id(rs.getObject("id", UUID.class))
                .ordererId(rs.getObject("orderer_id", UUID.class))
                .concertId(rs.getObject("concert_id", UUID.class))
                .quantity(rs.getObject("quantity", Integer.class))
                .unitPrice(rs.getLong("unit_price"))
                .totalAmount(rs.getLong("total_amount"))
                .status(OrderStatus.valueOf(rs.getString("status")))
                .createdAt(rs.getObject("created_at", OffsetDateTime.class))
                .updatedAt(rs.getObject("updated_at", OffsetDateTime.class))
                .build();
    }
}
