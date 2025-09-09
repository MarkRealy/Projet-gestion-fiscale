package com.dgi.gestionfiscale.dto.assessment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PaymentCreateDTO {

    // IDs des entités liées
    @NotNull(message = "L'ID de l'avis fiscal (assessmentId) ne peut pas être nul.")
    private Long assessmentId;

    @NotNull(message = "L'ID du type de paiement (paymentTypeId) ne peut pas être nul.")
    private Integer paymentTypeId;

    @NotNull(message = "Le numéro du contribuable (taxPayerNo) ne peut pas être nul.")
    private Long taxPayerNo;

    // L'utilisateur enregistrant le paiement peut être le système ou un admin.
    // Si c'est toujours l'utilisateur connecté, l'ID n'est pas dans le DTO mais récupéré dans le service.
    // Si l'admin peut enregistrer pour le compte d'autres, l'ID peut être inclus.
    // Supposons ici qu'on enregistre l'utilisateur qui a effectué l'opération (l'utilisateur connecté).
    // Si l'admin enregistre pour un contribuable, l'utilisateur ici est l'admin.
    // Ne mettons pas userId dans le DTO Create pour l'instant, récupérons-le dans le service.
    // @NotNull(message = "L'ID de l'utilisateur ne peut pas être nul.")
    // private Integer userId;

    // Champs spécifiques au paiement
    @NotNull(message = "La date du paiement (paymentDate) ne peut pas être nulle.")
    private LocalDate paymentDate;

    @NotNull(message = "Le montant payé (amountPaid) ne peut pas être nul.")
    @DecimalMin(value = "0.01", inclusive = true, message = "Le montant payé doit être supérieur à zéro.") // Un paiement doit avoir un montant > 0
    private BigDecimal amountPaid;

    private String referenceNo; // Peut être nul

    private String notes; // Peut être nul
}