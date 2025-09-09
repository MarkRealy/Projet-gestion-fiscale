package com.dgi.gestionfiscale.dto.taxpayer;

import com.dgi.gestionfiscale.model.enums.EntityType;
import com.dgi.gestionfiscale.model.enums.RegimeFiscal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern; // Pour NIF si format spécifique
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxPayerCreateDTO {

    @NotNull(message = "Le numéro du contribuable (taxPayerNo) ne peut pas être nul.")
    private Long taxPayerNo; // ID fourni par le client

    @NotBlank(message = "Le NIF ne peut pas être vide.")
    @Size(max = 20, message = "Le NIF ne doit pas dépasser 20 caractères.")
    private String nif;

    @NotBlank(message = "Le nom du contribuable ne peut pas être vide.")
    @Size(max = 255, message = "Le nom ne doit pas dépasser 255 caractères.")
    private String name;

    @NotNull(message = "La date d'enregistrement ne peut pas être nulle.")
    @PastOrPresent(message = "La date d'enregistrement ne peut pas être dans le futur.")
    private LocalDate registrationDate;

    @NotNull(message = "Le type d'entité ne peut pas être nul.")
    private EntityType entityType = EntityType.COMPANY; // Valeur par défaut si souhaité

    @NotNull(message = "Le statut 'est salarié' ne peut pas être nul.")
    private Boolean estSalarie = false; // Valeur par défaut

    private RegimeFiscal regimeFiscal; // Peut être nul

    private BigDecimal caAnneePrecedente; // Peut être nul
}