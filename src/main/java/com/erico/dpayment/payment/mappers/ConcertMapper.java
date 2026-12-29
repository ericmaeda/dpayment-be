package com.erico.dpayment.payment.mappers;

import com.erico.dpayment.payment.enums.ConcertStatus;
import com.erico.dpayment.payment.models.Concert;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.UUID;

public class ConcertMapper implements RowMapper<Concert> {

    @Override
    public Concert mapRow(ResultSet rs, int rowNum) throws SQLException {
        return Concert.builder()
                .id(rs.getObject("id", UUID.class))
                .concertName(rs.getString("concert_name"))
                .concertDescription(rs.getString("concert_description"))
                .concertVenue(rs.getString("concert_venue"))
                .concertDate(rs.getObject("concert_date", OffsetDateTime.class))
                .ticketPrice(rs.getLong("ticket_price"))
                .totalQuota(rs.getObject("total_quota", Integer.class))
                .availableQuota(rs.getObject("available_quota", Integer.class))
                .status(ConcertStatus.valueOf(rs.getString("status")))
                .createdAt(rs.getObject("created_at", OffsetDateTime.class))
                .updatedAt(rs.getObject("updated_at", OffsetDateTime.class))
                .build();
    }
}
