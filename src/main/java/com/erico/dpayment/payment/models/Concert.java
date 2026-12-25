package com.erico.dpayment.payment.models;

import com.erico.dpayment.payment.enums.ConcertStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Concert {

    @Id
    @NotNull
    private UUID id;

    private String concertName;

    private String concertDescription;

    private String concertVenue;

    private OffsetDateTime concertDate;

    private Long ticketPrice;

    private Integer totalQuota;

    private Integer availableQuota;

    private ConcertStatus status;

    private List<Order> orders;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

}
