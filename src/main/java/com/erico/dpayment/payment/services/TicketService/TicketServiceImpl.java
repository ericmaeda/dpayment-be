package com.erico.dpayment.payment.services.TicketService;

import com.erico.dpayment.payment.enums.OrderStatus;
import com.erico.dpayment.payment.enums.TicketStatus;
import com.erico.dpayment.payment.exceptions.DuplicateTicketException;
import com.erico.dpayment.payment.exceptions.OrderNotFoundException;
import com.erico.dpayment.payment.exceptions.TicketNotFoundException;
import com.erico.dpayment.payment.models.Order;
import com.erico.dpayment.payment.models.Ticket;
import com.erico.dpayment.payment.repositories.OrderRepository.OrderRepository;
import com.erico.dpayment.payment.repositories.TicketRepository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Ticket> findAll() {
        return ticketRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Ticket> findByOrderId(UUID orderId) {
        requireId(orderId, "Id order");
        return ticketRepository.findByOrderId(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Ticket> findById(UUID id) {
        requireId(id, "Id tiket");
        return ticketRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Ticket getById(UUID id) {
        requireId(id, "Id tiket");
        return ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException("Tiket dengan id " + id + " tidak ditemukan"));
    }

    @Override
    @Transactional(readOnly = true)
    public int countByOrderId(UUID orderId) {
        requireId(orderId, "Id order");
        return ticketRepository.countByOrderId(orderId);
    }

    @Override
    @Transactional
    public Ticket addTicket(Ticket ticket) {
        Order order = validateTicketAndOrder(ticket);

        if (ticket.getStatus() == null) {
            ticket.setStatus(TicketStatus.ISSUED);
        }
        if (ticket.getTicketCode() == null || ticket.getTicketCode().isBlank()) {
            ticket.setTicketCode(generateTicketCode(order.getId(), ticket.getTicketNumber()));
        } else {
            ticket.setTicketCode(ticket.getTicketCode().trim());
        }
        validateTicketCode(ticket.getTicketCode());

        try {
            return ticketRepository.addTicket(ticket);
        } catch (DuplicateKeyException e) {
            throw new DuplicateTicketException(
                    "Tiket untuk order " + order.getId()
                            + " nomor " + ticket.getTicketNumber()
                            + " atau kode " + ticket.getTicketCode()
                            + " sudah ada",
                    e
            );
        }
    }

    @Override
    @Transactional
    public boolean addTicketIfAbsent(Ticket ticket) {
        Order order = validateTicketAndOrder(ticket);

        if (ticket.getStatus() == null) {
            ticket.setStatus(TicketStatus.ISSUED);
        }
        if (ticket.getTicketCode() == null || ticket.getTicketCode().isBlank()) {
            ticket.setTicketCode(generateTicketCode(order.getId(), ticket.getTicketNumber()));
        } else {
            ticket.setTicketCode(ticket.getTicketCode().trim());
        }
        validateTicketCode(ticket.getTicketCode());

        try {
            return ticketRepository.addTicketIfAbsent(ticket);
        } catch (DuplicateKeyException e) {
            throw new DuplicateTicketException(
                    "Kode tiket sudah digunakan oleh tiket lain: " + ticket.getTicketCode(),
                    e
            );
        }
    }

    @Override
    @Transactional
    public Ticket updateTicket(Ticket ticket) {
        if (ticket == null || ticket.getId() == null) {
            throw new IllegalArgumentException("Id tiket wajib diisi");
        }
        Ticket existing = getById(ticket.getId());
        Order order = validateTicketAndOrder(ticket);

        if (ticket.getStatus() == null) {
            ticket.setStatus(existing.getStatus());
        }
        if (ticket.getTicketCode() == null || ticket.getTicketCode().isBlank()) {
            ticket.setTicketCode(existing.getTicketCode());
        } else {
            ticket.setTicketCode(ticket.getTicketCode().trim());
        }
        validateTicketCode(ticket.getTicketCode());

        if (ticket.getStatus() == TicketStatus.USED && ticket.getUsedAt() == null) {
            ticket.setUsedAt(OffsetDateTime.now());
        }
        if (ticket.getStatus() != TicketStatus.USED) {
            ticket.setUsedAt(null);
        }

        try {
            ticketRepository.updateTicket(ticket);
        } catch (DuplicateKeyException e) {
            throw new DuplicateTicketException(
                    "Tiket untuk order " + order.getId()
                            + " nomor " + ticket.getTicketNumber()
                            + " atau kode " + ticket.getTicketCode()
                            + " sudah ada",
                    e
            );
        }
        return getById(ticket.getId());
    }

    @Override
    @Transactional
    public Ticket markAsUsed(UUID id) {
        Ticket ticket = getById(id);
        if (ticket.getStatus() == TicketStatus.USED) {
            return ticket;
        }
        if (ticket.getStatus() != TicketStatus.ISSUED) {
            throw new IllegalStateException(
                    "Tiket " + id + " tidak dapat digunakan karena berstatus " + ticket.getStatus()
            );
        }

        ticket.setStatus(TicketStatus.USED);
        ticket.setUsedAt(OffsetDateTime.now());
        ticketRepository.updateTicket(ticket);
        return getById(id);
    }

    @Override
    @Transactional
    public Ticket cancelTicket(UUID id) {
        Ticket ticket = getById(id);
        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            return ticket;
        }
        if (ticket.getStatus() == TicketStatus.USED) {
            throw new IllegalStateException("Tiket yang sudah digunakan tidak dapat dibatalkan");
        }

        ticket.setStatus(TicketStatus.CANCELLED);
        ticket.setUsedAt(null);
        ticketRepository.updateTicket(ticket);
        return getById(id);
    }

    @Override
    @Transactional
    public void deleteTicket(UUID id) {
        requireId(id, "Id tiket");
        getById(id);
        ticketRepository.deleteTicket(id);
    }

    private Order validateTicketAndOrder(Ticket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Tiket wajib diisi");
        }
        if (ticket.getOrderId() == null) {
            throw new IllegalArgumentException("Id order wajib diisi");
        }
        if (ticket.getTicketNumber() == null || ticket.getTicketNumber() < 1) {
            throw new IllegalArgumentException("Nomor tiket harus minimal 1");
        }

        Order order = orderRepository.findByOrderId(ticket.getOrderId());
        if (order == null) {
            throw new OrderNotFoundException("Order dengan id " + ticket.getOrderId() + " tidak ditemukan");
        }
        if (order.getStatus() != OrderStatus.PAID) {
            throw new IllegalStateException(
                    "Tiket hanya dapat diterbitkan untuk order yang sudah PAID"
            );
        }
        if (ticket.getTicketNumber() > order.getQuantity()) {
            throw new IllegalArgumentException(
                    "Nomor tiket " + ticket.getTicketNumber()
                            + " melebihi jumlah tiket pada order: " + order.getQuantity()
            );
        }
        return order;
    }

    private void validateTicketCode(String ticketCode) {
        if (ticketCode == null || ticketCode.isBlank()) {
            throw new IllegalArgumentException("Kode tiket wajib diisi");
        }
        if (ticketCode.length() > 100) {
            throw new IllegalArgumentException("Kode tiket maksimal 100 karakter");
        }
    }

    private String generateTicketCode(UUID orderId, int ticketNumber) {
        return "TKT-" + orderId + "-" + ticketNumber;
    }

    private void requireId(UUID id, String label) {
        if (id == null) {
            throw new IllegalArgumentException(label + " wajib diisi");
        }
    }

}
