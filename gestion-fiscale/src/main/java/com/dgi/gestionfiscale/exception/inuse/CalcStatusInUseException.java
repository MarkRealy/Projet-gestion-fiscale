package com.dgi.gestionfiscale.exception.inuse;

public class CalcStatusInUseException extends InUseException {
    public CalcStatusInUseException(String message) {
        super(message);
    }

    public CalcStatusInUseException(String message, Throwable cause) {
        super(message, cause);
    }
}