package com.dgi.gestionfiscale.dto.taxrulechange;

import com.dgi.gestionfiscale.dto.taxtype.TaxTypeResponseDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxRuleChangeResponseDTO {
    private Integer ruleId;
    private TaxTypeResponseDTO taxType;
    private String ruleName;
    private BigDecimal ruleValue;
    private LocalDate effectiveDate;
    private LocalDate endDate;
}