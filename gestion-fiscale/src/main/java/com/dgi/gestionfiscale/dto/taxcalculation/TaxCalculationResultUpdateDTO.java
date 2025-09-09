package com.dgi.gestionfiscale.dto.taxcalculation;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Optional;

@Data
@NoArgsConstructor
public class TaxCalculationResultUpdateDTO {

    @DecimalMin(value = "0.0", inclusive = true, message = "La base imposable doit être positive ou nulle.")
    private BigDecimal taxableBase;

    @DecimalMin(value = "0.0", inclusive = true, message = "Le taux appliqué doit être positif ou nul.")
    private BigDecimal appliedRate;

    private Optional<Integer> appliedRateRuleId = Optional.empty();

    @DecimalMin(value = "0.0", inclusive = true, message = "Le montant de la taxe calculée doit être positif ou nul.")
    private BigDecimal calculatedTaxAmount;

    @DecimalMin(value = "0.0", inclusive = true, message = "Les ajustements doivent être positifs ou nuls.")
    private BigDecimal adjustments;

    @DecimalMin(value = "0.0", inclusive = true, message = "Le montant final de la taxe doit être positif ou nul.")
    private BigDecimal finalTaxAmount;

    @Size(max = 65535, message = "Les détails du calcul sont trop longs.")
    private String calculationDetails;

    private Integer calcStatusId;
}