package com.dgi.gestionfiscale.exception.inuse;

public class TaxTypeInUseException extends InUseException {
    public TaxTypeInUseException(String message) {
        super(message);
    }

    public TaxTypeInUseException(String message, Throwable cause) {
        super(message, cause);
    }
}