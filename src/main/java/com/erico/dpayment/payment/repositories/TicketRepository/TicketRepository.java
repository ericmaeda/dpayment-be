package com.erico.dpayment.payment.repositories.TicketRepository;

import com.erico.dpayment.payment.models.Ticket;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TicketRepository {

    List<Ticket> findAll();

    List<Ticket> findByOrderId(UUID id);

    Optional<Ticket> findById(UUID id);

    int countByOrderId(UUID orderId);

    Ticket addTicket(Ticket ticket);

    /**
     * Menyisipkan tiket bila pasangan (order_id, ticket_number) belum ada.
     *
     * @return true bila tiket baru tersimpan, false bila unit tersebut sudah ada
     */
    boolean addTicketIfAbsent(Ticket ticket);

    Ticket updateTicket(Ticket ticket);

    void deleteTicket(UUID id);

}
