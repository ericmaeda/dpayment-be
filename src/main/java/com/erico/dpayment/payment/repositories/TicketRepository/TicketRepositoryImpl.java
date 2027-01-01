package com.erico.dpayment.payment.repositories.TicketRepository;

import com.erico.dpayment.payment.mappers.TicketMapper;
import com.erico.dpayment.payment.models.Ticket;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class TicketRepositoryImpl implements TicketRepository {

    private final JdbcTemplate jdbcTemplate;
    private final TicketMapper ticketMapper = new TicketMapper();

    @Override
    public List<Ticket> findAll() {
        String sql =
                """
                    SELECT * FROM dpayment.tickets
                    ORDER BY issued_at, id
                """;

        return jdbcTemplate.query(sql, ticketMapper);
    }

    @Override
    public List<Ticket> findByOrderId(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.tickets
                    WHERE order_id = ?
                    ORDER BY ticket_number
                """;

        return jdbcTemplate.query(sql, ticketMapper, id);
    }

    @Override
    public Optional<Ticket> findById(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.tickets WHERE id = ?
                """;

        return jdbcTemplate.query(sql, ticketMapper, id)
                .stream()
                .findFirst();
    }

    @Override
    public int countByOrderId(UUID orderId) {
        String sql =
                """
                    SELECT COUNT(*) FROM dpayment.tickets WHERE order_id = ?
                """;

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, orderId);
        return count != null ? count : 0;
    }

    @Override
    public Ticket addTicket(Ticket ticket) {
        String sql =
                """
                    INSERT INTO dpayment.tickets
                        (id, order_id, ticket_number, ticket_code, status, issued_at, used_at)
                    VALUES
                        (COALESCE(?::uuid, gen_random_uuid()), ?, ?, ?, COALESCE(?, 'ISSUED'),
                         COALESCE(?::timestamptz, CURRENT_TIMESTAMP), ?)
                    RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                ticketMapper,
                ticket.getId(),
                ticket.getOrderId(),
                ticket.getTicketNumber(),
                ticket.getTicketCode(),
                ticket.getStatus() != null ? ticket.getStatus().name() : null,
                ticket.getIssuedAt(),
                ticket.getUsedAt()
        );
    }

    @Override
    public boolean addTicketIfAbsent(Ticket ticket) {
        String sql =
                """
                    INSERT INTO dpayment.tickets
                        (id, order_id, ticket_number, ticket_code, status, issued_at, used_at)
                    VALUES
                        (COALESCE(?::uuid, gen_random_uuid()), ?, ?, ?, COALESCE(?, 'ISSUED'),
                         COALESCE(?::timestamptz, CURRENT_TIMESTAMP), ?)
                    ON CONFLICT (order_id, ticket_number) DO NOTHING
                """;

        return jdbcTemplate.update(
                sql,
                ticket.getId(),
                ticket.getOrderId(),
                ticket.getTicketNumber(),
                ticket.getTicketCode(),
                ticket.getStatus() != null ? ticket.getStatus().name() : null,
                ticket.getIssuedAt(),
                ticket.getUsedAt()
        ) > 0;
    }

    @Override
    public Ticket updateTicket(Ticket ticket) {
        String sql =
                """
                    UPDATE dpayment.tickets
                    SET order_id = ?,
                        ticket_number = ?,
                        ticket_code = ?,
                        status = COALESCE(?, status),
                        issued_at = ?,
                        used_at = ?
                    WHERE id = ?
                    RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                ticketMapper,
                ticket.getOrderId(),
                ticket.getTicketNumber(),
                ticket.getTicketCode(),
                ticket.getStatus() != null ? ticket.getStatus().name() : null,
                ticket.getIssuedAt(),
                ticket.getUsedAt(),
                ticket.getId()
        );
    }

    @Override
    public void deleteTicket(UUID id) {
        String sql =
                """
                    DELETE FROM dpayment.tickets WHERE id = ?
                """;

        jdbcTemplate.update(sql, id);
    }

}
