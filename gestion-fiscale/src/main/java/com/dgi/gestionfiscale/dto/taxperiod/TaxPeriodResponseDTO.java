package com.dgi.gestionfiscale.dto.taxperiod;

import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxPeriodResponseDTO {
    private Integer taxPeriodNo;
    private Integer tperYear;
    private LocalDate startDate;
    private LocalDate endDate;
}