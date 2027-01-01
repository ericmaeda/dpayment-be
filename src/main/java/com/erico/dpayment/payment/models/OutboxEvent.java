package com.erico.dpayment.payment.models;

import com.erico.dpayment.payment.enums.OutboxEventStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutboxEvent {

    private UUID id;
    private UUID eventId;
    private String aggregateType;
    private UUID aggregateId;
    private String eventType;
    private Integer eventVersion;
    private String routingKey;
    private String payload;
    private OutboxEventStatus status;
    private Integer attempts;
    private OffsetDateTime nextAttemptAt;
    private String lastError;
    private OffsetDateTime createdAt;
    private OffsetDateTime publishedAt;

}
