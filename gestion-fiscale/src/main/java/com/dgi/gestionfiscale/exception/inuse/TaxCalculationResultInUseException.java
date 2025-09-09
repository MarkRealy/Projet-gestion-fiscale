package com.dgi.gestionfiscale.exception.inuse;

public class TaxCalculationResultInUseException extends InUseException {
    public TaxCalculationResultInUseException(String message) {
        super(message);
    }

    public TaxCalculationResultInUseException(String message, Throwable cause) {
        super(message, cause);
    }
}