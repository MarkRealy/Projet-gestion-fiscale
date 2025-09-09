package com.dgi.gestionfiscale.dto.taxcalculation;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxCalculationDataCreateDTO {

    @NotNull(message = "Le numéro du contribuable (taxPayerNo) ne peut pas être nul.")
    private Long taxPayerNo;

    @NotNull(message = "Le numéro du type de taxe (taxTypeNo) ne peut pas être nul.")
    private Integer taxTypeNo;

    @NotNull(message = "Le numéro de la période fiscale (taxPeriodNo) ne peut pas être nul.")
    private Integer taxPeriodNo;

    private LocalDate calculationDate; 

    @DecimalMin(value = "0.0", inclusive = true, message = "Le chiffre d'affaires doit être positif ou nul.")
    private BigDecimal chiffreAffaire;

    @DecimalMin(value = "0.0", inclusive = true, message = "Les dépenses doivent être positives ou nulles.")
    private BigDecimal depenses;

    @DecimalMin(value = "0.0", inclusive = true, message = "Le bénéfice net doit être positif ou nul.")
    private BigDecimal beneficeNet;

    @DecimalMin(value = "0.0", inclusive = true, message = "Le salaire mensuel doit être positif ou nul.")
    private BigDecimal salaireMensuel;
}