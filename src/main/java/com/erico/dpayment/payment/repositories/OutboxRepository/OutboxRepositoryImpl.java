package com.erico.dpayment.payment.repositories.OutboxRepository;

import com.erico.dpayment.payment.enums.OutboxEventStatus;
import com.erico.dpayment.payment.mappers.OutboxEventMapper;
import com.erico.dpayment.payment.models.OutboxEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class OutboxRepositoryImpl implements OutboxRepository {

    private final JdbcTemplate jdbcTemplate;
    private final OutboxEventMapper outboxEventMapper = new OutboxEventMapper();

    @Override
    public OutboxEvent insert(OutboxEvent event) {
        String sql =
                """
                    INSERT INTO dpayment.outbox_events
                        (id, event_id, aggregate_type, aggregate_id, event_type,
                         event_version, routing_key, payload, status)
                    VALUES
                        (COALESCE(?::uuid, gen_random_uuid()), ?, ?, ?, ?, ?, ?, ?::jsonb, ?)
                    RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                outboxEventMapper,
                event.getId(),
                event.getEventId(),
                event.getAggregateType(),
                event.getAggregateId(),
                event.getEventType(),
                event.getEventVersion(),
                event.getRoutingKey(),
                event.getPayload(),
                event.getStatus() != null
                        ? event.getStatus().name()
                        : OutboxEventStatus.PENDING.name()
        );
    }

    @Override
    public List<OutboxEvent> claimBatch(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit outbox harus lebih dari 0");
        }

        String sql =
                """
                    UPDATE dpayment.outbox_events
                    SET status = 'PUBLISHING',
                        attempts = attempts + 1,
                        next_attempt_at = CURRENT_TIMESTAMP + INTERVAL '30 seconds'
                    WHERE id IN (
                        SELECT id
                        FROM dpayment.outbox_events
                        WHERE (status = 'PENDING' AND next_attempt_at <= CURRENT_TIMESTAMP)
                           OR (status = 'PUBLISHING' AND next_attempt_at <= CURRENT_TIMESTAMP)
                        ORDER BY created_at
                        LIMIT ?
                        FOR UPDATE SKIP LOCKED
                    )
                    RETURNING *
                """;

        return jdbcTemplate.query(sql, outboxEventMapper, limit);
    }

    @Override
    public void markPublished(UUID id) {
        String sql =
                """
                    UPDATE dpayment.outbox_events
                    SET status = 'PUBLISHED',
                        published_at = CURRENT_TIMESTAMP,
                        last_error = NULL
                    WHERE id = ? AND status = 'PUBLISHING'
                """;

        jdbcTemplate.update(sql, id);
    }

    @Override
    public void scheduleRetry(UUID id, OffsetDateTime nextAttemptAt, String error) {
        String sql =
                """
                    UPDATE dpayment.outbox_events
                    SET status = 'PENDING',
                        next_attempt_at = ?,
                        last_error = ?
                    WHERE id = ? AND status = 'PUBLISHING'
                """;

        jdbcTemplate.update(sql, nextAttemptAt, error, id);
    }

    @Override
    public void markFailed(UUID id, String error) {
        String sql =
                """
                    UPDATE dpayment.outbox_events
                    SET status = 'FAILED',
                        last_error = ?
                    WHERE id = ? AND status = 'PUBLISHING'
                """;

        jdbcTemplate.update(sql, error, id);
    }

}
