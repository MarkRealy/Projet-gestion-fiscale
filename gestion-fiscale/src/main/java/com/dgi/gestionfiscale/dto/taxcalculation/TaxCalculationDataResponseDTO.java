package com.dgi.gestionfiscale.dto.taxcalculation;

import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerResponseDTO;
import com.dgi.gestionfiscale.dto.taxtype.TaxTypeResponseDTO;
import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodResponseDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxCalculationDataResponseDTO {
    private Integer calculationId;
    private TaxPayerResponseDTO taxPayer;
    private TaxTypeResponseDTO taxType;
    private TaxPeriodResponseDTO taxPeriod;
    private LocalDate calculationDate;
    private BigDecimal chiffreAffaire;
    private BigDecimal depenses;
    private BigDecimal beneficeNet;
    private BigDecimal salaireMensuel;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
}