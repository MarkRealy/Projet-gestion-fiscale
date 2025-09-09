package com.dgi.gestionfiscale.exception.inuse;

public class TaxCalculationDataInUseException extends InUseException {
    public TaxCalculationDataInUseException(String message) {
        super(message);
    }

    public TaxCalculationDataInUseException(String message, Throwable cause) {
        super(message, cause);
    }
}