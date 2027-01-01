package com.erico.dpayment.payment.controllers;

import com.erico.dpayment.payment.dtos.Ticket.CreateTicketRequest;
import com.erico.dpayment.payment.dtos.Ticket.TicketResponse;
import com.erico.dpayment.payment.dtos.Ticket.UpdateTicketRequest;
import com.erico.dpayment.payment.mappers.TicketDtoMapper;
import com.erico.dpayment.payment.models.Ticket;
import com.erico.dpayment.payment.services.TicketService.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping
    public List<TicketResponse> findAll() {
        return ticketService.findAll()
                .stream()
                .map(TicketDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public TicketResponse findById(@PathVariable UUID id) {
        return TicketDtoMapper.toResponse(ticketService.getById(id));
    }

    @GetMapping("/order/{orderId}")
    public List<TicketResponse> findByOrderId(@PathVariable UUID orderId) {
        return ticketService.findByOrderId(orderId)
                .stream()
                .map(TicketDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/order/{orderId}/count")
    public int countByOrderId(@PathVariable UUID orderId) {
        return ticketService.countByOrderId(orderId);
    }

    @PostMapping
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest request) {
        Ticket ticket = TicketDtoMapper.toModel(request);
        Ticket created = ticketService.addTicket(ticket);

        return ResponseEntity
                .created(URI.create("/api/tickets/" + created.getId()))
                .body(TicketDtoMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public TicketResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTicketRequest request
    ) {
        Ticket ticket = TicketDtoMapper.toModel(request);
        ticket.setId(id);
        Ticket updated = ticketService.updateTicket(ticket);
        return TicketDtoMapper.toResponse(updated);
    }

    @PatchMapping("/{id}/use")
    public TicketResponse markAsUsed(@PathVariable UUID id) {
        return TicketDtoMapper.toResponse(ticketService.markAsUsed(id));
    }

    @PatchMapping("/{id}/cancel")
    public TicketResponse cancel(@PathVariable UUID id) {
        return TicketDtoMapper.toResponse(ticketService.cancelTicket(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        ticketService.deleteTicket(id);
        return ResponseEntity.noContent().build();
    }

}
