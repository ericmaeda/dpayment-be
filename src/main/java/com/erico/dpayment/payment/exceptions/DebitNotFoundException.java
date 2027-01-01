package com.erico.dpayment.payment.exceptions;

public class DebitNotFoundException extends RuntimeException {

    public DebitNotFoundException(String message) {
        super(message);
    }

}
