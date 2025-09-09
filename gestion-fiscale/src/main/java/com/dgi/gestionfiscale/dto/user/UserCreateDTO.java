package com.dgi.gestionfiscale.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserCreateDTO {

    @NotBlank(message = "Le nom d'utilisateur est obligatoire.")
    @Size(max = 50, message = "Le nom d'utilisateur ne doit pas dépasser 50 caractères.")
    private String username;

    @NotBlank(message = "Le mot de passe est obligatoire.")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères.")
    private String password; // Mot de passe en clair

    @NotNull(message = "L'ID du rôle est obligatoire.")
    private Integer roleId;

    @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères.")
    private String firstName;

    @Size(max = 100, message = "Le nom de famille ne doit pas dépasser 100 caractères.")
    private String lastName;

    @Email(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$", message = "Le format de l'email est invalide.")
    @NotBlank(message = "L'email est obligatoire.")
    @Size(max = 100, message = "L'email ne peut pas dépasser 100 caractères.")
    private String email;
}