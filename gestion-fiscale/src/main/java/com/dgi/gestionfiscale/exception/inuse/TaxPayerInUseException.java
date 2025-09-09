package com.dgi.gestionfiscale.exception.inuse;

public class TaxPayerInUseException extends InUseException {
    public TaxPayerInUseException(String message) {
        super(message);
    }

    public TaxPayerInUseException(String message, Throwable cause) {
        super(message, cause);
    }
}