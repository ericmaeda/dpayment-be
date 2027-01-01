package com.erico.dpayment.payment.mappers;

import com.erico.dpayment.payment.enums.PaymentStatus;
import com.erico.dpayment.payment.models.PaymentAttempt;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.UUID;

public class PaymentAttemptMapper implements RowMapper<PaymentAttempt> {

    @Override
    public PaymentAttempt mapRow(ResultSet rs, int rowNum) throws SQLException {
        return PaymentAttempt.builder()
                .id(rs.getObject("id", UUID.class))
                .walletId(rs.getObject("wallet_id", UUID.class))
                .orderId(rs.getObject("order_id", UUID.class))
                .amount(rs.getLong("amount"))
                .idempotencyKey(rs.getString("idempotency_key"))
                .paymentStatus(PaymentStatus.valueOf(rs.getString("status")))
                .failureReason(rs.getString("failure_reason"))
                .createdAt(rs.getObject("created_at", OffsetDateTime.class))
                .updatedAt(rs.getObject("updated_at", OffsetDateTime.class))
                .build();
    }
}
