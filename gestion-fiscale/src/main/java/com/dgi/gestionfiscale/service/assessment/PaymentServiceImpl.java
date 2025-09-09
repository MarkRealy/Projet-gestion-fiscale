package com.dgi.gestionfiscale.service.assessment;

// DTOs
import com.dgi.gestionfiscale.dto.assessment.PaymentCreateDTO;
import com.dgi.gestionfiscale.dto.assessment.PaymentResponseDTO;
import com.dgi.gestionfiscale.dto.assessment.PaymentUpdateDTO;
// Exceptions
import com.dgi.gestionfiscale.exception.notfound.PaymentNotFoundException;
import com.dgi.gestionfiscale.exception.inuse.PaymentInUseException;
// Mapper
import com.dgi.gestionfiscale.mapper.PaymentMapper;
// Models
import com.dgi.gestionfiscale.model.Payment;
import com.dgi.gestionfiscale.model.Assessment;
import com.dgi.gestionfiscale.model.PaymentType;
import com.dgi.gestionfiscale.model.User;
// Enum
import com.dgi.gestionfiscale.model.enums.PaymentStatus;
// Repository
import com.dgi.gestionfiscale.repository.PaymentRepository;
// Services des entités liées
import com.dgi.gestionfiscale.service.common.PaymentTypeService;
import com.dgi.gestionfiscale.service.assessment.AssessmentService;
import com.dgi.gestionfiscale.service.security.UserService;
import com.dgi.gestionfiscale.service.taxpayer.TaxPayerService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final AssessmentService assessmentService;
    private final PaymentTypeService paymentTypeService;
    private final UserService userService;
    private final TaxPayerService taxPayerService;

    // --- Méthode principale pour créer un paiement et mettre à jour l'Assessment ---
    @Override
    @Transactional // Nécessite une transaction pour créer le paiement et mettre à jour l'Assessment
    public PaymentResponseDTO processPayment(PaymentCreateDTO dto) {
        Assert.notNull(dto, "PaymentCreateDTO ne peut pas être null.");
        Assert.notNull(dto.getAssessmentId(), "assessmentId ne peut pas être null.");
        Assert.notNull(dto.getPaymentTypeId(), "paymentTypeId ne peut pas être null.");
        Assert.notNull(dto.getPaymentDate(), "paymentDate ne peut pas être null.");
        Assert.notNull(dto.getAmountPaid(), "amountPaid ne peut pas être null.");
        Assert.isTrue(dto.getAmountPaid().compareTo(BigDecimal.ZERO) > 0, "Le montant payé doit être positif.");

        logger.debug("Début du traitement de paiement pour Assessment ID: {}, Montant: {}", dto.getAssessmentId(), dto.getAmountPaid());

        // 1. Récupérer les entités liées (lèveront XxxNotFoundException si non trouvées par leurs services)
        Assessment assessment = assessmentService.getAssessmentEntityById(dto.getAssessmentId());
        PaymentType paymentType = paymentTypeService.getPaymentTypeEntityById(dto.getPaymentTypeId());
        User user = userService.getAuthenticatedUserEntity();

        // 2. Mapper DTO -> Entité Payment et attacher les relations
        Payment payment = paymentMapper.toPayment(dto);

        // Set les relations avec les entités managées
        payment.setAssessment(assessment); // L'Assessment récupéré est déjà managé
        payment.setPaymentType(paymentType); // Le PaymentType récupéré est déjà managé
        payment.setUser(user); // L'User récupéré (par getAuthenticatedUserEntity) est déjà managé

        payment.setTaxPayer(assessment.getTaxPayer());

        // 3. Sauvegarder le Paiement
        Payment savedPayment = paymentRepository.save(payment);
        logger.info("Paiement créé et sauvegardé: ID={}, Assessment No={}, Montant={}",
                    savedPayment.getPaymentId(), savedPayment.getAssessment().getAssessNo(), savedPayment.getAmountPaid());

        // 4. Logique métier : Mettre à jour l'état de l'Assessment lié APRES la création du paiement
        updateAssessmentPaymentStatus(assessment); // Appeler la méthode helper

        // 5. Mapper l'entité Payment persistée vers DTO Response
        return paymentMapper.toPaymentResponseDTO(savedPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponseDTO getPaymentById(Integer id) {
        Assert.notNull(id, "ID ne peut pas être null.");
        logger.debug("Recherche de Paiement par ID: {}", id);
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("Paiement non trouvé avec ID: " + id));
        return paymentMapper.toPaymentResponseDTO(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public Payment getPaymentEntityById(Integer id) {
        Assert.notNull(id, "ID ne peut pas être null.");
        logger.debug("Recherche de Paiement (entité) par ID: {}", id);
        return paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("Paiement (entité) non trouvé avec ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> findByAssessmentNo(Integer assessmentId) {
        Assert.notNull(assessmentId, "assessmentId ne peut pas être null.");
        List<Payment> payments = paymentRepository.findByAssessment_AssessNo(assessmentId);
        return paymentMapper.toPaymentResponseDTOList(payments);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> findByPaymentDate(LocalDate paymentDate) {
        Assert.notNull(paymentDate, "paymentDate ne peut pas être null.");
        List<Payment> payments = paymentRepository.findByPaymentDate(paymentDate);
        return paymentMapper.toPaymentResponseDTOList(payments);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> findByPaymentDateBetween(LocalDate startDate, LocalDate endDate) {
        Assert.notNull(startDate, "startDate ne peut pas être null.");
        Assert.notNull(endDate, "endDate ne peut pas être null.");
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("La date de début ne peut pas être après la date de fin.");
        }
        List<Payment> payments = paymentRepository.findByPaymentDateBetween(startDate, endDate);
        return paymentMapper.toPaymentResponseDTOList(payments);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> findByUserId(Integer userId) {
        Assert.notNull(userId, "userId ne peut pas être null.");
        List<Payment> payments = paymentRepository.findByUser_UserId(userId);
        return paymentMapper.toPaymentResponseDTOList(payments);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> findByUsername(String username) {
        Assert.notNull(username, "username ne peut pas être vide.");
        List<Payment> payments = paymentRepository.findByUser_Username(username);
        return paymentMapper.toPaymentResponseDTOList(payments);
     }


    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> getAllPayments() {
        List<Payment> payments = paymentRepository.findAll();
        return paymentMapper.toPaymentResponseDTOList(payments);
    }

    @Override
    @Transactional
    public PaymentResponseDTO updatePayment(Integer id, PaymentUpdateDTO dto) {
        Assert.notNull(id, "ID ne peut pas être null pour la mise à jour.");
        Assert.notNull(dto, "PaymentUpdateDTO ne peut pas être null.");
        logger.debug("Tentative de mise à jour de Paiement ID: {}", id);

        Payment existingPayment = getPaymentEntityById(id);

        paymentMapper.updatePaymentFromDto(dto, existingPayment);

        Payment updatedPayment = paymentRepository.save(existingPayment);
        logger.info("Paiement mis à jour avec succès: ID={}", updatedPayment.getPaymentId());

        return paymentMapper.toPaymentResponseDTO(updatedPayment);
    }

    @Override
    @Transactional
    public void deletePayment(Integer id) {
        Assert.notNull(id, "ID ne peut pas être null pour la suppression.");
        logger.debug("Tentative de suppression de Paiement ID: {}", id);

        Payment paymentToDelete = getPaymentEntityById(id);

        Assessment linkedAssessment = paymentToDelete.getAssessment(); // Récupérer l'Assessment lié

        try {
            // Supprimer le paiement
            paymentRepository.delete(paymentToDelete);
            logger.info("Paiement ID: {} supprimé avec succès.", id);

            // Logique métier : Mettre à jour l'état de l'Assessment lié APRES suppression du paiement
            updateAssessmentPaymentStatus(linkedAssessment);

        } catch (DataIntegrityViolationException e) { // Filet de sécurité
            logger.error("Violation de contrainte d'intégrité inattendue lors de la suppression de Paiement ID {}: {}", id, e.getMessage());
            throw new PaymentInUseException("Impossible de supprimer Paiement ID " + id + ". Violation de contrainte BDD.", e);
        }
    }

    /**
     * Méthode helper pour calculer et mettre à jour le statut de paiement
     * et potentiellement le montant restant d'un Assessment basé sur tous ses Paiements liés.
     * Cette méthode doit être appelée après la création, mise à jour (si le montant/date change)
     * ou suppression d'un Paiement lié à l'Assessment.
     * L'Assessment passé doit être managé par le contexte de persistance actuel.
     */
    @Transactional // Assure que la mise à jour de l'Assessment se fait dans la même transaction
    protected void updateAssessmentPaymentStatus(Assessment assessment) {
        if (assessment == null) {
            logger.warn("Attempted to update null assessment payment status.");
            throw new IllegalArgumentException("Attempted to update null assessment payment status.");
        }

        // Re-fetch payments for the linked assessment to get the current sum
        List<Payment> currentPayments = paymentRepository.findByAssessment_AssessNo(assessment.getAssessNo());

        BigDecimal totalPaid = currentPayments.stream()
                .map(Payment::getAmountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add); // Calcule la somme des montants payés

        BigDecimal amountToPay = assessment.getTotalAmountToPay(); // Le montant initial à payer (ou restant avant ce paiement)
        // Note: Logique plus complexe si amountToPay dans Assessment représente le "solde dû".
        // Supposons que amountToPay dans Assessment représente le montant initial de l'avis.
        // On calcule le "solde dû" = amountToPay - totalPaid.

        BigDecimal balanceDue = amountToPay.subtract(totalPaid);

        PaymentStatus newStatus;
        if (totalPaid.compareTo(BigDecimal.ZERO) <= 0) {
            newStatus = PaymentStatus.NON_PAYE;
        } else if (balanceDue.compareTo(BigDecimal.ZERO) <= 0) {
            // balanceDue est <= 0, signifie que le total payé est supérieur ou égal au montant initial
            newStatus = PaymentStatus.PAYE; // Payé ou trop-perçu (balanceDue <= 0)
        } else {
            // totalPaid > 0 et balanceDue > 0, signifie qu'il reste un solde à payer
            newStatus = PaymentStatus.PAYE_PARTIELLEMENT;
        }

         // Mise à jour du statut pour sûreté
        if (!assessment.getPaymentStatus().equals(newStatus)) {
            logger.info("Mise à jour du statut de paiement de l'Assessment {} de {} à {}",
                        assessment.getAssessNo(), assessment.getPaymentStatus(), newStatus);
            assessment.setPaymentStatus(newStatus);
        }

        // L'entité Assessment n'a pas de champ "montant restant dû".
        // Si elle l'avait, mettre à jour ici : assessment.setRemainingAmountDue(balanceDue);

        // Supposons que le champ paymentDate dans Assessment reflète la date du dernier paiement
        LocalDate lastPaymentDate = currentPayments.stream()
            .map(Payment::getPaymentDate)
            .max(LocalDate::compareTo) // Récupère la date la plus récente
            .orElse(null);
        assessment.setPaymentDate(lastPaymentDate);
    }

    /**
     * Vérifie si l'utilisateur courant est le propriétaire du paiement.
     * Cette méthode est publique pour être appelée par SpEL dans @PreAuthorize.
     * @param paymentId L'ID du paiement.
     * @param currentUsername Le nom d'utilisateur de l'utilisateur actuellement authentifié.
     * @return true si l'utilisateur est le propriétaire, false sinon.
     */
    public boolean isOwner(Integer paymentId, String currentUsername) {
        return paymentRepository.findById(paymentId)
                .map(Payment::getTaxPayer) // Obtenez le contribuable associé au paiement
                .map(taxPayer -> taxPayer.getUser()) // Obtenez l'utilisateur associé au contribuable
                .map(User::getUsername) // Obtenez le nom d'utilisateur de cet utilisateur
                .map(username -> username.equalsIgnoreCase(currentUsername)) // Comparez avec le nom d'utilisateur courant
                .orElse(false); // Si une partie de la chaîne est nulle, ce n'est pas le propriétaire
    }
}