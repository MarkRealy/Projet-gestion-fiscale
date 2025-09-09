package com.dgi.gestionfiscale.service.assessment;

import com.dgi.gestionfiscale.dto.assessment.PaymentCreateDTO;
import com.dgi.gestionfiscale.dto.assessment.PaymentResponseDTO;
import com.dgi.gestionfiscale.dto.assessment.PaymentUpdateDTO;
import com.dgi.gestionfiscale.model.Payment;

import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDate;
import java.util.List;

public interface PaymentService {
    /**
     * Traite la création d'un paiement et met à jour l'Assessment lié en conséquence.
     * C'est le point d'entrée recommandé pour enregistrer un nouveau paiement.
     * @param dto Les données du paiement à créer.
     * @return Le DTO de réponse du paiement créé.
     */
    // Seuls les ADMIN/SUPER_ADMIN peuvent créer un paiement pour n'importe quel contribuable.
    // Un CONTRIBUABLE ne peut créer un paiement que pour LUI-MÊME.
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxPayerService.getTaxPayerForCurrentUser(authentication.principal.username).taxPayerId == #dto.taxPayerId)")
    PaymentResponseDTO processPayment(PaymentCreateDTO dto);
    
    // Accès restreint : ADMIN/SUPER_ADMIN ou CONTRIBUABLE si c'est son propre paiement
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @paymentServiceImpl.isOwner(#id, authentication.principal.username))")
    PaymentResponseDTO getPaymentById(Integer id);

    // Accès restreint : ADMIN/SUPER_ADMIN ou CONTRIBUABLE si c'est son propre assessment
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @assessmentService.isOwner(#assessmentId, authentication.principal.username))")
    List<PaymentResponseDTO> findByAssessmentNo(Integer assessmentId);

    // Limitées aux ADMIN/SUPER_ADMIN pour éviter l'exposition accidentelle de données.
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<PaymentResponseDTO> findByPaymentDate(LocalDate paymentDate);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<PaymentResponseDTO> findByPaymentDateBetween(LocalDate startDate, LocalDate endDate);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @userServiceImpl.isCurrentUser(#userId))")
    List<PaymentResponseDTO> findByUserId(Integer userId);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and authentication.principal.username.equalsIgnoreCase(#username))")
    List<PaymentResponseDTO> findByUsername(String username);

    // Seulement les ADMIN/SUPER_ADMIN peuvent voir TOUS les paiements
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<PaymentResponseDTO> getAllPayments();

    // Modification : Seulement les ADMIN/SUPER_ADMIN
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    PaymentResponseDTO updatePayment(Integer id, PaymentUpdateDTO dto);

    // Suppression : Seulement les ADMIN/SUPER_ADMIN
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    void deletePayment(Integer id);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @paymentServiceImpl.isOwner(#id, authentication.principal.username))")
    Payment getPaymentEntityById(Integer Paymentid);
}