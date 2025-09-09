package com.dgi.gestionfiscale.dto.taxrulechange;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxRuleChangeUpdateDTO {

    private Integer taxTypeId; // Si modifiable, le service doit gérer

    @Size(max = 50, message = "Le nom de la règle ne doit pas dépasser 50 caractères.")
    private String ruleName; // Si modifiable, le service doit gérer

    @DecimalMin(value = "0.0", inclusive = true, message = "La valeur de la règle doit être positive ou nulle.")
    private BigDecimal ruleValue;

    private LocalDate effectiveDate; // Si modifiable, le service doit gérer

    private LocalDate endDate; // Peut être explicitement mis à null
}