package com.dgi.gestionfiscale.exception.inuse;

public class PaymentInUseException extends InUseException {
    public PaymentInUseException(String message) {
        super(message);
    }

    public PaymentInUseException(String message, Throwable cause) {
        super(message, cause);
    }
}