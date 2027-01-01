package com.erico.dpayment.payment.repositories.ConcertRepository;

import com.erico.dpayment.payment.mappers.ConcertMapper;
import com.erico.dpayment.payment.models.Concert;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ConcertRepositoryImpl implements ConcertRepository {

    private final JdbcTemplate jdbcTemplate;
    private final ConcertMapper concertMapper = new ConcertMapper();

    @Override
    public List<Concert> findAll() {
        String sql =
                """
                    SELECT * FROM dpayment.concerts
                    ORDER BY concert_date, id
                """;

        return jdbcTemplate.query(sql, concertMapper);
    }

    @Override
    public Concert findById(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.concerts WHERE id = ?
                """;

        return jdbcTemplate.query(sql, concertMapper, id)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    public Concert findByIdForUpdate(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.concerts WHERE id = ? FOR UPDATE
                """;

        return jdbcTemplate.query(sql, concertMapper, id)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    public Concert addConcert(Concert concert) {
        String sql =
                """
                    INSERT INTO dpayment.concerts
                        (id, concert_name, concert_description, concert_venue, concert_date,
                         ticket_price, total_quota, available_quota, status)
                    VALUES
                        (COALESCE(?::uuid, gen_random_uuid()), ?, ?, ?, ?, ?, ?, ?, COALESCE(?, 'UPCOMING'))
                    RETURNING *
                """;

        Integer availableQuota = concert.getAvailableQuota() != null
                ? concert.getAvailableQuota()
                : concert.getTotalQuota();

        return jdbcTemplate.queryForObject(
                sql,
                concertMapper,
                concert.getId(),
                concert.getConcertName(),
                concert.getConcertDescription(),
                concert.getConcertVenue(),
                concert.getConcertDate(),
                concert.getTicketPrice(),
                concert.getTotalQuota(),
                availableQuota,
                concert.getStatus() != null ? concert.getStatus().name() : null
        );
    }

    @Override
    public Concert updateConcert(Concert concert) {
        String sql =
                """
                    UPDATE dpayment.concerts
                    SET concert_name = ?,
                        concert_description = ?,
                        concert_venue = ?,
                        concert_date = ?,
                        ticket_price = ?,
                        total_quota = ?,
                        available_quota = ?,
                        status = COALESCE(?, status),
                        updated_at = CURRENT_TIMESTAMP
                    WHERE id = ?
                    RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                concertMapper,
                concert.getConcertName(),
                concert.getConcertDescription(),
                concert.getConcertVenue(),
                concert.getConcertDate(),
                concert.getTicketPrice(),
                concert.getTotalQuota(),
                concert.getAvailableQuota(),
                concert.getStatus() != null ? concert.getStatus().name() : null,
                concert.getId()
        );
    }

    @Override
    public void deleteConcert(UUID id) {
        String sql =
                """
                    DELETE FROM dpayment.concerts WHERE id = ?
                """;

        jdbcTemplate.update(sql, id);
    }

    @Override
    public int decrementAvailableQuota(UUID concertId, int quantity) {
        String sql =
                """
                    UPDATE dpayment.concerts
                    SET available_quota = available_quota - ?,
                        updated_at = CURRENT_TIMESTAMP
                    WHERE id = ? AND available_quota >= ?
                """;

        return jdbcTemplate.update(sql, quantity, concertId, quantity);
    }

}
