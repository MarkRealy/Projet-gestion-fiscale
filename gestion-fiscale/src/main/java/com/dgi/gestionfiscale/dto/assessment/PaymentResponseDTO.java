package com.dgi.gestionfiscale.dto.assessment;

import com.dgi.gestionfiscale.dto.assessment.AssessmentResponseDTO;
import com.dgi.gestionfiscale.dto.paymenttype.PaymentTypeResponseDTO;
import com.dgi.gestionfiscale.dto.user.UserResponseDTO;
import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerResponseDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PaymentResponseDTO {
    private Integer PaymentId;
    private AssessmentResponseDTO assessment;
    private TaxPayerResponseDTO taxPayer;
    private LocalDate paymentDate;
    private BigDecimal amountPaid;
    private PaymentTypeResponseDTO paymentType;
    private String referenceNo;
    private String notes;
    private UserResponseDTO user;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
}