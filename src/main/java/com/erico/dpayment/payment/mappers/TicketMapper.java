package com.erico.dpayment.payment.mappers;

import com.erico.dpayment.payment.enums.TicketStatus;
import com.erico.dpayment.payment.models.Ticket;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.UUID;

public class TicketMapper implements RowMapper<Ticket> {

    @Override
    public Ticket mapRow(ResultSet rs, int rowNum) throws SQLException {
        return Ticket.builder()
                .id(rs.getObject("id", UUID.class))
                .orderId(rs.getObject("order_id", UUID.class))
                .ticketNumber(rs.getObject("ticket_number", Integer.class))
                .ticketCode(rs.getString("ticket_code"))
                .status(TicketStatus.valueOf(rs.getString("status")))
                .issuedAt(rs.getObject("issued_at", OffsetDateTime.class))
                .usedAt(rs.getObject("used_at", OffsetDateTime.class))
                .build();
    }
}
