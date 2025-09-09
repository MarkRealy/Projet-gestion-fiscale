package com.dgi.gestionfiscale.dto.taxpayer;

import com.dgi.gestionfiscale.model.enums.EntityType;
import com.dgi.gestionfiscale.model.enums.RegimeFiscal;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxPayerUpdateDTO {

    @Size(max = 255, message = "Le nom ne doit pas dépasser 255 caractères.")
    private String name; // Optionnel

    private EntityType entityType; // Optionnel

    private Boolean estSalarie; // Optionnel

    private RegimeFiscal regimeFiscal; // Optionnel

    private BigDecimal caAnneePrecedente; // Optionnel
}