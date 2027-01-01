package com.erico.dpayment.payment.exceptions;

public class DuplicateDebitException extends RuntimeException {

    public DuplicateDebitException(String message) {
        super(message);
    }

    public DuplicateDebitException(String message, Throwable cause) {
        super(message, cause);
    }

}
