package com.dgi.gestionfiscale.dto.assessment;

import lombok.Data;
import lombok.NoArgsConstructor;
import com.dgi.gestionfiscale.model.enums.PaymentStatus;
import com.dgi.gestionfiscale.model.enums.DeclarationStatus;
import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerResponseDTO;
import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
public class AssessmentResponseDTO {
    private Long assessNo;
    private TaxPayerResponseDTO taxPayer;
    private TaxPeriodResponseDTO taxPeriod;
    private BigDecimal totalAmountToPay;
    private DeclarationStatus declarationStatus;
    private PaymentStatus paymentStatus;
    private LocalDate paymentDate;
    private LocalDate paymentDueDate;
    private LocalDate assessmentDate;
    private List<TaxAssessmentDetailResponseDTO> taxAssessmentDetails;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
}