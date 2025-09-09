package com.dgi.gestionfiscale.dto.assessment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.dgi.gestionfiscale.model.enums.PaymentStatus;
import com.dgi.gestionfiscale.model.enums.DeclarationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
public class AssessmentCreateDTO {
    @NotNull(message = "L'ID du contribuable (taxPayerId) ne peut pas être nul.")
    private Long taxPayerId;

    @NotNull(message = "L'ID de la période fiscale (taxPeriodId) ne peut pas être nul.")
    private Integer taxPeriodId;

    @NotNull(message = "La date d'échéance du paiement (paymentDueDate) ne peut pas être nulle.")
    private LocalDate paymentDueDate;

    @NotNull(message = "La date de l'avis fiscal (assessmentDate) ne peut pas être nulle.")
    private LocalDate assessmentDate;

    private DeclarationStatus declarationStatus = DeclarationStatus.BROUILLON;
    
    private PaymentStatus paymentStatus = PaymentStatus.NON_PAYE;

    @NotNull(message = "La liste des détails de taxe ne peut pas être nulle.")
    private List<TaxAssessmentDetailCreateDTO> taxAssessmentDetails;
}