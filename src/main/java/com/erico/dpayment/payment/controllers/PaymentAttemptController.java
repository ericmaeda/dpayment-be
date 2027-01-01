package com.erico.dpayment.payment.controllers;

import com.erico.dpayment.payment.dtos.PaymentAttempt.CreatePaymentAttemptRequest;
import com.erico.dpayment.payment.dtos.PaymentAttempt.FailPaymentAttemptRequest;
import com.erico.dpayment.payment.dtos.PaymentAttempt.PaymentAttemptResponse;
import com.erico.dpayment.payment.dtos.PaymentAttempt.UpdatePaymentAttemptRequest;
import com.erico.dpayment.payment.exceptions.PaymentAttemptNotFoundException;
import com.erico.dpayment.payment.mappers.PaymentAttemptDtoMapper;
import com.erico.dpayment.payment.models.PaymentAttempt;
import com.erico.dpayment.payment.services.PaymentAttemptService.PaymentAttemptService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payment-attempts")
@RequiredArgsConstructor
public class PaymentAttemptController {

    private final PaymentAttemptService paymentAttemptService;

    @GetMapping
    public List<PaymentAttemptResponse> findAll() {
        return paymentAttemptService.findAll()
                .stream()
                .map(PaymentAttemptDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public PaymentAttemptResponse findById(@PathVariable UUID id) {
        return PaymentAttemptDtoMapper.toResponse(paymentAttemptService.getById(id));
    }

    @GetMapping("/wallet/{walletId}")
    public List<PaymentAttemptResponse> findByWalletId(@PathVariable UUID walletId) {
        return paymentAttemptService.findByWalletId(walletId)
                .stream()
                .map(PaymentAttemptDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/order/{orderId}")
    public List<PaymentAttemptResponse> findByOrderId(@PathVariable UUID orderId) {
        return paymentAttemptService.findByOrderId(orderId)
                .stream()
                .map(PaymentAttemptDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/order/{orderId}/successful")
    public PaymentAttemptResponse findSuccessfulByOrderId(@PathVariable UUID orderId) {
        return paymentAttemptService.findSuccessfulByOrderId(orderId)
                .map(PaymentAttemptDtoMapper::toResponse)
                .orElseThrow(() -> new PaymentAttemptNotFoundException(
                        "Belum ada payment attempt SUCCESS untuk order " + orderId
                ));
    }

    @GetMapping("/wallet/{walletId}/idempotency")
    public PaymentAttemptResponse findByIdempotencyKey(
            @PathVariable UUID walletId,
            @RequestParam String key
    ) {
        return paymentAttemptService.findByIdempotencyKey(walletId, key)
                .map(PaymentAttemptDtoMapper::toResponse)
                .orElseThrow(() -> new PaymentAttemptNotFoundException(
                        "Payment attempt dengan idempotency key tersebut tidak ditemukan"
                ));
    }

    @PostMapping
    public ResponseEntity<PaymentAttemptResponse> create(
            @Valid @RequestBody CreatePaymentAttemptRequest request
    ) {
        PaymentAttempt attempt = PaymentAttemptDtoMapper.toModel(request);
        PaymentAttempt created = paymentAttemptService.createPaymentAttempt(attempt);

        return ResponseEntity
                .created(URI.create("/api/payment-attempts/" + created.getId()))
                .body(PaymentAttemptDtoMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public PaymentAttemptResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePaymentAttemptRequest request
    ) {
        PaymentAttempt attempt = PaymentAttemptDtoMapper.toModel(request);
        attempt.setId(id);
        return PaymentAttemptDtoMapper.toResponse(
                paymentAttemptService.updatePaymentAttempt(attempt)
        );
    }

    @PatchMapping("/{id}/succeed")
    public PaymentAttemptResponse markAsSucceeded(@PathVariable UUID id) {
        return PaymentAttemptDtoMapper.toResponse(paymentAttemptService.markAsSucceeded(id));
    }

    @PatchMapping("/{id}/fail")
    public PaymentAttemptResponse markAsFailed(
            @PathVariable UUID id,
            @Valid @RequestBody FailPaymentAttemptRequest request
    ) {
        return PaymentAttemptDtoMapper.toResponse(
                paymentAttemptService.markAsFailed(id, request.failureReason())
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        paymentAttemptService.deletePaymentAttempt(id);
        return ResponseEntity.noContent().build();
    }

}
