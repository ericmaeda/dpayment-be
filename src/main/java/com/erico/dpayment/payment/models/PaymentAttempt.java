package com.erico.dpayment.payment.models;

import com.erico.dpayment.payment.enums.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentAttempt {

    @Id
    @NotNull
    private UUID id;

    private UUID walletId;

    private UUID orders;

    private Long amount;

    private String idempotencyKey;

    private PaymentStatus paymentStatus;

    private String failureReason;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

}
