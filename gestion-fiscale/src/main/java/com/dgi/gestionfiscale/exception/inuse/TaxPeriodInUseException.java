package com.dgi.gestionfiscale.exception.inuse;

public class TaxPeriodInUseException extends InUseException {
    public TaxPeriodInUseException(String message) {
        super(message);
    }

    public TaxPeriodInUseException(String message, Throwable cause) {
        super(message, cause);
    }
}