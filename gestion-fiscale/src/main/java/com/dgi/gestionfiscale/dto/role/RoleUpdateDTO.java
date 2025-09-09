package com.dgi.gestionfiscale.dto.role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RoleUpdateDTO {

    @NotBlank(message = "Le nom du rôle est obligatoire.")
    @Size(min = 3, max = 50, message = "Le nom du rôle doit contenir entre 3 et 50 caractères.")
    private String roleName;
}