package com.erico.dpayment.payment.controllers;

import com.erico.dpayment.payment.dtos.Order.CreateOrderRequest;
import com.erico.dpayment.payment.dtos.Order.OrderResponse;
import com.erico.dpayment.payment.dtos.Order.UpdateOrderQuantityRequest;
import com.erico.dpayment.payment.mappers.OrderDtoMapper;
import com.erico.dpayment.payment.models.Order;
import com.erico.dpayment.payment.services.OrderService.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public List<OrderResponse> findAll() {
        return orderService.findAll()
                .stream()
                .map(OrderDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public OrderResponse findById(@PathVariable UUID id) {
        return OrderDtoMapper.toResponse(orderService.getById(id));
    }

    @GetMapping("/user/{userId}")
    public List<OrderResponse> findByUserId(@PathVariable UUID userId) {
        return orderService.findByUserId(userId)
                .stream()
                .map(OrderDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/concert/{concertId}")
    public List<OrderResponse> findByConcertId(@PathVariable UUID concertId) {
        return orderService.findByConcertId(concertId)
                .stream()
                .map(OrderDtoMapper::toResponse)
                .toList();
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        Order created = orderService.createOrder(
                request.ordererId(),
                request.concertId(),
                request.quantity()
        );

        return ResponseEntity
                .created(URI.create("/api/orders/" + created.getId()))
                .body(OrderDtoMapper.toResponse(created));
    }

    @PatchMapping("/{id}/quantity")
    public OrderResponse updateQuantity(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateOrderQuantityRequest request
    ) {
        Order updated = orderService.updateQuantity(id, request.quantity());
        return OrderDtoMapper.toResponse(updated);
    }

    @PatchMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable UUID id) {
        return OrderDtoMapper.toResponse(orderService.cancelOrder(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

}
