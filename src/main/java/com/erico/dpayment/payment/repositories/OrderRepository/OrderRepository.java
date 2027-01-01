package com.erico.dpayment.payment.repositories.OrderRepository;

import com.erico.dpayment.payment.models.Order;

import java.util.List;
import java.util.UUID;

public interface OrderRepository {

    List<Order> findAll();

    List<Order> findByUserId(UUID id);

    List<Order> findByConcertId(UUID id);

    Order findByOrderId(UUID id);

    Order findByOrderIdForUpdate(UUID id);

    Order createOrder(Order order);

    Order updateOrder(Order order);

    void deleteOrder(UUID id);

    /**
     * Menandai pesanan PENDING sebagai PAID secara atomik.
     *
     * @return 1 bila berhasil, 0 bila pesanan tidak ditemukan atau sudah tidak PENDING
     */
    int markAsPaid(UUID id);

}
