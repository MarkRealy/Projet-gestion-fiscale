package com.dgi.gestionfiscale.dto.taxpayer;

import com.dgi.gestionfiscale.model.enums.EntityType;
import com.dgi.gestionfiscale.model.enums.RegimeFiscal;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxPayerResponseDTO {
    private Long taxPayerNo;
    private String nif;
    private String name;
    private LocalDate registrationDate;
    private EntityType entityType;
    private boolean estSalarie;
    private RegimeFiscal regimeFiscal;
    private BigDecimal caAnneePrecedente;
}