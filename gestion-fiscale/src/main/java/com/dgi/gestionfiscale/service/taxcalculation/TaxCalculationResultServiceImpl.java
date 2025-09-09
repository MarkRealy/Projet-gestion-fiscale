package com.dgi.gestionfiscale.service.taxcalculation;

// DTOs
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationResultCreateDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationResultResponseDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationResultUpdateDTO;
// Exceptions
import com.dgi.gestionfiscale.exception.alreadyexist.TaxCalculationResultAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.TaxCalculationResultInUseException;
import com.dgi.gestionfiscale.exception.notfound.TaxCalculationResultNotFoundException;
// Mapper
import com.dgi.gestionfiscale.mapper.TaxCalculationResultMapper;
// Models
import com.dgi.gestionfiscale.model.CalcStatus;
import com.dgi.gestionfiscale.model.TaxCalculationData;
import com.dgi.gestionfiscale.model.TaxCalculationResult;
import com.dgi.gestionfiscale.model.TaxRuleChange;
import com.dgi.gestionfiscale.model.User;
import com.dgi.gestionfiscale.model.TaxPayer;
// Repositories
import com.dgi.gestionfiscale.repository.TaxCalculationResultRepository;
// Services
import com.dgi.gestionfiscale.service.common.CalcStatusService;
import com.dgi.gestionfiscale.service.taxcalculation.TaxCalculationDataService;
import com.dgi.gestionfiscale.service.taxrulechange.TaxRuleChangeService;
import com.dgi.gestionfiscale.service.taxpayer.TaxPayerService;
import com.dgi.gestionfiscale.service.security.UserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaxCalculationResultServiceImpl implements TaxCalculationResultService {

    private static final Logger logger = LoggerFactory.getLogger(TaxCalculationResultServiceImpl.class);

    private final TaxCalculationResultRepository taxCalculationResultRepository;
    private final TaxCalculationDataService taxCalculationDataService;
    private final TaxRuleChangeService taxRuleChangeService;
    private final CalcStatusService calcStatusService;
    private final TaxPayerService taxPayerService;
    private final TaxCalculationResultMapper taxCalculationResultMapper;
    private final UserService userService;

    @Override
    @Transactional
    public TaxCalculationResultResponseDTO createTaxCalculationResult(TaxCalculationResultCreateDTO dto) {
        Assert.notNull(dto, "TaxCalculationResultCreateDTO ne peut pas être null.");
        Assert.notNull(dto.getTaxCalculationDataId(), "taxCalculationDataId ne peut pas être null.");
        Assert.notNull(dto.getCalcStatusId(), "calcStatusId ne peut pas être null.");
        // Les autres @NotNull sont sur le DTO.

        logger.debug("Tentative de création de TaxCalculationResult pour TaxCalculationData ID: {}", dto.getTaxCalculationDataId());

        // 1. Vérifier l'unicité par rapport à TaxCalculationData (OneToOne)
        taxCalculationResultRepository.findByTaxCalculationData_CalculationId(dto.getTaxCalculationDataId()).ifPresent(existing -> {
            String errorMessage = "Un résultat de calcul (TaxCalculationResult) existe déjà pour TaxCalculationData ID: " + dto.getTaxCalculationDataId() + " (Result ID existant: " + existing.getResultId() + ")";
            logger.warn(errorMessage);
            throw new TaxCalculationResultAlreadyExistsException(errorMessage);
        });

        // 2. Récupérer les entités liées (lèveront XxxNotFoundException si non trouvées via leurs services)
        TaxCalculationData taxCalculationData = taxCalculationDataService.getTaxCalculationDataEntityById(dto.getTaxCalculationDataId());
        CalcStatus calcStatus = calcStatusService.getCalcStatusEntityById(dto.getCalcStatusId());
        
        TaxRuleChange appliedRateRule = null;
        if (dto.getAppliedRateRuleId() != null) {
            appliedRateRule = taxRuleChangeService.getTaxRuleChangeEntityById(dto.getAppliedRateRuleId());
        }

        // 3. Mapper et sauvegarder
        TaxCalculationResult taxCalculationResult = taxCalculationResultMapper.toTaxCalculationResult(dto);
        taxCalculationResult.setTaxCalculationData(taxCalculationData);
        taxCalculationResult.setCalcStatus(calcStatus);
        if (appliedRateRule != null) {
            taxCalculationResult.setAppliedRateRule(appliedRateRule);
        }
        // calculationDatetime, dateCreation, dateModification sont gérés par @CreationTimestamp/@UpdateTimestamp

        TaxCalculationResult savedResult = taxCalculationResultRepository.save(taxCalculationResult);
        logger.info("TaxCalculationResult créé avec succès: ID={}", savedResult.getResultId());
        return taxCalculationResultMapper.toTaxCalculationResultResponseDTO(savedResult);
    }

    @Override
    @Transactional(readOnly = true)
    public TaxCalculationResultResponseDTO getTaxCalculationResultById(Integer id) {
        Assert.notNull(id, "ID ne peut pas être null.");
        TaxCalculationResult result = taxCalculationResultRepository.findById(id)
                .orElseThrow(() -> new TaxCalculationResultNotFoundException("TaxCalculationResult non trouvé avec ID: " + id));
        return taxCalculationResultMapper.toTaxCalculationResultResponseDTO(result);
    }

    @Override
    @Transactional(readOnly = true)
    public TaxCalculationResult getTaxCalculationResultEntityById(Integer id) {
        Assert.notNull(id, "ID ne peut pas être null.");
        TaxCalculationResult result = taxCalculationResultRepository.findById(id)
                .orElseThrow(() -> new TaxCalculationResultNotFoundException("TaxCalculationResult non trouvé avec ID: " + id));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TaxCalculationResultResponseDTO> findByTaxCalculationDataId(Integer taxCalculationDataId) {
        Assert.notNull(taxCalculationDataId, "taxCalculationDataId ne peut pas être null.");
        return taxCalculationResultRepository.findByTaxCalculationData_CalculationId(taxCalculationDataId)
                .map(taxCalculationResultMapper::toTaxCalculationResultResponseDTO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TaxCalculationResultResponseDTO> findByAppliedRateRuleId(Integer ruleId) {
        Assert.notNull(ruleId, "ruleId ne peut pas être null.");
        List<TaxCalculationResult> results = taxCalculationResultRepository.findByAppliedRateRule_RuleId(ruleId);
        return taxCalculationResultMapper.toTaxCalculationResultResponseDTOList(results);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxCalculationResultResponseDTO> findByCalcStatusId(Integer calcStatusNo) {
        Assert.notNull(calcStatusNo, "calcStatusNo ne peut pas être null.");
        List<TaxCalculationResult> results = taxCalculationResultRepository.findByCalcStatus_CalcStatusNo(calcStatusNo);
        return taxCalculationResultMapper.toTaxCalculationResultResponseDTOList(results);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxCalculationResultResponseDTO> findByCalculationDatetime(LocalDateTime calculationDatetime) {
        Assert.notNull(calculationDatetime, "calculationDatetime ne peut pas être null.");
        List<TaxCalculationResult> results = taxCalculationResultRepository.findByCalculationDatetime(calculationDatetime);
        return taxCalculationResultMapper.toTaxCalculationResultResponseDTOList(results);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TaxCalculationResultResponseDTO> findByCalculationDatetimeBetween(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        Assert.notNull(startDateTime, "startDateTime ne peut pas être null.");
        Assert.notNull(endDateTime, "endDateTime ne peut pas être null.");
        if (startDateTime.isAfter(endDateTime)) {
            throw new IllegalArgumentException("La date/heure de début ne peut pas être après la date/heure de fin.");
        }
        List<TaxCalculationResult> results = taxCalculationResultRepository.findByCalculationDatetimeBetween(startDateTime, endDateTime);
        return taxCalculationResultMapper.toTaxCalculationResultResponseDTOList(results);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxCalculationResultResponseDTO> getAllTaxCalculationResults() {
        List<TaxCalculationResult> results = taxCalculationResultRepository.findAll();
        return taxCalculationResultMapper.toTaxCalculationResultResponseDTOList(results);
    }

    @Override
    @Transactional
    public TaxCalculationResultResponseDTO updateTaxCalculationResult(Integer id, TaxCalculationResultUpdateDTO dto) {
        Assert.notNull(id, "ID ne peut pas être null pour la mise à jour.");
        Assert.notNull(dto, "TaxCalculationResultUpdateDTO ne peut pas être null.");
        logger.debug("Tentative de mise à jour de TaxCalculationResult ID: {}", id);

        TaxCalculationResult existingResult = getTaxCalculationResultEntityById(id);

        // Gérer les mises à jour des entités liées si leurs IDs sont fournis et différents
        if (dto.getCalcStatusId() != null && 
            (existingResult.getCalcStatus() == null || !dto.getCalcStatusId().equals(existingResult.getCalcStatus().getCalcStatusNo()))) {
            CalcStatus newCalcStatus = calcStatusService.getCalcStatusEntityById(dto.getCalcStatusId());
            existingResult.setCalcStatus(newCalcStatus);
        }

        if (dto.getAppliedRateRuleId() != null) { // L'Optional lui-même n'est jamais null si initialisé à Optional.empty()
            Optional<Integer> ruleIdOptional = dto.getAppliedRateRuleId();
            if (ruleIdOptional.isPresent()) { // Le client a inclus le champ "appliedRateRuleId" dans le JSON
                Integer providedRuleId = ruleIdOptional.get(); // Obtient la valeur (qui peut être null)

                if (providedRuleId != null) { // Le client a envoyé "appliedRateRuleId": 123
                    // Si l'ID fourni est différent de l'actuel (ou s'il n'y avait pas de règle avant)
                    if (existingResult.getAppliedRateRule() == null || !providedRuleId.equals(existingResult.getAppliedRateRule().getRuleId())) {
                        TaxRuleChange newRule = taxRuleChangeService.getTaxRuleChangeEntityById(providedRuleId); // Récupère l'entité
                        existingResult.setAppliedRateRule(newRule);
                        logger.debug("Mise à jour de appliedRateRule pour ID {} vers Rule ID {}", id, providedRuleId);
                    } else {
                        logger.debug("appliedRateRule pour ID {} n'a pas changé (Rule ID {})", id, providedRuleId);
                    }
                } else { // Le client a envoyé "appliedRateRuleId": null
                    // Si la règle existante n'était PAS null, on la nullifie
                    if (existingResult.getAppliedRateRule() != null) {
                        existingResult.setAppliedRateRule(null);
                        logger.debug("Nullification explicite de appliedRateRule pour ID {}", id);
                    } else {
                        logger.debug("appliedRateRule pour ID {} était déjà null, ne rien faire.", id);
                    }
                }
            } else {
                logger.debug("appliedRateRuleId non fourni dans le DTO pour ID {}, l'ancienne valeur est conservée.", id);
            }
        }
        
        taxCalculationResultMapper.updateTaxCalculationResultFromDto(dto, existingResult);
        // La date de modification est gérée par @UpdateTimestamp

        TaxCalculationResult updatedResult = taxCalculationResultRepository.save(existingResult);
        logger.info("TaxCalculationResult mis à jour avec succès: ID={}", updatedResult.getResultId());
        return taxCalculationResultMapper.toTaxCalculationResultResponseDTO(updatedResult);
    }

    @Override
    @Transactional
    public void deleteTaxCalculationResult(Integer id) {
        Assert.notNull(id, "ID ne peut pas être null pour la suppression.");
        logger.debug("Tentative de suppression de TaxCalculationResult ID: {}", id);

        if (!taxCalculationResultRepository.existsById(id)) {
            logger.warn("TaxCalculationResult non trouvé lors de la tentative de suppression par ID: {}", id);
            throw new TaxCalculationResultNotFoundException("Impossible de supprimer : TaxCalculationResult non trouvé avec ID: " + id);
        }

        try {
            taxCalculationResultRepository.deleteById(id);
            logger.info("TaxCalculationResult ID: {} supprimé avec succès.", id);
        } catch (DataIntegrityViolationException e) { // Filet de sécurité
            logger.error("Violation de contrainte d'intégrité inattendue lors de la suppression de TaxCalculationResult ID {}: {}", id, e.getMessage());
            throw new TaxCalculationResultInUseException("Impossible de supprimer TaxCalculationResult ID " + id + ". Violation de contrainte BDD.", e);
        }
    }

    /**
     * Helper method for Spring Security's @PreAuthorize.
     * Checks if the authenticated user is the owner of the TaxCalculationResult by its ID.
     * This method must be PUBLIC for SpEL to access it.
     * It traces ownership from TaxCalculationResult -> TaxCalculationData -> TaxPayer -> User.
     *
     * @param resultId The ID of the TaxCalculationResult to check.
     * @param username The username of the currently authenticated user.
     * @return true if the user is the owner, false otherwise.
     */
    @Transactional(readOnly = true) // Important for lazy loading if relationships are not eagerly fetched
    public boolean isOwner(Integer resultId, String username) {
        if (resultId == null || username == null) {
            logger.warn("isOwner(resultId, username) called with null parameters: resultId={}, username={}", resultId, username);
            return false;
        }

        return taxCalculationResultRepository.findById(resultId)
                .map(TaxCalculationResult::getTaxCalculationData) // Get the associated TaxCalculationData
                .map(TaxCalculationData::getTaxPayer)           // Get the associated TaxPayer
                .map(TaxPayer::getUser)                         // Get the associated User
                .map(User::getUsername)                         // Get the username
                .map(u -> u.equalsIgnoreCase(username))           // Compare with authenticated username (case-insensitive)
                .orElse(false);                                 // If not found or no user linked, return false
    }

    /**
     * Helper method for Spring Security's @PreAuthorize.
     * Checks if the authenticated user is the owner of the TaxCalculationData
     * associated with a TaxCalculationResult, given the TaxCalculationData ID.
     * This method must be PUBLIC for SpEL to access it.
     * It traces ownership from TaxCalculationData -> TaxPayer -> User.
     *
     * @param taxCalculationDataId The ID of the TaxCalculationData to check.
     * @param username The username of the currently authenticated user.
     * @return true if the user is the owner of the associated TaxCalculationData, false otherwise.
     */
    @Transactional(readOnly = true) // Important for lazy loading if relationships are not eagerly fetched
    public boolean isOwnerByTaxCalculationDataId(Integer taxCalculationDataId, String username) {
        if (taxCalculationDataId == null || username == null) {
            logger.warn("isOwnerByTaxCalculationDataId called with null parameters: taxCalculationDataId={}, username={}", taxCalculationDataId, username);
            return false;
        }

        try {
            // Get the TaxCalculationData entity. Ensure TaxCalculationDataService.getTaxCalculationDataEntityById
            // also correctly handles NotFoundException for robustness.
            return taxCalculationDataService.getTaxCalculationDataEntityById(taxCalculationDataId)
                    .getTaxPayer()
                    .getUser()
                    .getUsername()
                    .equalsIgnoreCase(username); // Case-insensitive comparison
        } catch (Exception e) {
            // Catch potential NotFoundExceptions or other issues during entity traversal
            logger.debug("Error checking ownership for TaxCalculationData ID {} by username {}: {}", taxCalculationDataId, username, e.getMessage());
            return false;
        }
    }
}