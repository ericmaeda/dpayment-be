package com.erico.dpayment.payment.models;

import com.erico.dpayment.payment.enums.TicketStatus;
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
public class Ticket {

    @Id
    @NotNull
    private UUID id;

    private UUID orderId;

    private Integer ticketNumber;

    private String ticketCode;

    private TicketStatus status;

    private OffsetDateTime issuedAt;

    private OffsetDateTime usedAt;

}
