package com.dgi.gestionfiscale.dto.assessment;

import lombok.Data;
import lombok.NoArgsConstructor;

import com.dgi.gestionfiscale.dto.taxtype.TaxTypeResponseDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationResultResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class TaxAssessmentDetailResponseDTO {
    private Long assessmentDetailId;
    private TaxTypeResponseDTO taxType;
    private TaxCalculationResultResponseDTO taxCalculationResult;
    private BigDecimal calculatedAmount;
    private BigDecimal taxableBase;
    private BigDecimal appliedRate;
    private String calculationDetailsJson;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
}