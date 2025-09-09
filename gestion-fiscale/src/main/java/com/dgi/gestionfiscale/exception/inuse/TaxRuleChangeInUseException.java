package com.dgi.gestionfiscale.exception.inuse;

public class TaxRuleChangeInUseException extends InUseException {
    public TaxRuleChangeInUseException(String message) {
        super(message);
    }

    public TaxRuleChangeInUseException(String message, Throwable cause) {
        super(message, cause);
    }
}