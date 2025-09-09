package com.dgi.gestionfiscale.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordDTO {

    @NotBlank(message = "L'ancien mot de passe est obligatoire.")
    private String oldPassword;

    @NotBlank(message = "Le nouveau mot de passe est obligatoire.")
    @Size(min = 8, message = "Le nouveau mot de passe doit contenir au moins 8 caractères.")
    private String newPassword;

    @NotBlank(message = "La confirmation du nouveau mot de passe est obligatoire.")
    private String confirmNewPassword; // Pour la validation côté client/service
}