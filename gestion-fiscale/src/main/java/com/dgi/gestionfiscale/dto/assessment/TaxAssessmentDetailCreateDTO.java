package com.dgi.gestionfiscale.dto.assessment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class TaxAssessmentDetailCreateDTO {
    @NotNull(message = "L'ID du type de taxe (taxTypeId) ne peut pas être nul.")
    private Integer taxTypeId;

    @NotNull(message = "L'ID du résultat de calcul (taxCalculationResultId) ne peut pas être nul.")
    private Integer taxCalculationResultId;
}