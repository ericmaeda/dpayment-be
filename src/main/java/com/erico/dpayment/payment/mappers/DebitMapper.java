package com.erico.dpayment.payment.mappers;

import com.erico.dpayment.payment.models.Debit;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.UUID;

public class DebitMapper implements RowMapper<Debit> {

    @Override
    public Debit mapRow(ResultSet rs, int rowNum) throws SQLException {
        return Debit.builder()
                .id(rs.getObject("id", UUID.class))
                .paymentId(rs.getObject("payment_id", UUID.class))
                .amount(rs.getLong("amount"))
                .balanceBefore(rs.getLong("balance_before"))
                .balanceAfter(rs.getLong("balance_after"))
                .createdAt(rs.getObject("created_at", OffsetDateTime.class))
                .build();
    }
}
