package com.erico.dpayment.payment.exceptions;

public class InactiveUserException extends RuntimeException {

    public InactiveUserException(String message) {
        super(message);
    }

}
