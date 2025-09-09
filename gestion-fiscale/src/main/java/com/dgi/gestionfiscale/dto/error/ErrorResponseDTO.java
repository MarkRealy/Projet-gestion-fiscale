package com.dgi.gestionfiscale.dto.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL) // N'inclut pas les champs nuls dans la réponse JSON
public class ErrorResponseDTO {
    private LocalDateTime timestamp;
    private int status;
    private String error; // Ex: "Bad Request", "Not Found", "Conflict", "Internal Server Error"
    private String message; // Message d'erreur principal et lisible par l'humain
    private String path;
    private Map<String, String> validationErrors; // Pour MethodArgumentNotValidException
    private List<String> details; // Pour d'autres types d'erreurs avec plusieurs détails

    // Constructeur pour erreurs générales
    public ErrorResponseDTO(int status, String error, String message, String path) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    // Constructeur pour erreurs de validation
    public ErrorResponseDTO(int status, String error, String message, String path, Map<String, String> validationErrors) {
        this(status, error, message, path);
        this.validationErrors = validationErrors;
    }

    // Constructeur pour erreurs avec une liste de détails
    public ErrorResponseDTO(int status, String error, String message, String path, List<String> details) {
        this(status, error, message, path);
        this.details = details;
    }
}