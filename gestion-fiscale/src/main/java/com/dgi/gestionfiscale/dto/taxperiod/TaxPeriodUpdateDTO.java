package com.dgi.gestionfiscale.dto.taxperiod;

import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxPeriodUpdateDTO {

    @Min(value = 1900, message = "L'année doit être valide (ex: >= 1900).")
    private Integer tperYear;

    private LocalDate startDate;

    private LocalDate endDate;
}