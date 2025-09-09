package com.dgi.gestionfiscale.dto.taxrulechange;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxRuleChangeCreateDTO {

    @NotNull(message = "L'ID du type de taxe (taxTypeId) ne peut pas être nul.")
    private Integer taxTypeId;

    @NotBlank(message = "Le nom de la règle (ruleName) ne peut pas être vide.")
    @Size(max = 50, message = "Le nom de la règle ne doit pas dépasser 50 caractères.")
    private String ruleName;

    @NotNull(message = "La valeur de la règle (ruleValue) ne peut pas être nulle.")
    @DecimalMin(value = "0.0", inclusive = true, message = "La valeur de la règle doit être positive ou nulle.")
    private BigDecimal ruleValue;

    @NotNull(message = "La date d'effet (effectiveDate) ne peut pas être nulle.")
    private LocalDate effectiveDate;

    private LocalDate endDate; // Optionnelle, peut être nulle
}