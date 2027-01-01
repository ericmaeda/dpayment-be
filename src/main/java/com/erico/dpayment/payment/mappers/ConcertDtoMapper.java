package com.erico.dpayment.payment.mappers;

import com.erico.dpayment.payment.dtos.Concert.ConcertResponse;
import com.erico.dpayment.payment.dtos.Concert.CreateConcertRequest;
import com.erico.dpayment.payment.dtos.Concert.UpdateConcertRequest;
import com.erico.dpayment.payment.models.Concert;

public final class ConcertDtoMapper {

    private ConcertDtoMapper() {
    }

    public static ConcertResponse toResponse(Concert concert) {
        return new ConcertResponse(
                concert.getId(),
                concert.getConcertName(),
                concert.getConcertDescription(),
                concert.getConcertVenue(),
                concert.getConcertDate(),
                concert.getTicketPrice(),
                concert.getTotalQuota(),
                concert.getAvailableQuota(),
                concert.getStatus(),
                concert.getCreatedAt(),
                concert.getUpdatedAt()
        );
    }

    public static Concert toModel(CreateConcertRequest request) {
        return Concert.builder()
                .concertName(request.concertName())
                .concertDescription(request.concertDescription())
                .concertVenue(request.concertVenue())
                .concertDate(request.concertDate())
                .ticketPrice(request.ticketPrice())
                .totalQuota(request.totalQuota())
                .availableQuota(request.availableQuota())
                .status(request.status())
                .build();
    }

    public static Concert toModel(UpdateConcertRequest request) {
        return Concert.builder()
                .concertName(request.concertName())
                .concertDescription(request.concertDescription())
                .concertVenue(request.concertVenue())
                .concertDate(request.concertDate())
                .ticketPrice(request.ticketPrice())
                .totalQuota(request.totalQuota())
                .availableQuota(request.availableQuota())
                .status(request.status())
                .build();
    }

}
