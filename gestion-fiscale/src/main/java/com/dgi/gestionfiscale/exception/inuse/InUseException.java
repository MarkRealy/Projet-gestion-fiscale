package com.dgi.gestionfiscale.exception.inuse;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST) // Ou HttpStatus.CONFLICT selon votre sémantique
public class InUseException extends RuntimeException { // Doit hériter de RuntimeException

    public InUseException(String message) {
        super(message);
    }

    public InUseException(String message, Throwable cause) {
        super(message, cause);
    }
}