package com.erico.dpayment.payment.models;

import com.erico.dpayment.payment.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @NotNull
    private UUID id;

    private UUID ordererId;

    private UUID concertId;

    private Integer quantity;

    private Long unitPrice;

    private Long totalAmount;

    private OrderStatus status;

    private List<Ticket> tickets;

    private List<PaymentAttempt> paymentAttempts;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

}
