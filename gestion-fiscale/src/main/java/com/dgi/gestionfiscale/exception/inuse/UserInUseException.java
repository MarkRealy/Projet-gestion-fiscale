package com.dgi.gestionfiscale.exception.inuse;

public class UserInUseException extends InUseException {
    public UserInUseException(String message) {
        super(message);
    }

    public UserInUseException(String message, Throwable cause) {
        super(message, cause);
    }
}