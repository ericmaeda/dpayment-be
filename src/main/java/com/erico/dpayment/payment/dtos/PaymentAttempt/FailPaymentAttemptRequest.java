package com.erico.dpayment.payment.dtos.PaymentAttempt;

import jakarta.validation.constraints.Size;

public record FailPaymentAttemptRequest(
        @Size(max = 500, message = "Alasan kegagalan maksimal 500 karakter")
        String failureReason
) {
}
