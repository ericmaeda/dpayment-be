package com.erico.dpayment.payment.services.PaymentAttemptService;

import com.erico.dpayment.payment.models.PaymentAttempt;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentAttemptService {

    List<PaymentAttempt> findAll();

    List<PaymentAttempt> findByWalletId(UUID walletId);

    List<PaymentAttempt> findByOrderId(UUID orderId);

    Optional<PaymentAttempt> findById(UUID id);

    PaymentAttempt getById(UUID id);

    Optional<PaymentAttempt> findByIdempotencyKey(UUID walletId, String idempotencyKey);

    Optional<PaymentAttempt> findSuccessfulByOrderId(UUID orderId);

    PaymentAttempt createPaymentAttempt(PaymentAttempt paymentAttempt);

    PaymentAttempt updatePaymentAttempt(PaymentAttempt paymentAttempt);

    PaymentAttempt markAsSucceeded(UUID id);

    PaymentAttempt markAsFailed(UUID id, String failureReason);

    void deletePaymentAttempt(UUID id);

}
