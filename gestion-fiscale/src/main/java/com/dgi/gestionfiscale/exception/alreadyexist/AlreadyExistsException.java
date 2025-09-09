package com.dgi.gestionfiscale.exception.alreadyexist;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT) // Indique une tentative de créer une ressource qui existe déjà
public class AlreadyExistsException extends RuntimeException { // Doit hériter de RuntimeException

    public AlreadyExistsException(String message) {
        super(message);
    }
}