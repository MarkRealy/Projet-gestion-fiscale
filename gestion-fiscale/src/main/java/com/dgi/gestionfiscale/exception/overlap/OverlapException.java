package com.dgi.gestionfiscale.exception.overlap;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT) // Indique une tentative de créer une ressource qui existe déjà
public class OverlapException extends RuntimeException { // Doit hériter de RuntimeException

    public OverlapException(String message) {
        super(message);
    }
}