package com.dgi.gestionfiscale.exception.inuse;

public class RoleInUseException extends InUseException {
    public RoleInUseException(String message) {
        super(message);
    }

    public RoleInUseException(String message, Throwable cause) {
        super(message, cause);
    }
}