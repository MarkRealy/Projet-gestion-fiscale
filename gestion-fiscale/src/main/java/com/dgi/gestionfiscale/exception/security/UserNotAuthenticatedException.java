package com.dgi.gestionfiscale.exception.security;

public class UserNotAuthenticatedException extends RuntimeException {

    // Constructeur par défaut
    public UserNotAuthenticatedException() {
        super();
    }

    // Constructeur avec message
    public UserNotAuthenticatedException(String message) {
        super(message);
    }

    // Constructeur avec message et cause
    public UserNotAuthenticatedException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructeur avec cause
    public UserNotAuthenticatedException(Throwable cause) {
        super(cause);
    }

}