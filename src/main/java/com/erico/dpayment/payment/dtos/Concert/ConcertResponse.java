package com.erico.dpayment.payment.dtos.Concert;

import com.erico.dpayment.payment.enums.ConcertStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ConcertResponse(
        UUID id,
        String concertName,
        String concertDescription,
        String concertVenue,
        OffsetDateTime concertDate,
        Long ticketPrice,
        Integer totalQuota,
        Integer availableQuota,
        ConcertStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
