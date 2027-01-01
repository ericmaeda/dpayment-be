package com.erico.dpayment.payment.repositories.PaymentAttemptRepository;

import com.erico.dpayment.payment.mappers.PaymentAttemptMapper;
import com.erico.dpayment.payment.models.PaymentAttempt;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PaymentAttemptRepositoryImpl implements PaymentAttemptRepository {

    private final JdbcTemplate jdbcTemplate;
    private final PaymentAttemptMapper paymentAttemptMapper = new PaymentAttemptMapper();

    @Override
    public List<PaymentAttempt> findAll() {
        String sql =
                """
                    SELECT * FROM dpayment.payment_attempts
                    ORDER BY attempt_seq
                """;

        return jdbcTemplate.query(sql, paymentAttemptMapper);
    }

    @Override
    public List<PaymentAttempt> findByWalletId(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.payment_attempts
                    WHERE wallet_id = ?
                    ORDER BY attempt_seq
                """;

        return jdbcTemplate.query(sql, paymentAttemptMapper, id);
    }

    @Override
    public List<PaymentAttempt> findByOrderId(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.payment_attempts
                    WHERE order_id = ?
                    ORDER BY attempt_seq
                """;

        return jdbcTemplate.query(sql, paymentAttemptMapper, id);
    }

    @Override
    public PaymentAttempt findById(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.payment_attempts WHERE id = ?
                """;

        return jdbcTemplate.query(sql, paymentAttemptMapper, id)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    public Optional<PaymentAttempt> findByWalletIdAndIdempotencyKey(UUID walletId, String idempotencyKey) {
        String sql =
                """
                    SELECT * FROM dpayment.payment_attempts
                    WHERE wallet_id = ? AND idempotency_key = ?
                    ORDER BY attempt_seq
                    LIMIT 1
                """;

        return jdbcTemplate.query(sql, paymentAttemptMapper, walletId, idempotencyKey)
                .stream()
                .findFirst();
    }

    @Override
    public Optional<PaymentAttempt> findSuccessfulByOrderId(UUID orderId) {
        String sql =
                """
                    SELECT * FROM dpayment.payment_attempts
                    WHERE order_id = ? AND status = 'SUCCESS'
                    LIMIT 1
                """;

        return jdbcTemplate.query(sql, paymentAttemptMapper, orderId)
                .stream()
                .findFirst();
    }

    @Override
    public PaymentAttempt createPaymentAttempt(PaymentAttempt paymentAttempt) {
        String sql =
                """
                    INSERT INTO dpayment.payment_attempts
                        (id, wallet_id, order_id, amount, idempotency_key, status, failure_reason)
                    VALUES
                        (COALESCE(?::uuid, gen_random_uuid()), ?, ?, ?, ?, COALESCE(?, 'PENDING'), ?)
                    RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                paymentAttemptMapper,
                paymentAttempt.getId(),
                paymentAttempt.getWalletId(),
                paymentAttempt.getOrderId(),
                paymentAttempt.getAmount(),
                paymentAttempt.getIdempotencyKey(),
                paymentAttempt.getPaymentStatus() != null ? paymentAttempt.getPaymentStatus().name() : null,
                paymentAttempt.getFailureReason()
        );
    }

    @Override
    public PaymentAttempt updatePaymentAttempt(PaymentAttempt paymentAttempt) {
        String sql =
                """
                    UPDATE dpayment.payment_attempts
                    SET wallet_id = ?,
                        order_id = ?,
                        amount = ?,
                        idempotency_key = ?,
                        status = COALESCE(?, status),
                        failure_reason = ?,
                        updated_at = CURRENT_TIMESTAMP
                    WHERE id = ?
                    RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                paymentAttemptMapper,
                paymentAttempt.getWalletId(),
                paymentAttempt.getOrderId(),
                paymentAttempt.getAmount(),
                paymentAttempt.getIdempotencyKey(),
                paymentAttempt.getPaymentStatus() != null ? paymentAttempt.getPaymentStatus().name() : null,
                paymentAttempt.getFailureReason(),
                paymentAttempt.getId()
        );
    }

    @Override
    public void deletePaymentAttempt(UUID id) {
        String sql =
                """
                    DELETE FROM dpayment.payment_attempts WHERE id = ?
                """;

        jdbcTemplate.update(sql, id);
    }

}
