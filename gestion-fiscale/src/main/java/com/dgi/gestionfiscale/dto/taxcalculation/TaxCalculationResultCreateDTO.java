package com.dgi.gestionfiscale.dto.taxcalculation;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxCalculationResultCreateDTO {

    @NotNull(message = "L'ID des données de calcul (taxCalculationDataId) ne peut pas être nul.")
    private Integer taxCalculationDataId;

    @NotNull(message = "Le numéro du contribuable (taxPayerNo) ne peut pas être nul.")
    private Long taxPayerNo;

    // taxableBase peut être calculé ou fourni. Si fourni :
    @NotNull(message = "La base imposable (taxableBase) ne peut pas être nulle.")
    @DecimalMin(value = "0.0", inclusive = true, message = "La base imposable doit être positive ou nulle.")
    private BigDecimal taxableBase;

    // appliedRate peut être déterminé par la logique métier ou fourni.
    @DecimalMin(value = "0.0", inclusive = true, message = "Le taux appliqué doit être positif ou nul.")
    private BigDecimal appliedRate; // Ex: 0.15 pour 15%

    // appliedRateRuleId est optionnel, une règle n'est pas toujours directement liée ou peut être déterminée
    private Integer appliedRateRuleId;

    @NotNull(message = "Le montant de la taxe calculée ne peut pas être nul.")
    @DecimalMin(value = "0.0", inclusive = true, message = "Le montant de la taxe calculée doit être positif ou nul.")
    private BigDecimal calculatedTaxAmount;

    // adjustments est initialisé à ZERO dans l'entité, peut être optionnel ici ou @NotNull si toujours requis.
    @NotNull(message = "Les ajustements ne peuvent pas être nuls (mettre 0 si aucun).")
    @DecimalMin(value = "0.0", inclusive = true, message = "Les ajustements doivent être positifs ou nuls.")
    private BigDecimal adjustments = BigDecimal.ZERO;

    @NotNull(message = "Le montant final de la taxe ne peut pas être nul.")
    @DecimalMin(value = "0.0", inclusive = true, message = "Le montant final de la taxe doit être positif ou nul.")
    private BigDecimal finalTaxAmount;

    @Size(max = 65535, message = "Les détails du calcul sont trop longs.") // Limite pour TEXT MySQL/MariaDB
    private String calculationDetails;

    @NotNull(message = "L'ID du statut de calcul (calcStatusId) ne peut pas être nul.")
    private Integer calcStatusId;
}