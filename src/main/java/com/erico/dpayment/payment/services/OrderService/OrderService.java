package com.erico.dpayment.payment.services.OrderService;

import com.erico.dpayment.payment.models.Order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderService {

    List<Order> findAll();

    List<Order> findByUserId(UUID userId);

    List<Order> findByConcertId(UUID concertId);

    Optional<Order> findById(UUID id);

    Order getById(UUID id);

    Order getByIdForUpdate(UUID id);

    Order createOrder(Order order);

    Order createOrder(UUID ordererId, UUID concertId, int quantity);

    Order updateQuantity(UUID id, int quantity);

    Order cancelOrder(UUID id);

    Order markAsPaid(UUID id);

    void deleteOrder(UUID id);

}
