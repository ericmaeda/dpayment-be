package com.erico.dpayment.payment.services.TicketService;

import com.erico.dpayment.payment.models.Ticket;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TicketService {

    List<Ticket> findAll();

    List<Ticket> findByOrderId(UUID orderId);

    Optional<Ticket> findById(UUID id);

    Ticket getById(UUID id);

    int countByOrderId(UUID orderId);

    Ticket addTicket(Ticket ticket);

    boolean addTicketIfAbsent(Ticket ticket);

    Ticket updateTicket(Ticket ticket);

    Ticket markAsUsed(UUID id);

    Ticket cancelTicket(UUID id);

    void deleteTicket(UUID id);

}
