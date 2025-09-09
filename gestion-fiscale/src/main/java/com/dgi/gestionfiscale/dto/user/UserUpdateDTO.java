package com.dgi.gestionfiscale.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Optional;

@Data
@NoArgsConstructor
public class UserUpdateDTO {
    // Validation s'applique si le champ est fourni

    @Size(max = 50, message = "Le nom d'utilisateur ne doit pas dépasser 50 caractères.")
    private String username;

    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères.")
    private String password; // Nouveau mot de passe en clair Optionnel, si fourni, sera mis à jour

    private Integer roleId;

    @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères.")
    private String firstName;

    @Size(max = 100, message = "Le nom de famille ne doit pas dépasser 100 caractères.")
    private String lastName;

    @Email(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$", message = "Le format de l'email est invalide.")
    @Size(max = 100, message = "L'email ne peut pas dépasser 100 caractères.")
    private String email;

    private Optional<Boolean> enabled = Optional.empty();
    private Optional<Boolean> accountExpired = Optional.empty();
    private Optional<Boolean> accountLocked = Optional.empty();
    private Optional<Boolean> credentialsExpired = Optional.empty();
}