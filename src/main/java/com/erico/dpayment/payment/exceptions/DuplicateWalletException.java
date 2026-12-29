package com.erico.dpayment.payment.exceptions;

public class DuplicateWalletException extends RuntimeException {

    public DuplicateWalletException(String message) {
        super(message);
    }

    public DuplicateWalletException(String message, Throwable cause) {
        super(message, cause);
    }

}
