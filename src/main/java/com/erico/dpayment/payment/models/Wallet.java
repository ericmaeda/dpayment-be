package com.erico.dpayment.payment.models;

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
public class Wallet {

    @Id
    @NotNull
    private UUID id;

    private UUID owner;

    private Long balance;

    private List<PaymentAttempt> paymentAttempts;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

}
