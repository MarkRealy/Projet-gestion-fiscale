package com.dgi.gestionfiscale.dto.paymenttype;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PaymentTypeCreateDTO {

    @NotBlank(message = "La description du type de paiement ne peut pas être vide.")
    @Size(max = 100, message = "La description du type de paiement ne doit pas dépasser 100 caractères.")
    private String paymentTypeDesc;
}