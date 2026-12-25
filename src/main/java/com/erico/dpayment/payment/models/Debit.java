package com.erico.dpayment.payment.models;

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
public class Debit {

    @Id
    @NotNull
    private UUID id;

    private UUID paymentId;

    private Long amount;

    private Long balanceBefore;

    private Long balanceAfter;

    private OffsetDateTime createdAt;

}
