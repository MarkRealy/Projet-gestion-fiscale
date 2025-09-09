package com.dgi.gestionfiscale.dto.taxperiod;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min; // Pour l'année
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxPeriodCreateDTO {

    @NotNull(message = "L'année de la période fiscale ne peut pas être nulle.")
    @Min(value = 1900, message = "L'année doit être valide (ex: >= 1900).")
    private Integer tperYear;

    @NotNull(message = "La date de début ne peut pas être nulle.")
    private LocalDate startDate;

    @NotNull(message = "La date de fin ne peut pas être nulle.")
    private LocalDate endDate;
}