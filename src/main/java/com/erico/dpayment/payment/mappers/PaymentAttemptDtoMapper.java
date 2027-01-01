package com.erico.dpayment.payment.mappers;

import com.erico.dpayment.payment.dtos.PaymentAttempt.CreatePaymentAttemptRequest;
import com.erico.dpayment.payment.dtos.PaymentAttempt.PaymentAttemptResponse;
import com.erico.dpayment.payment.dtos.PaymentAttempt.UpdatePaymentAttemptRequest;
import com.erico.dpayment.payment.models.PaymentAttempt;

public final class PaymentAttemptDtoMapper {

    private PaymentAttemptDtoMapper() {
    }

    public static PaymentAttemptResponse toResponse(PaymentAttempt attempt) {
        return new PaymentAttemptResponse(
                attempt.getId(),
                attempt.getWalletId(),
                attempt.getOrderId(),
                attempt.getAmount(),
                attempt.getIdempotencyKey(),
                attempt.getPaymentStatus(),
                attempt.getFailureReason(),
                attempt.getCreatedAt(),
                attempt.getUpdatedAt()
        );
    }

    public static PaymentAttempt toModel(CreatePaymentAttemptRequest request) {
        return PaymentAttempt.builder()
                .walletId(request.walletId())
                .orderId(request.orderId())
                .amount(request.amount())
                .idempotencyKey(request.idempotencyKey())
                .build();
    }

    public static PaymentAttempt toModel(UpdatePaymentAttemptRequest request) {
        return PaymentAttempt.builder()
                .walletId(request.walletId())
                .orderId(request.orderId())
                .amount(request.amount())
                .idempotencyKey(request.idempotencyKey())
                .build();
    }

}
