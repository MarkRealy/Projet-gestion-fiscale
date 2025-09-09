package com.dgi.gestionfiscale.exception.inuse;

public class PaymentTypeInUseException extends InUseException {
    public PaymentTypeInUseException(String message) {
        super(message);
    }

    public PaymentTypeInUseException(String message, Throwable cause) {
        super(message, cause);
    }
}