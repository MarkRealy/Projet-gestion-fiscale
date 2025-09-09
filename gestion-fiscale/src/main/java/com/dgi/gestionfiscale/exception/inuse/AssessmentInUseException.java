package com.dgi.gestionfiscale.exception.inuse;

public class AssessmentInUseException extends InUseException {
    public AssessmentInUseException(String message) {
        super(message);
    }

    public AssessmentInUseException(String message, Throwable cause) {
        super(message, cause);
    }
}