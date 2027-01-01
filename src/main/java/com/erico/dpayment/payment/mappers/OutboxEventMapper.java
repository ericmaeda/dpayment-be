package com.erico.dpayment.payment.mappers;

import com.erico.dpayment.payment.enums.OutboxEventStatus;
import com.erico.dpayment.payment.models.OutboxEvent;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.UUID;

public class OutboxEventMapper implements RowMapper<OutboxEvent> {

    @Override
    public OutboxEvent mapRow(ResultSet rs, int rowNum) throws SQLException {
        return OutboxEvent.builder()
                .id(rs.getObject("id", UUID.class))
                .eventId(rs.getObject("event_id", UUID.class))
                .aggregateType(rs.getString("aggregate_type"))
                .aggregateId(rs.getObject("aggregate_id", UUID.class))
                .eventType(rs.getString("event_type"))
                .eventVersion(rs.getInt("event_version"))
                .routingKey(rs.getString("routing_key"))
                .payload(rs.getString("payload"))
                .status(OutboxEventStatus.valueOf(rs.getString("status")))
                .attempts(rs.getInt("attempts"))
                .nextAttemptAt(rs.getObject("next_attempt_at", OffsetDateTime.class))
                .lastError(rs.getString("last_error"))
                .createdAt(rs.getObject("created_at", OffsetDateTime.class))
                .publishedAt(rs.getObject("published_at", OffsetDateTime.class))
                .build();
    }

}
