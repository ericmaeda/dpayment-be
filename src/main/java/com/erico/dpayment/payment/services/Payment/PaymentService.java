package com.erico.dpayment.payment.services.Payment;

import com.erico.dpayment.payment.dtos.Payment.PaymentResponse;

import java.util.UUID;

public interface PaymentService {

    PaymentResponse payOrder(UUID orderId, String idempotenceKey);

}
