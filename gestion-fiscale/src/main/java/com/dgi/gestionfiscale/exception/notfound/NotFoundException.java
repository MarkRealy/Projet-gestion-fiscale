package com.dgi.gestionfiscale.exception.notfound;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND) // Code HTTP standard pour ressource non trouvée
public class NotFoundException extends RuntimeException { // Hérite de RuntimeException

    public NotFoundException(String message) {
        super(message);
    }
}