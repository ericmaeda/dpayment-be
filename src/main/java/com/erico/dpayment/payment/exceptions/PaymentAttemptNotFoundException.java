package com.erico.dpayment.payment.exceptions;

public class PaymentAttemptNotFoundException extends RuntimeException {

    public PaymentAttemptNotFoundException(String message) {
        super(message);
    }

}
