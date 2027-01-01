package com.erico.dpayment.payment.exceptions;

public class InsufficientQuotaException extends RuntimeException {

    public InsufficientQuotaException(String message) {
        super(message);
    }

}
