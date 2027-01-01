package com.erico.dpayment.payment.controllers;

import com.erico.dpayment.payment.dtos.Debit.CreateDebitRequest;
import com.erico.dpayment.payment.dtos.Debit.DebitResponse;
import com.erico.dpayment.payment.dtos.Debit.UpdateDebitRequest;
import com.erico.dpayment.payment.mappers.DebitDtoMapper;
import com.erico.dpayment.payment.models.Debit;
import com.erico.dpayment.payment.services.DebitService.DebitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/api/debits")
@RequiredArgsConstructor
public class DebitController {

    private final DebitService debitService;

    @GetMapping
    public List<DebitResponse> findAll() {
        return debitService.findAll()
                .stream()
                .map(DebitDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public DebitResponse findById(@PathVariable UUID id) {
        return DebitDtoMapper.toResponse(debitService.getById(id));
    }

    @GetMapping("/payment/{paymentId}")
    public DebitResponse findByPaymentId(@PathVariable UUID paymentId) {
        return DebitDtoMapper.toResponse(debitService.getByPaymentId(paymentId));
    }

    @PostMapping
    public ResponseEntity<DebitResponse> create(@Valid @RequestBody CreateDebitRequest request) {
        Debit debit = DebitDtoMapper.toModel(request);
        Debit created = debitService.createDebit(debit);

        return ResponseEntity
                .created(URI.create("/api/debits/" + created.getId()))
                .body(DebitDtoMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public DebitResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateDebitRequest request
    ) {
        Debit debit = DebitDtoMapper.toModel(request);
        debit.setId(id);
        Debit updated = debitService.updateDebit(debit);
        return DebitDtoMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        debitService.deleteDebit(id);
        return ResponseEntity.noContent().build();
    }

}
