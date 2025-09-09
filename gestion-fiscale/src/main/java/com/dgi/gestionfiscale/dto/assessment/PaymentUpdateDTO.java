package com.dgi.gestionfiscale.dto.assessment;

import jakarta.validation.constraints.DecimalMin;
// import jakarta.validation.constraints.NotNull; // Utilisez si le champ est obligatoire à chaque MAJ
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional; // Pour les champs nullable pouvant être nullifiés
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PaymentUpdateDTO {

    // assessmentId n'est généralement pas modifiable pour un paiement enregistré.
    // paymentDate et amountPaid pourraient être mis à jour en cas de correction, mais ont des implications fortes sur l'Assessment.
    // Souvent, ces champs sont immutables une fois le paiement enregistré.
    // Les champs les plus probables à mettre à jour sont les métadonnées.

    // Supposons que seuls referenceNo et notes soient facilement modifiables via ce DTO.
    private String referenceNo; // Nullable
    private String notes; // Nullable

    // Si on permet de corriger amountPaid ou paymentDate (logique complexe en service)
    // @DecimalMin(value = "0.01", inclusive = true, message = "Le montant payé doit être supérieur à zéro.")
    // private BigDecimal amountPaid;
    // private LocalDate paymentDate;

    // Si on permet de changer le type de paiement ou l'utilisateur (moins courant via MAJ générique)
    // private Integer paymentTypeId;
    // private Integer userId; // Si géré explicitement

    // Si on permet la nullification explicite de referenceNo ou notes
    // private Optional<String> referenceNo = Optional.empty();
    // private Optional<String> notes = Optional.empty();
}