package com.erico.dpayment.payment.dtos.Ticket;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UpdateTicketRequest(
        @NotNull(message = "Id order wajib diisi")
        UUID orderId,

        @NotNull(message = "Nomor tiket wajib diisi")
        @Min(value = 1, message = "Nomor tiket minimal 1")
        Integer ticketNumber,

        @Size(max = 100, message = "Kode tiket maksimal 100 karakter")
        String ticketCode
) {
}
