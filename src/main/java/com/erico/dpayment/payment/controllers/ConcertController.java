package com.erico.dpayment.payment.controllers;

import com.erico.dpayment.payment.dtos.Concert.ConcertResponse;
import com.erico.dpayment.payment.dtos.Concert.CreateConcertRequest;
import com.erico.dpayment.payment.dtos.Concert.UpdateConcertRequest;
import com.erico.dpayment.payment.dtos.Concert.UpdateConcertStatusRequest;
import com.erico.dpayment.payment.mappers.ConcertDtoMapper;
import com.erico.dpayment.payment.models.Concert;
import com.erico.dpayment.payment.services.ConcertService.ConcertService;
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
@RequestMapping("/api/concerts")
@RequiredArgsConstructor
public class ConcertController {

    private final ConcertService concertService;

    @GetMapping
    public List<ConcertResponse> findAll() {
        return concertService.findAll()
                .stream()
                .map(ConcertDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ConcertResponse findById(@PathVariable UUID id) {
        return ConcertDtoMapper.toResponse(concertService.getById(id));
    }

    @PostMapping
    public ResponseEntity<ConcertResponse> create(@Valid @RequestBody CreateConcertRequest request) {
        Concert concert = ConcertDtoMapper.toModel(request);
        Concert created = concertService.addConcert(concert);

        return ResponseEntity
                .created(URI.create("/api/concerts/" + created.getId()))
                .body(ConcertDtoMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public ConcertResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateConcertRequest request
    ) {
        Concert concert = ConcertDtoMapper.toModel(request);
        concert.setId(id);
        Concert updated = concertService.updateConcert(concert);
        return ConcertDtoMapper.toResponse(updated);
    }

    @PatchMapping("/{id}/status")
    public ConcertResponse updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateConcertStatusRequest request
    ) {
        Concert updated = concertService.updateStatus(id, request.status());
        return ConcertDtoMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        concertService.deleteConcert(id);
        return ResponseEntity.noContent().build();
    }

}
