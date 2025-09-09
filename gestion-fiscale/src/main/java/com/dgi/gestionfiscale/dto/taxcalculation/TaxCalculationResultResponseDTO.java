package com.dgi.gestionfiscale.dto.taxcalculation;

import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationDataResponseDTO;
import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeResponseDTO;
import com.dgi.gestionfiscale.dto.calcstatus.CalcStatusResponseDTO;
import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerResponseDTO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxCalculationResultResponseDTO {
    private Integer resultId;
    private TaxCalculationDataResponseDTO taxCalculationData;
    private TaxPayerResponseDTO taxPayer;
    private LocalDateTime calculationDatetime;
    private BigDecimal taxableBase;
    private BigDecimal appliedRate;
    private TaxRuleChangeResponseDTO appliedRateRule; // Peut être null
    private BigDecimal calculatedTaxAmount;
    private BigDecimal adjustments;
    private BigDecimal finalTaxAmount;
    private String calculationDetails;
    private CalcStatusResponseDTO calcStatus;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
}