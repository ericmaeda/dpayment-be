package com.erico.dpayment.payment.repositories.OrderRepository;

import com.erico.dpayment.payment.mappers.OrderMapper;
import com.erico.dpayment.payment.models.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryImpl implements OrderRepository {

    private final JdbcTemplate jdbcTemplate;
    private final OrderMapper orderMapper = new OrderMapper();

    @Override
    public List<Order> findAll() {
        String sql =
                """
                    SELECT * FROM dpayment.orders
                    ORDER BY created_at DESC, id
                """;

        return jdbcTemplate.query(sql, orderMapper);
    }

    @Override
    public List<Order> findByUserId(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.orders
                    WHERE orderer_id = ?
                    ORDER BY created_at DESC, id
                """;

        return jdbcTemplate.query(sql, orderMapper, id);
    }

    @Override
    public List<Order> findByConcertId(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.orders
                    WHERE concert_id = ?
                    ORDER BY created_at DESC, id
                """;

        return jdbcTemplate.query(sql, orderMapper, id);
    }

    @Override
    public Order findByOrderId(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.orders WHERE id = ?
                """;

        return jdbcTemplate.query(sql, orderMapper, id)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    public Order findByOrderIdForUpdate(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.orders WHERE id = ? FOR UPDATE
                """;

        return jdbcTemplate.query(sql, orderMapper, id)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    public Order createOrder(Order order) {
        String sql =
                """
                    INSERT INTO dpayment.orders
                        (id, orderer_id, concert_id, quantity, unit_price, total_amount, status)
                    VALUES
                        (COALESCE(?::uuid, gen_random_uuid()), ?, ?, ?, ?, ?, COALESCE(?, 'PENDING'))
                    RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                orderMapper,
                order.getId(),
                order.getOrdererId(),
                order.getConcertId(),
                order.getQuantity(),
                order.getUnitPrice(),
                order.getTotalAmount(),
                order.getStatus() != null ? order.getStatus().name() : null
        );
    }

    @Override
    public Order updateOrder(Order order) {
        String sql =
                """
                    UPDATE dpayment.orders
                    SET orderer_id = ?,
                        concert_id = ?,
                        quantity = ?,
                        unit_price = ?,
                        total_amount = ?,
                        status = COALESCE(?, status),
                        updated_at = CURRENT_TIMESTAMP
                    WHERE id = ?
                    RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                orderMapper,
                order.getOrdererId(),
                order.getConcertId(),
                order.getQuantity(),
                order.getUnitPrice(),
                order.getTotalAmount(),
                order.getStatus() != null ? order.getStatus().name() : null,
                order.getId()
        );
    }

    @Override
    public void deleteOrder(UUID id) {
        String sql =
                """
                    DELETE FROM dpayment.orders WHERE id = ?
                """;

        jdbcTemplate.update(sql, id);
    }

    @Override
    public int markAsPaid(UUID id) {
        String sql =
                """
                    UPDATE dpayment.orders
                    SET status = 'PAID', updated_at = CURRENT_TIMESTAMP
                    WHERE id = ? AND status = 'PENDING'
                """;

        return jdbcTemplate.update(sql, id);
    }

}
