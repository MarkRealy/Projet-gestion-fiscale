package com.dgi.gestionfiscale.dto.calcstatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CalcStatusUpdateDTO {

    @NotBlank(message = "La description du statut de calcul ne peut pas être vide.")
    @Size(max = 50, message = "La description ne doit pas dépasser 50 caractères.")
    private String calcStatusDesc;
}