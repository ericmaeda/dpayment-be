package com.erico.dpayment.payment.services.OrderService;

import com.erico.dpayment.payment.enums.OrderStatus;
import com.erico.dpayment.payment.exceptions.ConcertNotFoundException;
import com.erico.dpayment.payment.exceptions.OrderNotFoundException;
import com.erico.dpayment.payment.exceptions.UserNotFoundException;
import com.erico.dpayment.payment.models.Concert;
import com.erico.dpayment.payment.models.Order;
import com.erico.dpayment.payment.repositories.ConcertRepository.ConcertRepository;
import com.erico.dpayment.payment.repositories.OrderRepository.OrderRepository;
import com.erico.dpayment.payment.repositories.UserRepository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final int MIN_QUANTITY = 1;
    private static final int MAX_QUANTITY = 3;

    private final OrderRepository orderRepository;
    private final ConcertRepository concertRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByUserId(UUID userId) {
        requireId(userId, "Id user");
        return orderRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByConcertId(UUID concertId) {
        requireId(concertId, "Id konser");
        return orderRepository.findByConcertId(concertId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(UUID id) {
        requireId(id, "Id order");
        return Optional.ofNullable(orderRepository.findByOrderId(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Order getById(UUID id) {
        requireId(id, "Id order");
        Order order = orderRepository.findByOrderId(id);
        if (order == null) {
            throw new OrderNotFoundException("Order dengan id " + id + " tidak ditemukan");
        }
        return order;
    }

    @Override
    @Transactional(readOnly = true)
    public Order getByIdForUpdate(UUID id) {
        requireId(id, "Id order");
        Order order = orderRepository.findByOrderIdForUpdate(id);
        if (order == null) {
            throw new OrderNotFoundException("Order dengan id " + id + " tidak ditemukan");
        }
        return order;
    }

    @Override
    @Transactional
    public Order createOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order wajib diisi");
        }
        return createOrder(order.getOrdererId(), order.getConcertId(), order.getQuantity());
    }

    @Override
    @Transactional
    public Order createOrder(UUID ordererId, UUID concertId, int quantity) {
        requireId(ordererId, "Id pemesan");
        requireId(concertId, "Id konser");
        validateQuantity(quantity);

        if (userRepository.findById(ordererId).isEmpty()) {
            throw new UserNotFoundException("User dengan id " + ordererId + " tidak ditemukan");
        }

        Concert concert = concertRepository.findById(concertId);
        if (concert == null) {
            throw new ConcertNotFoundException("Konser dengan id " + concertId + " tidak ditemukan");
        }
        if (concert.getTicketPrice() == null || concert.getTicketPrice() <= 0) {
            throw new IllegalStateException("Harga tiket konser tidak valid");
        }

        // Harga satuan disalin dari konser pada saat pemesanan.
        long unitPrice = concert.getTicketPrice();
        Order order = Order.builder()
                .ordererId(ordererId)
                .concertId(concertId)
                .quantity(quantity)
                .unitPrice(unitPrice)
                .totalAmount(unitPrice * quantity)
                .status(OrderStatus.PENDING)
                .build();

        return orderRepository.createOrder(order);
    }

    @Override
    @Transactional
    public Order updateQuantity(UUID id, int quantity) {
        requireId(id, "Id order");
        validateQuantity(quantity);

        Order order = getByIdForUpdate(id);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Jumlah tiket hanya bisa diubah untuk order berstatus PENDING"
            );
        }

        // Harga satuan lama dipertahankan; total dihitung ulang.
        order.setQuantity(quantity);
        order.setTotalAmount(order.getUnitPrice() * quantity);
        orderRepository.updateOrder(order);
        return getById(id);
    }

    @Override
    @Transactional
    public Order cancelOrder(UUID id) {
        requireId(id, "Id order");

        Order order = getByIdForUpdate(id);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            return order;
        }
        if (order.getStatus() == OrderStatus.PAID) {
            throw new IllegalStateException("Order yang sudah lunas tidak dapat dibatalkan");
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.updateOrder(order);
        return getById(id);
    }

    @Override
    @Transactional
    public Order markAsPaid(UUID id) {
        requireId(id, "Id order");

        int updated = orderRepository.markAsPaid(id);
        if (updated == 0) {
            Order order = getById(id);
            if (order.getStatus() == OrderStatus.PAID) {
                throw new IllegalStateException("Order " + id + " sudah berstatus PAID");
            }
            throw new IllegalStateException(
                    "Order " + id + " tidak dapat ditandai lunas karena berstatus " + order.getStatus()
            );
        }
        return getById(id);
    }

    @Override
    @Transactional
    public void deleteOrder(UUID id) {
        requireId(id, "Id order");
        getById(id);

        try {
            orderRepository.deleteOrder(id);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    "Order tidak dapat dihapus karena masih memiliki data pembayaran atau tiket",
                    e
            );
        }
    }

    private void validateQuantity(int quantity) {
        if (quantity < MIN_QUANTITY || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException(
                    "Jumlah tiket harus antara " + MIN_QUANTITY + " dan " + MAX_QUANTITY
            );
        }
    }

    private void requireId(UUID id, String label) {
        if (id == null) {
            throw new IllegalArgumentException(label + " wajib diisi");
        }
    }

}
