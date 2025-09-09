package com.dgi.gestionfiscale.dto.taxcalculation;

import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxCalculationDataUpdateDTO {

    private LocalDate calculationDate;

    @DecimalMin(value = "0.0", inclusive = true, message = "Le chiffre d'affaires doit être positif ou nul.")
    private BigDecimal chiffreAffaire;

    @DecimalMin(value = "0.0", inclusive = true, message = "Les dépenses doivent être positives ou nulles.")
    private BigDecimal depenses;
}