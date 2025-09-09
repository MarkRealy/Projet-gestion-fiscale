package com.dgi.gestionfiscale.dto.taxtype;

import com.dgi.gestionfiscale.model.enums.PaymentScheduleType; // Importer l'enum
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxTypeCreateDTO {

    @NotBlank(message = "La description du type d'impôt ne peut pas être vide.")
    @Size(max = 100, message = "La description ne doit pas dépasser 100 caractères.")
    private String taxTypeDesc;

    @Min(value = 0, message = "Le nombre de jours pour l'échéance de paiement ne peut être négatif.")
    private Integer paymentDeadlineDays; // Peut être null si non applicable

    @NotNull(message = "Le type de calendrier de paiement ne peut pas être null.")
    private PaymentScheduleType paymentScheduleType; // Utiliser l'enum directement

    @Min(value = 1, message = "Le mois de l'échéance fixe doit être entre 1 et 12.")
    @Max(value = 12, message = "Le mois de l'échéance fixe doit être entre 1 et 12.")
    private Integer fixedDeadlineMonth; // Peut être null

    @Min(value = 1, message = "Le jour de début de l'échéance fixe doit être entre 1 et 31.")
    @Max(value = 31, message = "Le jour de début de l'échéance fixe doit être entre 1 et 31.")
    private Integer fixedDeadlineDayStart; // Peut être null

    @Min(value = 1, message = "Le jour de fin de l'échéance fixe doit être entre 1 et 31.")
    @Max(value = 31, message = "Le jour de fin de l'échéance fixe doit être entre 1 et 31.")
    private Integer fixedDeadlineDayEnd; // Peut être null
}