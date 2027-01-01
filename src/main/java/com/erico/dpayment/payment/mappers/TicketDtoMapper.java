package com.erico.dpayment.payment.mappers;

import com.erico.dpayment.payment.dtos.Ticket.CreateTicketRequest;
import com.erico.dpayment.payment.dtos.Ticket.TicketResponse;
import com.erico.dpayment.payment.dtos.Ticket.UpdateTicketRequest;
import com.erico.dpayment.payment.models.Ticket;

public final class TicketDtoMapper {

    private TicketDtoMapper() {
    }

    public static TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getOrderId(),
                ticket.getTicketNumber(),
                ticket.getTicketCode(),
                ticket.getStatus(),
                ticket.getIssuedAt(),
                ticket.getUsedAt()
        );
    }

    public static Ticket toModel(CreateTicketRequest request) {
        return Ticket.builder()
                .orderId(request.orderId())
                .ticketNumber(request.ticketNumber())
                .ticketCode(request.ticketCode())
                .build();
    }

    public static Ticket toModel(UpdateTicketRequest request) {
        return Ticket.builder()
                .orderId(request.orderId())
                .ticketNumber(request.ticketNumber())
                .ticketCode(request.ticketCode())
                .build();
    }

}
