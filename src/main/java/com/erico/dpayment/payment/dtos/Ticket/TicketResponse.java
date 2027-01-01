package com.erico.dpayment.payment.dtos.Ticket;

import com.erico.dpayment.payment.enums.TicketStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TicketResponse(
        UUID id,
        UUID orderId,
        Integer ticketNumber,
        String ticketCode,
        TicketStatus status,
        OffsetDateTime issuedAt,
        OffsetDateTime usedAt
) {
}
