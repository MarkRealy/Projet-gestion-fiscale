package com.dgi.gestionfiscale.dto.assessment;

import lombok.Data;
import lombok.NoArgsConstructor;
import com.dgi.gestionfiscale.model.enums.PaymentStatus;
import com.dgi.gestionfiscale.model.enums.DeclarationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
public class AssessmentUpdateDTO {
    private BigDecimal totalAmountToPay;
    private LocalDate paymentDueDate;
    private LocalDate assessmentDate;
    private DeclarationStatus declarationStatus;
    private PaymentStatus paymentStatus;
    private LocalDate paymentDate;
}