package com.dgi.gestionfiscale.dto.paymenttype;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PaymentTypeResponseDTO {
    private Integer paymentTypeNo;
    private String paymentTypeDesc;
}