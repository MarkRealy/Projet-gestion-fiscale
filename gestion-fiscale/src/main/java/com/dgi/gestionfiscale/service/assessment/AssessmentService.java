package com.dgi.gestionfiscale.service.assessment;

import com.dgi.gestionfiscale.dto.assessment.AssessmentCreateDTO;
import com.dgi.gestionfiscale.dto.assessment.AssessmentResponseDTO;
import com.dgi.gestionfiscale.dto.assessment.AssessmentUpdateDTO;
import com.dgi.gestionfiscale.model.Assessment;
import com.dgi.gestionfiscale.model.enums.PaymentStatus;
import com.dgi.gestionfiscale.model.enums.DeclarationStatus;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AssessmentService {
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    AssessmentResponseDTO createAssessment(AssessmentCreateDTO dto);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @assessmentService.isOwner(#id, authentication))")
    AssessmentResponseDTO getAssessmentById(Long id);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @assessmentService.isOwner(#id, authentication))")
    Assessment getAssessmentEntityById(Long id);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @assessmentService.isTaxPayerOwner(#taxPayerNo, authentication))")
    Optional<AssessmentResponseDTO> findByBusinessKey(Long taxPayerNo, Integer taxPeriodNo);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or hasRole('CONTRIBUABLE')") // La logique de filtrage par propriétaire sera dans l'implémentation
    List<AssessmentResponseDTO> findByDeclarationStatus(DeclarationStatus declarationStatus);

    // Ces méthodes peuvent rester, mais elles chercheront par le champ paymentStatus de l'Assessment global
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or hasRole('CONTRIBUABLE')") // La logique de filtrage par propriétaire sera dans l'implémentation
    List<AssessmentResponseDTO> findByPaymentStatus(PaymentStatus paymentStatus);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or hasRole('CONTRIBUABLE')") // La logique de filtrage par propriétaire sera dans l'implémentation
    List<AssessmentResponseDTO> findByPaymentDate(LocalDate paymentDate);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or hasRole('CONTRIBUABLE')") // La logique de filtrage par propriétaire sera dans l'implémentation
    List<AssessmentResponseDTO> findByPaymentDueDate(LocalDate paymentDueDate);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or hasRole('CONTRIBUABLE')") // La logique de filtrage par propriétaire sera dans l'implémentation
    List<AssessmentResponseDTO> findByPaymentDueDateBetween(LocalDate startDate, LocalDate endDate);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or hasRole('CONTRIBUABLE')") // La logique de filtrage par propriétaire sera dans l'implémentation
    List<AssessmentResponseDTO> findByAssessmentDate(LocalDate assessmentDate);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or hasRole('CONTRIBUABLE')") // La logique de filtrage par propriétaire sera dans l'implémentation
    List<AssessmentResponseDTO> findByAssessmentDateBetween(LocalDate startDate, LocalDate endDate);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @assessmentService.isTaxPayerOwner(#taxPayerNo, authentication))")
    List<AssessmentResponseDTO> findByTaxPayerId(Long taxPayerNo);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or hasRole('CONTRIBUABLE')") // La logique de filtrage par propriétaire sera dans l'implémentation
    List<AssessmentResponseDTO> findByTaxPeriodId(Integer taxPeriodNo);

    // Ces méthodes nécessiteront des requêtes complexes joignant TaxAssessmentDetail
    // Elles peuvent être déplacées vers un service de "rapports" ou nécessiter des DTOs spécifiques
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or hasRole('CONTRIBUABLE')") // La logique de filtrage par propriétaire sera dans l'implémentation
    List<AssessmentResponseDTO> findByTaxTypeId(Integer taxTypeNo); // Cherche les Assessments qui contiennent un TaxAssessmentDetail avec ce taxTypeNo
  
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or hasRole('CONTRIBUABLE')") // La logique de filtrage par propriétaire sera dans l'implémentation
    Optional<AssessmentResponseDTO> findByTaxCalculationResultId(Integer resultId); // Cherche l'Assessment qui contient ce resultId dans ses détails

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<AssessmentResponseDTO> getAllAssessments();

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    AssessmentResponseDTO updateAssessment(Long id, AssessmentUpdateDTO dto);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    void deleteAssessment(Long id);

    // Marquer un avis comme soumis
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @assessmentService.isOwner(#assessmentId, authentication))")
    AssessmentResponseDTO submitAssessment(Long assessmentId);
    // Valider un avis (par un admin)
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    AssessmentResponseDTO validateAssessment(Long assessmentId);
    // Annuler un avis
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @assessmentService.isOwner(#assessmentId, authentication))")
    AssessmentResponseDTO cancelAssessment(Long assessmentId);
    // Mettre à jour le statut de paiement
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    AssessmentResponseDTO updatePaymentStatus(Long assessmentId, PaymentStatus newStatus);
}