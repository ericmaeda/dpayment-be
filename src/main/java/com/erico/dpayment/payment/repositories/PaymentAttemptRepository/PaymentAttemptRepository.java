package com.erico.dpayment.payment.repositories.PaymentAttemptRepository;

import com.erico.dpayment.payment.models.PaymentAttempt;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentAttemptRepository {

    List<PaymentAttempt> findAll();

    List<PaymentAttempt> findByWalletId(UUID id);

    List<PaymentAttempt> findByOrderId(UUID id);

    PaymentAttempt findById(UUID id);

    Optional<PaymentAttempt> findByWalletIdAndIdempotencyKey(UUID walletId, String idempotencyKey);

    Optional<PaymentAttempt> findSuccessfulByOrderId(UUID orderId);

    PaymentAttempt createPaymentAttempt(PaymentAttempt paymentAttempt);

    PaymentAttempt updatePaymentAttempt(PaymentAttempt paymentAttempt);

    void deletePaymentAttempt(UUID id);

}
