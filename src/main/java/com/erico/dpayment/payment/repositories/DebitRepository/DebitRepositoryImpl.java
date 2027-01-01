package com.erico.dpayment.payment.repositories.DebitRepository;

import com.erico.dpayment.payment.mappers.DebitMapper;
import com.erico.dpayment.payment.models.Debit;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class DebitRepositoryImpl implements DebitRepository {

    private final JdbcTemplate jdbcTemplate;
    private final DebitMapper debitMapper = new DebitMapper();

    @Override
    public List<Debit> findAll() {
        String sql =
                """
                    SELECT * FROM dpayment.debits
                    ORDER BY debit_seq
                """;

        return jdbcTemplate.query(sql, debitMapper);
    }

    @Override
    public Debit findById(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.debits WHERE id = ?
                """;

        return jdbcTemplate.query(sql, debitMapper, id)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    public Debit findByPaymentId(UUID paymentId) {
        String sql =
                """
                    SELECT * FROM dpayment.debits WHERE payment_id = ?
                """;

        return jdbcTemplate.query(sql, debitMapper, paymentId)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    public Debit createDebit(Debit debit) {
        String sql =
                """
                    INSERT INTO dpayment.debits
                        (id, payment_id, order_id, amount, balance_before, balance_after)
                    SELECT
                        COALESCE(?::uuid, gen_random_uuid()), pa.id, pa.order_id, ?, ?, ?
                    FROM dpayment.payment_attempts pa
                    WHERE pa.id = ?
                    RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                debitMapper,
                debit.getId(),
                debit.getAmount(),
                debit.getBalanceBefore(),
                debit.getBalanceAfter(),
                debit.getPaymentId()
        );
    }

    @Override
    public Debit updateDebit(Debit debit) {
        String sql =
                """
                    UPDATE dpayment.debits d
                    SET payment_id = ?,
                        order_id = (
                            SELECT pa.order_id
                            FROM dpayment.payment_attempts pa
                            WHERE pa.id = ?
                        ),
                        amount = ?,
                        balance_before = ?,
                        balance_after = ?
                    WHERE d.id = ?
                    RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                debitMapper,
                debit.getPaymentId(),
                debit.getPaymentId(),
                debit.getAmount(),
                debit.getBalanceBefore(),
                debit.getBalanceAfter(),
                debit.getId()
        );
    }

    @Override
    public void deleteDebit(UUID id) {
        String sql =
                """
                    DELETE FROM dpayment.debits WHERE id = ?
                """;

        jdbcTemplate.update(sql, id);
    }

}
