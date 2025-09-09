package com.dgi.gestionfiscale.service.assessment;

import com.dgi.gestionfiscale.dto.assessment.AssessmentCreateDTO;
import com.dgi.gestionfiscale.dto.assessment.AssessmentResponseDTO;
import com.dgi.gestionfiscale.dto.assessment.AssessmentUpdateDTO;
import com.dgi.gestionfiscale.dto.assessment.TaxAssessmentDetailCreateDTO;
import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerResponseDTO;

import com.dgi.gestionfiscale.exception.alreadyexist.AssessmentAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.AssessmentInUseException;
import com.dgi.gestionfiscale.exception.notfound.AssessmentNotFoundException;
import com.dgi.gestionfiscale.exception.alreadyexist.TaxCalculationResultAlreadyUsedException;

import com.dgi.gestionfiscale.mapper.AssessmentMapper;

import com.dgi.gestionfiscale.model.TaxPayer;
import com.dgi.gestionfiscale.model.TaxPeriod;
import com.dgi.gestionfiscale.model.TaxType;
import com.dgi.gestionfiscale.model.TaxCalculationResult;
import com.dgi.gestionfiscale.model.Assessment;
import com.dgi.gestionfiscale.model.TaxAssessmentDetail;
import com.dgi.gestionfiscale.model.enums.PaymentStatus;
import com.dgi.gestionfiscale.model.enums.DeclarationStatus;

import com.dgi.gestionfiscale.repository.AssessmentRepository;
import com.dgi.gestionfiscale.repository.PaymentRepository;
import com.dgi.gestionfiscale.repository.TaxAssessmentDetailRepository;

import com.dgi.gestionfiscale.service.taxpayer.TaxPayerService;
import com.dgi.gestionfiscale.service.common.TaxPeriodService;
import com.dgi.gestionfiscale.service.common.TaxTypeService;
import com.dgi.gestionfiscale.service.taxcalculation.TaxCalculationResultService;
import com.dgi.gestionfiscale.service.security.UserService;

import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j // Utilise Lombok pour le logger
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final TaxAssessmentDetailRepository taxAssessmentDetailRepository;
    private final TaxPayerService taxPayerService;
    private final TaxPeriodService taxPeriodService;
    private final TaxTypeService taxTypeService;
    private final TaxCalculationResultService taxCalculationResultService;
    private final AssessmentMapper assessmentMapper;
    private final PaymentRepository paymentRepository;

    @Override
    @Transactional
    public AssessmentResponseDTO createAssessment(AssessmentCreateDTO dto) {
        Assert.notNull(dto, "AssessmentCreateDTO ne peut pas être null.");
        Assert.notNull(dto.getPaymentDueDate(), "paymentDueDate ne peut pas être null.");
        Assert.notNull(dto.getAssessmentDate(), "assessmentDate ne peut pas être null.");
        Assert.notNull(dto.getTaxAssessmentDetails(), "Les détails de taxe ne peuvent pas être nuls.");
        Assert.isTrue(!dto.getTaxAssessmentDetails().isEmpty(), "Au moins un détail de taxe est requis.");


        log.debug("Tentative de création d'Assessment pour TaxPayer ID: {}, TaxPeriod ID: {}",
                dto.getTaxPayerId(), dto.getTaxPeriodId());

        TaxPayer taxPayer = taxPayerService.getTaxPayerEntityById(dto.getTaxPayerId());
        TaxPeriod taxPeriod = taxPeriodService.getTaxPeriodEntityById(dto.getTaxPeriodId());

        // Vérifier si un Assessment existe déjà pour ce contribuable et cette période
        assessmentRepository.findByTaxPayer_TaxPayerNoAndTaxPeriod_TaxPeriodNo(
                taxPayer.getTaxPayerNo(), taxPeriod.getTaxPeriodNo()
        ).ifPresent(existing -> {
            String errorMessage = String.format("Un Assessment existe déjà pour TaxPayer ID %d, TaxPeriod ID %d (Assess No existant: %d)",
                    dto.getTaxPayerId(), dto.getTaxPeriodId(), existing.getAssessNo());
            log.warn(errorMessage);
            throw new AssessmentAlreadyExistsException(errorMessage);
        });

        Assessment assessment = new Assessment();
        assessment.setTaxPayer(taxPayer);
        assessment.setTaxPeriod(taxPeriod);
        assessment.setPaymentDueDate(dto.getPaymentDueDate());
        assessment.setAssessmentDate(dto.getAssessmentDate());
        assessment.setDeclarationStatus(dto.getDeclarationStatus());
        assessment.setPaymentStatus(dto.getPaymentStatus());

        BigDecimal totalAmountToPay = BigDecimal.ZERO;
        List<TaxAssessmentDetail> assessmentDetails = new java.util.ArrayList<>();

        // Traiter chaque détail de taxe
        for (TaxAssessmentDetailCreateDTO detailDto : dto.getTaxAssessmentDetails()) {
            TaxType taxType = taxTypeService.getTaxTypeEntityById(detailDto.getTaxTypeId());
            TaxCalculationResult taxCalculationResult = taxCalculationResultService.getTaxCalculationResultEntityById(detailDto.getTaxCalculationResultId());

            // Vérifier que le TaxCalculationResult n'est pas déjà utilisé dans un autre détail d'assessment
            if (taxAssessmentDetailRepository.existsByTaxCalculationResult_ResultId(detailDto.getTaxCalculationResultId())) {
                String errorMessage = "TaxCalculationResult ID " + detailDto.getTaxCalculationResultId() + " est déjà référencé par un autre détail d'Assessment.";
                log.warn(errorMessage);
                throw new TaxCalculationResultAlreadyUsedException(errorMessage);
            }

            TaxAssessmentDetail detail = new TaxAssessmentDetail();
            detail.setAssessment(assessment); // Liaison bidirectionnelle
            detail.setTaxType(taxType);
            detail.setTaxCalculationResult(taxCalculationResult);
            detail.setCalculatedAmount(taxCalculationResult.getCalculatedTaxAmount());
            detail.setTaxableBase(taxCalculationResult.getTaxableBase()); // Copie des données du résultat
            detail.setAppliedRate(taxCalculationResult.getAppliedRate());
            detail.setCalculationDetailsJson(taxCalculationResult.getCalculationDetails()); // Copie des détails JSON

            detail.setDateCreation(LocalDateTime.now());

            assessmentDetails.add(detail);
            totalAmountToPay = totalAmountToPay.add(detail.getCalculatedAmount());
        }

        assessment.setTaxAssessmentDetails(assessmentDetails);
        assessment.setTotalAmountToPay(totalAmountToPay);
        assessment.setDateCreation(LocalDateTime.now());

        Assessment savedAssessment = assessmentRepository.save(assessment);
        // Les détails seront sauvegardés en cascade grâce à CascadeType.ALL dans l'entité Assessment

        log.info("Assessment global créé avec succès: Assess No={}", savedAssessment.getAssessNo());
        return assessmentMapper.toAssessmentResponseDTO(savedAssessment);
    }

    @Override
    @Transactional(readOnly = true)
    public AssessmentResponseDTO getAssessmentById(Long id) {
        Assert.notNull(id, "ID ne peut pas être null.");
        log.debug("Recherche d'Assessment par ID: {}", id);
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new AssessmentNotFoundException("Assessment non trouvé avec ID: " + id));
        return assessmentMapper.toAssessmentResponseDTO(assessment);
    }

    @Override
    @Transactional(readOnly = true)
    public Assessment getAssessmentEntityById(Long id) {
        Assert.notNull(id, "ID ne peut pas être null.");
        log.debug("Recherche d'Assessment (entité) par ID: {}", id);
        return assessmentRepository.findById(id)
                .orElseThrow(() -> new AssessmentNotFoundException("Assessment (entité) non trouvé avec ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AssessmentResponseDTO> findByBusinessKey(Long taxPayerNo, Integer taxPeriodNo) {
        Assert.notNull(taxPayerNo, "taxPayerNo ne peut pas être null.");
        Assert.notNull(taxPeriodNo, "taxPeriodNo ne peut pas être null.");
        return assessmentRepository.findByTaxPayer_TaxPayerNoAndTaxPeriod_TaxPeriodNo(taxPayerNo, taxPeriodNo)
                .map(assessmentMapper::toAssessmentResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponseDTO> findByDeclarationStatus(DeclarationStatus declarationStatus) {
        Assert.notNull(declarationStatus, "declarationStatus ne peut pas être null.");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return assessmentMapper.toAssessmentResponseDTOList(assessmentRepository.findByDeclarationStatus(declarationStatus));
        } else if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CONTRIBUABLE"))) {
            String username = authentication.getName();
            TaxPayer taxPayer = taxPayerService.getTaxPayerByUsername(username); // Utilisation de la nouvelle méthode
            return assessmentMapper.toAssessmentResponseDTOList(
                    assessmentRepository.findByDeclarationStatusAndTaxPayer_TaxPayerNo(declarationStatus, taxPayer.getTaxPayerNo())
            );
        }
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponseDTO> findByPaymentStatus(PaymentStatus paymentStatus) {
        Assert.notNull(paymentStatus, "paymentStatus ne peut pas être null.");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return assessmentMapper.toAssessmentResponseDTOList(assessmentRepository.findByPaymentStatus(paymentStatus));
        } else if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CONTRIBUABLE"))) {
            String username = authentication.getName();
            TaxPayer taxPayer = taxPayerService.getTaxPayerByUsername(username);
            return assessmentMapper.toAssessmentResponseDTOList(
                    assessmentRepository.findByPaymentStatusAndTaxPayer_TaxPayerNo(paymentStatus, taxPayer.getTaxPayerNo())
            );
        }
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponseDTO> findByPaymentDate(LocalDate paymentDate) {
        Assert.notNull(paymentDate, "paymentDate ne peut pas être null.");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return assessmentMapper.toAssessmentResponseDTOList(assessmentRepository.findByPaymentDate(paymentDate));
        } else if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CONTRIBUABLE"))) {
            String username = authentication.getName();
            TaxPayer taxPayer = taxPayerService.getTaxPayerByUsername(username);
            return assessmentMapper.toAssessmentResponseDTOList(
                    assessmentRepository.findByPaymentDateAndTaxPayer_TaxPayerNo(paymentDate, taxPayer.getTaxPayerNo())
            );
        }
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponseDTO> findByPaymentDueDate(LocalDate paymentDueDate) {
        Assert.notNull(paymentDueDate, "paymentDueDate ne peut pas être null.");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return assessmentMapper.toAssessmentResponseDTOList(assessmentRepository.findByPaymentDueDate(paymentDueDate));
        } else if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CONTRIBUABLE"))) {
            String username = authentication.getName();
            TaxPayer taxPayer = taxPayerService.getTaxPayerByUsername(username);
            return assessmentMapper.toAssessmentResponseDTOList(
                    assessmentRepository.findByPaymentDueDateAndTaxPayer_TaxPayerNo(paymentDueDate, taxPayer.getTaxPayerNo())
            );
        }
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponseDTO> findByPaymentDueDateBetween(LocalDate startDate, LocalDate endDate) {
        Assert.notNull(startDate, "startDate ne peut pas être null.");
        Assert.notNull(endDate, "endDate ne peut pas être null.");
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("La date de début ne peut pas être après la date de fin.");
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return assessmentMapper.toAssessmentResponseDTOList(assessmentRepository.findByPaymentDueDateBetween(startDate, endDate));
        } else if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CONTRIBUABLE"))) {
            String username = authentication.getName();
            TaxPayer taxPayer = taxPayerService.getTaxPayerByUsername(username);
            return assessmentMapper.toAssessmentResponseDTOList(
                    assessmentRepository.findByPaymentDueDateBetweenAndTaxPayer_TaxPayerNo(startDate, endDate, taxPayer.getTaxPayerNo())
            );
        }
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponseDTO> findByAssessmentDate(LocalDate assessmentDate) {
        Assert.notNull(assessmentDate, "assessmentDate ne peut pas être null.");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return assessmentMapper.toAssessmentResponseDTOList(assessmentRepository.findByAssessmentDate(assessmentDate));
        } else if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CONTRIBUABLE"))) {
            String username = authentication.getName();
            TaxPayer taxPayer = taxPayerService.getTaxPayerByUsername(username);
            return assessmentMapper.toAssessmentResponseDTOList(
                    assessmentRepository.findByAssessmentDateAndTaxPayer_TaxPayerNo(assessmentDate, taxPayer.getTaxPayerNo())
            );
        }
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponseDTO> findByAssessmentDateBetween(LocalDate startDate, LocalDate endDate) {
        Assert.notNull(startDate, "startDate ne peut pas être null.");
        Assert.notNull(endDate, "endDate ne peut pas être null.");
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("La date de début ne peut pas être après la date de fin.");
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return assessmentMapper.toAssessmentResponseDTOList(assessmentRepository.findByAssessmentDateBetween(startDate, endDate));
        } else if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CONTRIBUABLE"))) {
            String username = authentication.getName();
            TaxPayer taxPayer = taxPayerService.getTaxPayerByUsername(username);
            return assessmentMapper.toAssessmentResponseDTOList(
                    assessmentRepository.findByAssessmentDateBetweenAndTaxPayer_TaxPayerNo(startDate, endDate, taxPayer.getTaxPayerNo())
            );
        }
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponseDTO> findByTaxPayerId(Long taxPayerNo) {
        Assert.notNull(taxPayerNo, "taxPayerNo ne peut pas être null.");
        List<Assessment> assessments = assessmentRepository.findByTaxPayer_TaxPayerNo(taxPayerNo);
        return assessmentMapper.toAssessmentResponseDTOList(assessments);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponseDTO> findByTaxPeriodId(Integer taxPeriodNo) {
        Assert.notNull(taxPeriodNo, "taxPeriodNo ne peut pas être null.");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return assessmentMapper.toAssessmentResponseDTOList(assessmentRepository.findByTaxPeriod_TaxPeriodNo(taxPeriodNo));
        } else if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CONTRIBUABLE"))) {
            String username = authentication.getName();
            TaxPayer taxPayer = taxPayerService.getTaxPayerByUsername(username);
            return assessmentMapper.toAssessmentResponseDTOList(
                    assessmentRepository.findByTaxPeriod_TaxPeriodNoAndTaxPayer_TaxPayerNo(taxPeriodNo, taxPayer.getTaxPayerNo())
            );
        }
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponseDTO> findByTaxTypeId(Integer taxTypeNo) {
        Assert.notNull(taxTypeNo, "taxTypeNo ne peut pas être null.");
        // Cette méthode nécessite une jointure via TaxAssessmentDetail
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return assessmentMapper.toAssessmentResponseDTOList(assessmentRepository.findByTaxAssessmentDetails_TaxType_TaxTypeNo(taxTypeNo));
        } else if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CONTRIBUABLE"))) {
            String username = authentication.getName();
            TaxPayer taxPayer = taxPayerService.getTaxPayerByUsername(username);
            return assessmentMapper.toAssessmentResponseDTOList(
                    assessmentRepository.findByTaxAssessmentDetails_TaxType_TaxTypeNoAndTaxPayer_TaxPayerNo(taxTypeNo, taxPayer.getTaxPayerNo())
            );
        }
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AssessmentResponseDTO> findByTaxCalculationResultId(Integer resultId) {
        Assert.notNull(resultId, "resultId ne peut pas être null.");
        // Cette méthode nécessite une jointure via TaxAssessmentDetail
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return assessmentRepository.findByTaxAssessmentDetails_TaxCalculationResult_ResultId(resultId)
                    .map(assessmentMapper::toAssessmentResponseDTO);
        } else if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CONTRIBUABLE"))) {
            String username = authentication.getName();
            TaxPayer taxPayer = taxPayerService.getTaxPayerByUsername(username);
            return assessmentRepository.findByTaxAssessmentDetails_TaxCalculationResult_ResultIdAndTaxPayer_TaxPayerNo(resultId, taxPayer.getTaxPayerNo())
                    .map(assessmentMapper::toAssessmentResponseDTO);
        }
        return Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponseDTO> getAllAssessments() {
        List<Assessment> assessments = assessmentRepository.findAll();
        return assessmentMapper.toAssessmentResponseDTOList(assessments);
    }

    @Override
    @Transactional
    public AssessmentResponseDTO updateAssessment(Long id, AssessmentUpdateDTO dto) {
        Assert.notNull(id, "ID ne peut pas être null pour la mise à jour.");
        Assert.notNull(dto, "AssessmentUpdateDTO ne peut pas être null.");
        log.debug("Tentative de mise à jour d'Assessment ID: {}", id);

        Assessment existingAssessment = getAssessmentEntityById(id);

        // Mise à jour des champs autorisés
        if (dto.getTotalAmountToPay() != null) {
            existingAssessment.setTotalAmountToPay(dto.getTotalAmountToPay());
        }
        if (dto.getPaymentDueDate() != null) {
            existingAssessment.setPaymentDueDate(dto.getPaymentDueDate());
        }
        if (dto.getAssessmentDate() != null) {
            existingAssessment.setAssessmentDate(dto.getAssessmentDate());
        }
        if (dto.getDeclarationStatus() != null) {
            existingAssessment.setDeclarationStatus(dto.getDeclarationStatus());
        }
        if (dto.getPaymentStatus() != null) {
            existingAssessment.setPaymentStatus(dto.getPaymentStatus());
        }
        if (dto.getPaymentDate() != null) {
            existingAssessment.setPaymentDate(dto.getPaymentDate());
        }

        //existingAssessment.setDateModification(LocalDateTime.now());

        Assessment updatedAssessment = assessmentRepository.save(existingAssessment);
        log.info("Assessment mis à jour avec succès: Assess No={}", updatedAssessment.getAssessNo());
        return assessmentMapper.toAssessmentResponseDTO(updatedAssessment);
    }

    @Override
    @Transactional
    public void deleteAssessment(Long id) {
        Assert.notNull(id, "ID ne peut pas être null pour la suppression.");
        log.debug("Tentative de suppression d'Assessment ID: {}", id);

        if (!assessmentRepository.existsById(id)) {
            log.warn("Assessment non trouvé lors de la tentative de suppression par ID: {}", id);
            throw new AssessmentNotFoundException("Impossible de supprimer : Assessment non trouvé avec ID: " + id);
        }

        // Vérifier si des paiements sont liés à cet Assessment
        if (paymentRepository.existsByAssessment_AssessNo(id)) {
            log.warn("Tentative de suppression d'Assessment ID {}, mais il est utilisé par des Paiements.", id);
            throw new AssessmentInUseException("Impossible de supprimer Assessment ID " + id + " car il est utilisé par un paiement.");
        }

        try {
            assessmentRepository.deleteById(id);
            log.info("Assessment ID: {} supprimé avec succès.", id);
        } catch (DataIntegrityViolationException e) { // Filet de sécurité
            log.error("Violation de contrainte d'intégrité inattendue lors de la suppression d'Assessment ID {}: {}", id, e.getMessage());
            throw new AssessmentInUseException("Impossible de supprimer Assessment ID " + id + ". Violation de contrainte BDD.", e);
        }
    }

    @Override
    @Transactional
    public AssessmentResponseDTO submitAssessment(Long assessmentId) {
        Assessment assessment = getAssessmentEntityById(assessmentId);
        assessment.setDeclarationStatus(DeclarationStatus.SOUMIS);
        assessment.setDateModification(LocalDateTime.now());
        return assessmentMapper.toAssessmentResponseDTO(assessmentRepository.save(assessment));
    }

    @Override
    @Transactional
    public AssessmentResponseDTO validateAssessment(Long assessmentId) {
        Assessment assessment = getAssessmentEntityById(assessmentId);
        assessment.setDeclarationStatus(DeclarationStatus.VALIDE);
        assessment.setDateModification(LocalDateTime.now());
        return assessmentMapper.toAssessmentResponseDTO(assessmentRepository.save(assessment));
    }

    @Override
    @Transactional
    public AssessmentResponseDTO cancelAssessment(Long assessmentId) {
        Assessment assessment = getAssessmentEntityById(assessmentId);
        assessment.setDeclarationStatus(DeclarationStatus.ANNULE);
        assessment.setDateModification(LocalDateTime.now());
        return assessmentMapper.toAssessmentResponseDTO(assessmentRepository.save(assessment));
    }

    @Override
    @Transactional
    public AssessmentResponseDTO updatePaymentStatus(Long assessmentId, PaymentStatus newStatus) {
        Assert.notNull(newStatus, "Le nouveau statut de paiement ne peut pas être null.");
        Assessment assessment = getAssessmentEntityById(assessmentId);
        assessment.setPaymentStatus(newStatus);
        // Mettre à jour paymentDate si le statut devient PAYE
        if (newStatus == PaymentStatus.PAYE) {
            assessment.setPaymentDate(LocalDate.now());
        }
        assessment.setDateModification(LocalDateTime.now());
        return assessmentMapper.toAssessmentResponseDTO(assessmentRepository.save(assessment));
    }

    /**
     * Internal security helper method to check if the authenticated user is the owner of the assessment.
     * This method is called by Spring Security's @PreAuthorize.
     * It should NOT be part of the public interface of AssessmentService.
     * @param assessmentId The ID of the assessment.
     * @param authentication The current authentication object.
     * @return true if the user is the owner, false otherwise.
     */
    public boolean isOwner(Long assessmentId, Authentication authentication) {
        if (assessmentId == null || authentication == null || authentication.getName() == null) {
            log.warn("isOwner called with null parameters: assessmentId={}, authentication={}", assessmentId, authentication);
            return false;
        }

        String username = authentication.getName();
        return assessmentRepository.findById(assessmentId)
                .map(Assessment::getTaxPayer)
                .map(TaxPayer::getUser)
                .map(user -> user.getUsername().equals(username))
                .orElse(false);
    }

    /**
     * Internal security helper method to check if the authenticated user is the owner of the given TaxPayer.
     * This method is called by Spring Security's @PreAuthorize.
     * It should NOT be part of the public interface of AssessmentService.
     * @param taxPayerNo The ID of the tax payer.
     * @param authentication The current authentication object.
     * @return true if the user is the owner of the tax payer, false otherwise.
     */
    public boolean isTaxPayerOwner(Long taxPayerNo, Authentication authentication) {
        if (taxPayerNo == null || authentication == null || authentication.getName() == null) {
            log.warn("isTaxPayerOwner called with null parameters: taxPayerNo={}, authentication={}", taxPayerNo, authentication);
            return false;
        }
        String username = authentication.getName();
        try {
            TaxPayer taxPayer = taxPayerService.getTaxPayerEntityById(taxPayerNo);
            // Assurez-vous que le TaxPayer retourné a un User associé
            return taxPayer.getUser() != null && taxPayer.getUser().getUsername().equals(username);
        } catch (Exception e) {
            log.error("Error retrieving TaxPayer for ownership check or TaxPayer has no associated User: {}", e.getMessage());
            return false;
        }
    }
}