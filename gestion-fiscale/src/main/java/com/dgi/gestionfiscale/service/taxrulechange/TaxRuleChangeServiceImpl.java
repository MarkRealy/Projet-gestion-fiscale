package com.dgi.gestionfiscale.service.taxrulechange;

// Imports Exceptions
import com.dgi.gestionfiscale.exception.alreadyexist.TaxRuleChangeAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.TaxRuleChangeInUseException;
import com.dgi.gestionfiscale.exception.notfound.TaxRuleChangeNotFoundException;
import com.dgi.gestionfiscale.exception.overlap.TaxRuleChangeOverlapException;
// Imports Modèles
import com.dgi.gestionfiscale.model.TaxRuleChange;
import com.dgi.gestionfiscale.model.TaxType;
// Import DTOs
import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeCreateDTO;
import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeUpdateDTO;
import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeResponseDTO;
// Import Mapper
import com.dgi.gestionfiscale.mapper.TaxRuleChangeMapper;
// Imports Repository et Service dépendant
import com.dgi.gestionfiscale.service.common.TaxTypeService;
import com.dgi.gestionfiscale.repository.TaxRuleChangeRepository;
import com.dgi.gestionfiscale.repository.TaxCalculationResultRepository;
// Imports Spring et autres
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
// Imports Logging
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class TaxRuleChangeServiceImpl implements TaxRuleChangeService {

    private static final Logger logger = LoggerFactory.getLogger(TaxRuleChangeServiceImpl.class);

    private final TaxRuleChangeRepository taxRuleChangeRepository;
    private final TaxTypeService taxTypeService;
    private final TaxCalculationResultRepository taxCalculationResultRepository;
    private final TaxRuleChangeMapper taxRuleChangeMapper;

    /**
     * Crée une nouvelle règle d'imposition à partir d'un DTO.
     * Valide les entrées, l'existence du TaxType, l'unicité de la règle et le non-chevauchement.
     * @param dto DTO contenant les données de création.
     * @return TaxRuleChange DTO persistée.
     */
    @Override
    @Transactional
    public TaxRuleChangeResponseDTO createTaxRuleChange(TaxRuleChangeCreateDTO dto) {
        Assert.notNull(dto, "TaxRuleChangeCreateDTO ne peut pas être null.");
        Assert.notNull(dto.getTaxTypeId(), "L'ID du type de taxe ne peut pas être nul.");
        Assert.hasText(dto.getRuleName(), "Le nom de la règle ne peut pas être vide.");
        Assert.notNull(dto.getRuleValue(), "La valeur de la règle ne peut pas être nulle.");
        Assert.notNull(dto.getEffectiveDate(), "La date d'effet ne peut pas être nulle.");
        logger.debug("Tentative de création de règle: TypeID={}, RuleName={}, DateEffet={}",
                dto.getTaxTypeId(), dto.getRuleName(), dto.getEffectiveDate());

        // 1. Validation logique des dates
        validateDateOrder(dto.getEffectiveDate(), dto.getEndDate());

        // 2. Validation de l'existence du TaxType et récupération de l'instance managée
        TaxType managedTaxType = taxTypeService.getTaxTypeEntityById(dto.getTaxTypeId());

        // 3. Vérification de l'unicité (Type, Nom, Date Effet)
        taxRuleChangeRepository.findByTaxType_TaxTypeNoAndRuleNameAndEffectiveDate(
                managedTaxType.getTaxTypeNo(),
                dto.getRuleName(),
                dto.getEffectiveDate()
        ).ifPresent(existing -> {
            String errorMessage = String.format("Une règle existe déjà pour le type %d, ruleName '%s', date effet %s.",
                    managedTaxType.getTaxTypeNo(), dto.getRuleName(), dto.getEffectiveDate());
            logger.warn("Conflit (unicité clé) lors de la création: {}", errorMessage);
            throw new TaxRuleChangeAlreadyExistsException(errorMessage);
        });

        // 4. Vérification du chevauchement de périodes
        validateRulePeriodOverlap(
            managedTaxType.getTaxTypeNo(),
            dto.getRuleName(),
            dto.getEffectiveDate(),
            dto.getEndDate(),
            null, // excludeId est null pour la création
            "La nouvelle règle"
        );

        // 5. Mapper DTO -> Entité et attacher TaxType managé
        TaxRuleChange taxRuleChange = taxRuleChangeMapper.toTaxRuleChange(dto);
        taxRuleChange.setTaxType(managedTaxType); // Attache l'entité managée
        
        // 7. Sauvegarde
        TaxRuleChange savedRule = taxRuleChangeRepository.save(taxRuleChange);
        logger.info("Règle d'imposition créée avec succès: ID={}", savedRule.getRuleId());
        return taxRuleChangeMapper.toTaxRuleChangeResponseDTO(savedRule);
    }

    /**
     * Récupère une règle par son ID.
     * @return TaxRuleChange DTO.
     */
    @Override
    @Transactional(readOnly = true)
    public TaxRuleChangeResponseDTO getTaxRuleChangeById(Integer id) {
        Assert.notNull(id, "L'ID de la règle ne peut pas être null.");
        logger.debug("Recherche de règle d'imposition par ID: {}", id);
        TaxRuleChange rule = taxRuleChangeRepository.findById(id)
                .orElseThrow(() -> new TaxRuleChangeNotFoundException("Règle d'imposition non trouvée avec le ruleId : " + id));
        return taxRuleChangeMapper.toTaxRuleChangeResponseDTO(rule);
    }

    @Override
    @Transactional(readOnly = true)
    public TaxRuleChange getTaxRuleChangeEntityById(Integer id) {
        Assert.notNull(id, "L'ID de la règle ne peut pas être null.");
        logger.debug("Recherche de règle d'imposition par ID: {}", id);
        TaxRuleChange rule = taxRuleChangeRepository.findById(id)
                .orElseThrow(() -> new TaxRuleChangeNotFoundException("Règle d'imposition non trouvée avec le ruleId : " + id));
        return rule;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxRuleChangeResponseDTO> getCurrentEffectiveRules(Integer taxTypeId, String ruleName, LocalDate searchDate) {
        Assert.notNull(taxTypeId, "TaxType ID ne peut être nul.");
        Assert.hasText(ruleName, "Rule name ne peut être vide.");
        Assert.notNull(searchDate, "Search date ne peut être nulle.");

        taxTypeService.getTaxTypeEntityById(taxTypeId);

        logger.debug("Recherche des règles effectives pour typeId={}, ruleName={}, searchDate={}", taxTypeId, ruleName, searchDate);
        List<TaxRuleChange> rules = taxRuleChangeRepository.findCurrentEffectiveRules(taxTypeId, ruleName, searchDate);
        return taxRuleChangeMapper.toTaxRuleChangeResponseDTOList(rules);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxRuleChange> getCurrentEffectiveRulesEntities(Integer taxTypeId, String ruleName, LocalDate searchDate) {
        Assert.notNull(taxTypeId, "TaxType ID ne peut être nul.");
        Assert.hasText(ruleName, "Rule name ne peut être vide.");
        Assert.notNull(searchDate, "Search date ne peut être nulle.");

        taxTypeService.getTaxTypeEntityById(taxTypeId); // Vérifie l'existence du type de taxe

        logger.debug("Recherche des règles effectives (entités) pour typeId={}, ruleName={}, searchDate={}", taxTypeId, ruleName, searchDate);
        return taxRuleChangeRepository.findCurrentEffectiveRules(taxTypeId, ruleName, searchDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxRuleChangeResponseDTO> getHistoryByTaxTypeAndRule(Integer taxTypeId, String ruleName) {
        Assert.notNull(taxTypeId, "TaxType ID ne peut être nul.");
        Assert.hasText(ruleName, "Rule name ne peut être vide.");

        taxTypeService.getTaxTypeEntityById(taxTypeId);

        logger.debug("Recherche de l'historique pour typeId={}, ruleName={}", taxTypeId, ruleName);
        List<TaxRuleChange> rules = taxRuleChangeRepository.findHistoryByTaxTypeAndRule(taxTypeId, ruleName);
        return taxRuleChangeMapper.toTaxRuleChangeResponseDTOList(rules);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxRuleChange> getHistoryByTaxTypeAndRuleEntities(Integer taxTypeId, String ruleName) {
        Assert.notNull(taxTypeId, "TaxType ID ne peut être nul.");
        Assert.hasText(ruleName, "Rule name ne peut être vide.");

        taxTypeService.getTaxTypeEntityById(taxTypeId);

        logger.debug("Recherche de l'historique (entités) pour typeId={}, ruleName={}", taxTypeId, ruleName);
        return taxRuleChangeRepository.findHistoryByTaxTypeAndRule(taxTypeId, ruleName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxRuleChangeResponseDTO> getRulesHistoryUpToDate(Integer taxTypeId, String ruleName, LocalDate dateLimite) {
        Assert.notNull(taxTypeId, "TaxType ID ne peut être nul.");
        Assert.hasText(ruleName, "Rule name ne peut être vide.");
        Assert.notNull(dateLimite, "Date limite ne peut être nulle.");

        taxTypeService.getTaxTypeEntityById(taxTypeId);

        logger.debug("Recherche de l'historique jusqu'à {} pour typeId={}, ruleName={}",dateLimite, taxTypeId, ruleName);
        List<TaxRuleChange> rules = taxRuleChangeRepository.getRulesHistoryUpToDate(taxTypeId, ruleName, dateLimite);
        return taxRuleChangeMapper.toTaxRuleChangeResponseDTOList(rules);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxRuleChange> getRulesHistoryUpToDateEntities(Integer taxTypeId, String ruleName, LocalDate dateLimite) {
        Assert.notNull(taxTypeId, "TaxType ID ne peut être nul.");
        Assert.hasText(ruleName, "Rule name ne peut être vide.");
        Assert.notNull(dateLimite, "Date limite ne peut être nulle.");

        taxTypeService.getTaxTypeEntityById(taxTypeId);

        logger.debug("Recherche de l'historique jusqu'à {} (entités) pour typeId={}, ruleName={}", dateLimite, taxTypeId, ruleName);
        return taxRuleChangeRepository.getRulesHistoryUpToDate(taxTypeId, ruleName, dateLimite);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxRuleChangeResponseDTO> getRulesEffectiveDuringYear(Integer taxTypeId, String ruleName, LocalDate startDate, LocalDate endDate) {
        Assert.notNull(taxTypeId, "TaxType ID ne peut être nul.");
        Assert.hasText(ruleName, "Rule name ne peut être vide.");
        Assert.notNull(startDate, "Start date ne peut être nulle.");
        Assert.notNull(endDate, "End date ne peut être nulle.");
        validateDateOrder(startDate, endDate);

        taxTypeService.getTaxTypeEntityById(taxTypeId);

        logger.debug("Recherche des règles effectives entre {} et {} pour typeId={}, ruleName={}", startDate, endDate, taxTypeId, ruleName);
        List<TaxRuleChange> rules = taxRuleChangeRepository.findRulesEffectiveDuringYear(taxTypeId, ruleName, startDate, endDate);
        return taxRuleChangeMapper.toTaxRuleChangeResponseDTOList(rules);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxRuleChange> getRulesEffectiveDuringYearEntities(Integer taxTypeId, String ruleName, LocalDate startDate, LocalDate endDate) {
        Assert.notNull(taxTypeId, "TaxType ID ne peut être nul.");
        Assert.hasText(ruleName, "Rule name ne peut être vide.");
        Assert.notNull(startDate, "Start date ne peut être nulle.");
        Assert.notNull(endDate, "End date ne peut être nulle.");
        validateDateOrder(startDate, endDate);

        taxTypeService.getTaxTypeEntityById(taxTypeId);

        logger.debug("Recherche des règles effectives entre {} et {} (entités) pour typeId={}, ruleName={}", startDate, endDate, taxTypeId, ruleName);
        return taxRuleChangeRepository.findRulesEffectiveDuringYear(taxTypeId, ruleName, startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxRuleChangeResponseDTO> getAllTaxRuleChanges() {
        logger.debug("Récupération de toutes les règles d'imposition.");
        List<TaxRuleChange> rules = taxRuleChangeRepository.findAll();
        return taxRuleChangeMapper.toTaxRuleChangeResponseDTOList(rules);
    }

    @Override
    @Transactional(readOnly = true)
     public List<TaxRuleChangeResponseDTO> getTaxRuleChangesByEffectiveDate(LocalDate effectiveDate) {
        Assert.notNull(effectiveDate, "La date d'effet de recherche ne peut pas être nulle.");
        logger.debug("Recherche des règles par date d'effet: {}", effectiveDate);
        List<TaxRuleChange> rules = taxRuleChangeRepository.findByEffectiveDate(effectiveDate);
        return taxRuleChangeMapper.toTaxRuleChangeResponseDTOList(rules);
    }

    @Override
    @Transactional(readOnly = true)
     public List<TaxRuleChangeResponseDTO> getTaxRuleChangesByEndDate(LocalDate endDate) {
        Assert.notNull(endDate, "La date de fin de recherche ne peut pas être nulle.");
        logger.debug("Recherche des règles par date de fin: {}", endDate);
        List<TaxRuleChange> rules = taxRuleChangeRepository.findByEndDate(endDate);
        return taxRuleChangeMapper.toTaxRuleChangeResponseDTOList(rules);
     }


    /**
     * Met à jour une règle d'imposition à partir d'un DTO. (Au cas où erreur de données ou de frappe lors de la création)
     * @param id L'ID de la règle à mettre à jour.
     * @param dto DTO contenant les données de mise à jour (champs optionnels).
     * @return TaxRuleChange DTO mise à jour.
     */
    @Override
    @Transactional
    public TaxRuleChangeResponseDTO updateTaxRuleChange(Integer id, TaxRuleChangeUpdateDTO dto) {
        Assert.notNull(id, "L'ID de la règle pour la mise à jour ne peut pas être null.");
        Assert.notNull(dto, "TaxRuleChangeUpdateDTO ne peut pas être null.");
        logger.debug("Tentative de mise à jour de la règle d'imposition ID: {}", id);

        // 1. Récupérer l'entité existante
        TaxRuleChange existingRule = getTaxRuleChangeEntityById(id);

        TaxType taxTypeDetermined = existingRule.getTaxType(); // Variable temporaire
        if (dto.getTaxTypeId() != null && !dto.getTaxTypeId().equals(existingRule.getTaxType().getTaxTypeNo())) {
            taxTypeDetermined = taxTypeService.getTaxTypeEntityById(dto.getTaxTypeId());
        }

        final TaxType finalTaxType = taxTypeDetermined;

        final String finalRuleName = dto.getRuleName() != null ? dto.getRuleName() : existingRule.getRuleName();
        final BigDecimal finalRuleValue = dto.getRuleValue() != null ? dto.getRuleValue() : existingRule.getRuleValue();
        final LocalDate finalEffectiveDate = dto.getEffectiveDate() != null ? dto.getEffectiveDate() : existingRule.getEffectiveDate();

        LocalDate tempFinalEndDate = dto.getEndDate(); // Variable temporaire
        if (dto.getEndDate() == null && !isFieldPresentInDto(dto, "endDate") && existingRule.getEndDate() != null) {
            tempFinalEndDate = existingRule.getEndDate(); // Conserver l'ancien si non explicitement fourni pour être nullifié
        }

        final LocalDate finalEndDate = tempFinalEndDate;

        // 2. Validation de base pour les champs *après* avoir déterminé les valeurs finales
        Assert.hasText(finalRuleName, "Le nom de la règle (ruleName) ne peut pas être vide.");
        Assert.notNull(finalRuleValue, "La valeur de la règle (ruleValue) ne peut pas être nulle.");
        Assert.notNull(finalEffectiveDate, "La date d'effet (effectiveDate) ne peut pas être nulle.");
        validateDateOrder(finalEffectiveDate, finalEndDate); // Valide ordre dates finales

        // 3. Vérifier si la combinaison unique a changé ET si la nouvelle combinaison existe déjà pour une AUTRE règle
        boolean uniqueCombinationChanged = !(
                finalTaxType.getTaxTypeNo().equals(existingRule.getTaxType().getTaxTypeNo()) &&
                finalRuleName.equals(existingRule.getRuleName()) &&
                finalEffectiveDate.equals(existingRule.getEffectiveDate())
        );

        if (uniqueCombinationChanged) {
            logger.debug("La combinaison unique pour la règle ID {} change. Vérification de conflit.", id);
            taxRuleChangeRepository.findByTaxType_TaxTypeNoAndRuleNameAndEffectiveDate(
                    finalTaxType.getTaxTypeNo(), finalRuleName, finalEffectiveDate
            ).ifPresent(conflictingRule -> {
                if (!conflictingRule.getRuleId().equals(id)) { // S'assurer que ce n'est pas la règle actuelle
                    String errorMessage = String.format("Une autre règle (ID=%d) existe déjà avec la même date d'effet pour le type %d, ruleName '%s', date effet %s.",
                            conflictingRule.getRuleId(), finalTaxType.getTaxTypeNo(), finalRuleName, finalEffectiveDate);
                    logger.warn("Conflit lors de la mise à jour de la règle ID {}: {}", id, errorMessage);
                    throw new TaxRuleChangeAlreadyExistsException(errorMessage);
                }
            });
        }

        // 4. Vérification du chevauchement de périodes
        validateRulePeriodOverlap(
            finalTaxType.getTaxTypeNo(),
            finalRuleName,
            finalEffectiveDate,
            finalEndDate,
            id, // Exclure la règle actuelle
            "La règle modifiée (ID: " + id + ")"
        );

        // 5. Appliquer les mises à jour MANUELLEMENT après toutes les vérifications
        existingRule.setTaxType(finalTaxType);
        existingRule.setRuleName(finalRuleName);
        existingRule.setRuleValue(finalRuleValue);
        existingRule.setEffectiveDate(finalEffectiveDate);
        existingRule.setEndDate(finalEndDate); // Applique la valeur finale (peut être null)

        // 7. Sauvegarder
        TaxRuleChange savedRule = taxRuleChangeRepository.save(existingRule);
        logger.info("Règle d'imposition mise à jour avec succès: ID={}", savedRule.getRuleId());
        return taxRuleChangeMapper.toTaxRuleChangeResponseDTO(savedRule);
    }

    // Pseudo-méthode pour vérifier la présence d'un champ dans le DTO (pour la gestion fine des nulls)
    // En réalité, avec Jackson, on pourrait utiliser @JsonInclude(JsonInclude.Include.NON_NULL) sur les champs du DTO
    // et des vérifications plus complexes si nécessaire, ou des DTOs spécifiques pour PATCH.
    private boolean isFieldPresentInDto(TaxRuleChangeUpdateDTO dto, String fieldName) {
        // Cette logique est simpliste. Pour une vraie vérification de présence (vs null explicite),
        // il faudrait une approche plus robuste (ex: wrapper Optional, ou des flags).
        try {
            return dto.getClass().getDeclaredField(fieldName).get(dto) != null || 
                   java.util.Arrays.stream(dto.getClass().getDeclaredFields()).anyMatch(f -> f.getName().equals(fieldName));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return false;
        }
    }

    /**
     * Supprime une règle d'imposition par son ID.
     * @param id L'ID de la règle à supprimer.
     */
    @Override
    @Transactional
    public void deleteTaxRuleChange(Integer id) {
        Assert.notNull(id, "L'ID pour la suppression ne peut pas être null.");
        logger.debug("Tentative de suppression de la règle d'imposition ID: {}", id);

        if (!taxRuleChangeRepository.existsById(id)) {
            logger.warn("Règle d'imposition non trouvée lors de la tentative de suppression par ID: {}", id);
            throw new TaxRuleChangeNotFoundException("Impossible de supprimer : règle d'imposition non trouvée avec le ruleId : " + id);
        }

        checkIfTaxRuleChangeIsInUse(id);

        try {
            taxRuleChangeRepository.deleteById(id);
            logger.info("Règle d'imposition supprimée avec succès: ID={}", id);
        } catch (DataIntegrityViolationException e) {
            logger.error("Erreur de contrainte d'intégrité lors de la suppression de la règle ID {}: {}", id, e.getMessage());
            throw new TaxRuleChangeInUseException("Impossible de supprimer la règle d'imposition ID " + id + ". Violation de contrainte BDD.", e);
        }
    }


    // --- Méthodes privées Helper ---

    /**
     * Valide que la date de fin n'est pas avant la date d'effet.
     * @param effectiveDate Date d'effet (non null).
     * @param endDate Date de fin (peut être null).
     * @throws IllegalArgumentException si la validation échoue.
     */
    private void validateDateOrder(LocalDate effectiveDate, LocalDate endDate) {
        Assert.notNull(effectiveDate, "La date d'effet ne peut pas être nulle.");
        if (endDate != null && endDate.isBefore(effectiveDate)) {
            throw new IllegalArgumentException("La date de fin (" + endDate + ") ne peut pas être antérieure à la date d'effet (" + effectiveDate + ").");
        }
    }

    /**
     * Vérifie le chevauchement de période pour une règle donnée (nouvelle ou modifiée).
     * @param taxTypeId ID du type de taxe.
     * @param ruleName Nom de la règle.
     * @param effectiveDate Date d'effet de la règle à vérifier.
     * @param endDate Date de fin de la règle à vérifier (peut être null pour "infini").
     * @param excludeRuleId ID de la règle à exclure de la vérification (pour les mises à jour), null pour la création.
     * @param ruleDescriptionForMessage Description utilisée dans le message d'erreur.
     * @throws TaxRuleChangeOverlapException si un chevauchement est détecté.
     */
    private void validateRulePeriodOverlap(Integer taxTypeId, String ruleName,
                                           LocalDate effectiveDate, LocalDate endDate,
                                           Integer excludeRuleId, String ruleDescriptionForMessage) {

        List<TaxRuleChange> potentialOverlaps = taxRuleChangeRepository.findAllByTaxTypeAndRuleNameExcludingId(
            taxTypeId, ruleName, excludeRuleId
        );

        // Si newEndDate est null, la nouvelle période est considérée comme allant jusqu'à l'infini.
        LocalDate effectiveEndDate = (endDate == null) ? LocalDate.MAX : endDate;

        for (TaxRuleChange existingRule : potentialOverlaps) {
            LocalDate effectiveExistingEndDate = (existingRule.getEndDate() == null) ? LocalDate.MAX : existingRule.getEndDate();

            // Condition de chevauchement : (StartA <= EndB) AND (EndA >= StartB)
            // A = nouvelle règle/règle modifiée, B = règle existante de la liste
            if (effectiveDate.compareTo(effectiveExistingEndDate) <= 0 &&
                effectiveEndDate.compareTo(existingRule.getEffectiveDate()) >= 0) {
                String errorMessage = String.format(
                    "%s (ruleName: '%s', type ID: %d) avec période d'effectivité [%s à %s] chevauche la règle existante (ID: %d, Période: [%s à %s]).",
                    ruleDescriptionForMessage,
                    ruleName, taxTypeId,
                    effectiveDate, (endDate == null ? "infini" : endDate.toString()),
                    existingRule.getRuleId(), existingRule.getEffectiveDate(), (existingRule.getEndDate() == null ? "infini" : existingRule.getEndDate().toString())
                );
                logger.warn(errorMessage);
                throw new TaxRuleChangeOverlapException(errorMessage);
            }
        }
        logger.debug("Aucun chevauchement de période détecté pour {} (ruleName: '{}', type ID: {}, Période: [{} à {}])",
                ruleDescriptionForMessage, ruleName, taxTypeId, effectiveDate, (endDate == null ? "infini" : endDate));
    }

    private void checkIfTaxRuleChangeIsInUse(Integer ruleId) {
        if (taxCalculationResultRepository.existsByAppliedRateRule_RuleId(ruleId)) {
            throw new TaxRuleChangeInUseException("La règle ID " + ruleId + " est utilisée et ne peut être supprimée par un TaxCalculationResult.");
        }
    }

    private boolean isFieldPresentInDto(Object dto, String fieldName) {
        return java.util.Arrays.stream(dto.getClass().getDeclaredFields())
            .anyMatch(f -> f.getName().equals(fieldName));
    }
}