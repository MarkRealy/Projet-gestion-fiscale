package com.dgi.gestionfiscale.service.common;

// Imports Exceptions
import com.dgi.gestionfiscale.exception.alreadyexist.TaxPeriodAlreadyExistsException;
import com.dgi.gestionfiscale.exception.overlap.TaxPeriodOverlapException;
import com.dgi.gestionfiscale.exception.inuse.TaxPeriodInUseException;
import com.dgi.gestionfiscale.exception.notfound.TaxPeriodNotFoundException;
// Import Modèle
import com.dgi.gestionfiscale.model.TaxPeriod;
// Import DTOs
import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodCreateDTO;
import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodUpdateDTO;
import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodResponseDTO;
// Import Mapper
import com.dgi.gestionfiscale.mapper.TaxPeriodMapper;
// Import Repositories
import com.dgi.gestionfiscale.repository.TaxPeriodRepository;
import com.dgi.gestionfiscale.repository.AssessmentRepository;
import com.dgi.gestionfiscale.repository.TaxCalculationDataRepository;
// Imports Spring et autres
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
// Imports Logging
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class TaxPeriodServiceImpl implements TaxPeriodService {

    private static final Logger logger = LoggerFactory.getLogger(TaxPeriodServiceImpl.class);

    private final TaxPeriodRepository taxPeriodRepository;
    private final AssessmentRepository assessmentRepository;
    private final TaxCalculationDataRepository taxCalculationDataRepository;
    private final TaxPeriodMapper taxPeriodMapper;

    /**
     * Crée une nouvelle période fiscale à partir d'un DTO.
     * Valide l'ordre des dates, l'unicité de l'année et le non-chevauchement des dates.
     * @param dto DTO contenant les données de création.
     * @return TaxPeriod DTO persistée.
     */
    @Override
    @Transactional
    public TaxPeriodResponseDTO createTaxPeriod(TaxPeriodCreateDTO dto) {
        Assert.notNull(dto, "TaxPeriodCreateDTO ne peut pas être null.");
        Assert.notNull(dto.getTperYear(), "L'année (tperYear) ne peut pas être nulle.");
        Assert.notNull(dto.getStartDate(), "La date de début ne peut pas être nulle.");
        Assert.notNull(dto.getEndDate(), "La date de fin ne peut pas être nulle.");
        logger.debug("Tentative de création de période fiscale pour l'année: {}", dto.getTperYear());

        // Validation Logique des Dates
        validateDateOrder(dto.getStartDate(), dto.getEndDate());

        // Validation de correspondance entre tperYear et startDate Year
        validateYearMatch(dto.getTperYear(), dto.getStartDate(), dto.getEndDate());

        // Vérification Unicité basée sur la contrainte de la table (tper_year, start_date, end_date)
        taxPeriodRepository.findByTperYearAndStartDateAndEndDate(dto.getTperYear(), dto.getStartDate(), dto.getEndDate())
            .ifPresent(existing -> {
                String errorMessage = String.format(
                    "Une période fiscale avec l'année %d, date de début %s et date de fin %s existe déjà (ID: %d).",
                    existing.getTperYear(), existing.getStartDate(), existing.getEndDate(), existing.getTaxPeriodNo()
                );
                logger.warn(errorMessage);
                throw new TaxPeriodAlreadyExistsException(errorMessage);
            });

        // Vérification Chevauchement Dates (excluant aucun ID car création)
        validateOverlap(dto.getStartDate(), dto.getEndDate(), null, "La nouvelle période fiscale");

        // Mapper DTO -> Entité
        TaxPeriod taxPeriod = taxPeriodMapper.toTaxPeriod(dto);

        // Sauvegarde
        TaxPeriod savedTaxPeriod = taxPeriodRepository.save(taxPeriod);
        logger.info("Période fiscale créée : ID={}, Année={}, Début={}, Fin={}",
                savedTaxPeriod.getTaxPeriodNo(), savedTaxPeriod.getTperYear(),
                savedTaxPeriod.getStartDate(), savedTaxPeriod.getEndDate());
        return taxPeriodMapper.toTaxPeriodResponseDTO(savedTaxPeriod);
    }

    /**
     * Récupère une période fiscale par son ID.
     * @return TaxPeriod DTO.
     */
    @Override
    @Transactional(readOnly = true)
    public TaxPeriodResponseDTO getTaxPeriodById(Integer id) {
        Assert.notNull(id, "L'ID de la période fiscale ne peut pas être null.");
        logger.debug("Recherche de période fiscale par ID: {}", id);
        TaxPeriod taxPeriod = taxPeriodRepository.findById(id)
                .orElseThrow(() -> new TaxPeriodNotFoundException("Période fiscale non trouvée avec le taxPeriodNo : " + id));
        return taxPeriodMapper.toTaxPeriodResponseDTO(taxPeriod);
    }

    @Override
    @Transactional(readOnly = true)
    public TaxPeriod getTaxPeriodEntityById(Integer id) {
        Assert.notNull(id, "L'ID de la période fiscale ne peut pas être null.");
        logger.debug("Recherche de période fiscale par ID: {}", id);
        return taxPeriodRepository.findById(id)
                .orElseThrow(() -> new TaxPeriodNotFoundException("Période fiscale non trouvée avec le taxPeriodNo : " + id));
    }

    /**
     * Récupère une période fiscale par son année.
     * @return TaxPeriod DTO.
     */
    @Override
    @Transactional(readOnly = true)
    public List<TaxPeriodResponseDTO> getTaxPeriodsByYear(Integer year) {
        Assert.notNull(year, "L'année de recherche ne peut pas être nulle.");
        logger.debug("Recherche de périodes fiscales par année: {}", year);
        List<TaxPeriod> taxPeriods = taxPeriodRepository.findByTperYear(year);
        return taxPeriodMapper.toTaxPeriodResponseDTOList(taxPeriods);
    }

    /**
     * Récupère toutes les périodes fiscales.
     * @return Liste des TaxPeriod DTO.
     */
    @Override
    @Transactional(readOnly = true)
    public List<TaxPeriodResponseDTO> getAllTaxPeriods() {
        logger.debug("Récupération de toutes les périodes fiscales.");
        List<TaxPeriod> taxPeriods = taxPeriodRepository.findAll();
        return taxPeriodMapper.toTaxPeriodResponseDTOList(taxPeriods);
    }

    /**
     * Met à jour une période fiscale existante à partir d'un DTO.
     * @param id L'ID de la période à mettre à jour.
     * @param dto DTO contenant les données de mise à jour (champs optionnels).
     * @return TaxPeriod DTO mise à jour.
     */
    @Override
    @Transactional
    public TaxPeriodResponseDTO updateTaxPeriod(Integer id, TaxPeriodUpdateDTO dto) {
        Assert.notNull(id, "L'ID de la période fiscale pour la mise à jour ne peut pas être null.");
        Assert.notNull(dto, "TaxPeriodUpdateDTO ne peut pas être null.");
        logger.debug("Tentative de mise à jour de la période fiscale ID: {}", id);

        // Récupérer l'entité existante
        TaxPeriod existingTaxPeriod = getTaxPeriodEntityById(id);

        // Déterminer les valeurs finales après mise à jour potentielle
        Integer finalYear = dto.getTperYear() != null ? dto.getTperYear() : existingTaxPeriod.getTperYear();
        LocalDate finalStartDate = dto.getStartDate() != null ? dto.getStartDate() : existingTaxPeriod.getStartDate();
        LocalDate finalEndDate = dto.getEndDate() != null ? dto.getEndDate() : existingTaxPeriod.getEndDate();

        // Valider l'ordre des dates finales
        validateDateOrder(finalStartDate, finalEndDate);

        // Validation de correspondance entre tperYear et startDate Year
        validateYearMatch(dto.getTperYear(), dto.getStartDate(), dto.getEndDate());

        // Vérifier l'unicité (année, début, fin) si l'un de ces champs a changé
        boolean hasKeyFieldsChanged = (dto.getTperYear() != null && !dto.getTperYear().equals(existingTaxPeriod.getTperYear())) ||
                                     (dto.getStartDate() != null && !dto.getStartDate().equals(existingTaxPeriod.getStartDate())) ||
                                     (dto.getEndDate() != null && !dto.getEndDate().equals(existingTaxPeriod.getEndDate()));

        if (hasKeyFieldsChanged) {
            taxPeriodRepository.findByTperYearAndStartDateAndEndDate(finalYear, finalStartDate, finalEndDate)
                .ifPresent(conflictingPeriod -> {
                    if (!conflictingPeriod.getTaxPeriodNo().equals(id)) { // S'assurer que ce n'est pas la période elle-même
                        String errorMessage = String.format(
                            "Une autre période fiscale (ID: %d) existe déjà avec l'année %d, date de début %s et date de fin %s.",
                            conflictingPeriod.getTaxPeriodNo(), finalYear, finalStartDate, finalEndDate
                        );
                        logger.warn(errorMessage);
                        throw new TaxPeriodAlreadyExistsException(errorMessage);
                    }
                });
        }

        // Vérification de chevauchement si les dates ont potentiellement changé
        // Cette vérification de chevauchement est plus générale que la simple unicité.
        validateOverlap(finalStartDate, finalEndDate, id, "La période fiscale mise à jour");

        // Appliquer les mises à jour
        taxPeriodMapper.updateTaxPeriodFromDto(dto, existingTaxPeriod);

        // S'assurer que les champs potentiellement non mappés par le DTO (si non présents dans DTO) sont bien ceux désirés.
        // Ici, updateTaxPeriodFromDto avec IGNORE s'en charge bien si les champs sont dans le DTO.
        // Si des champs du DTO ont été utilisés pour `finalYear`, `finalStartDate`, `finalEndDate`, il faut les setter explicitement si le mapper ne le fait pas.
        existingTaxPeriod.setTperYear(finalYear);
        existingTaxPeriod.setStartDate(finalStartDate);
        existingTaxPeriod.setEndDate(finalEndDate);

        // Sauvegarder
        TaxPeriod savedTaxPeriod = taxPeriodRepository.save(existingTaxPeriod);
        logger.info("Période fiscale ID {} mise à jour. Nouvelles valeurs : Année={}, Début={}, Fin={}",
                savedTaxPeriod.getTaxPeriodNo(), savedTaxPeriod.getTperYear(), savedTaxPeriod.getStartDate(), savedTaxPeriod.getEndDate());
        return taxPeriodMapper.toTaxPeriodResponseDTO(savedTaxPeriod);
    }

    /**
     * Supprime une période fiscale par son ID.
     * Vérifie l'utilisation avant suppression.
     * @param id L'ID de la période à supprimer.
     */
    @Override
    @Transactional
    public void deleteTaxPeriod(Integer id) {
        Assert.notNull(id, "L'ID de la période fiscale pour la suppression ne peut pas être null.");
        logger.debug("Tentative de suppression de la période fiscale ID: {}", id);

        if (!taxPeriodRepository.existsById(id)) {
            logger.warn("Période fiscale non trouvée lors de la tentative de suppression par ID: {}", id);
            throw new TaxPeriodNotFoundException("Impossible de supprimer : période fiscale non trouvée avec le taxPeriodNo : " + id);
        }

        // Vérification d'utilisation par Assessment
        checkIfTaxPeriodIsInUse(id);

        try {
            taxPeriodRepository.deleteById(id);
            logger.info("Période fiscale ID: {} supprimée avec succès.", id);
        } catch (DataIntegrityViolationException e) {
            logger.error("Erreur de contrainte d'intégrité inattendue lors de la suppression de la période fiscale ID {}: {}", id, e.getMessage());
            throw new TaxPeriodInUseException("Impossible de supprimer la période fiscale ID " + id + " en raison d'une violation de contrainte BDD.", e);
        }
    }

    /**
     * Récupère les périodes fiscales par date de début.
     * @return Liste des TaxPeriod DTO.
     */
    @Override
    @Transactional(readOnly = true)
    public List<TaxPeriodResponseDTO> getTaxPeriodsByStartDate(LocalDate startDate) {
        Assert.notNull(startDate, "La date de début de recherche ne peut pas être nulle.");
        logger.debug("Recherche des périodes fiscales par date de début: {}", startDate);
        List<TaxPeriod> taxPeriods = taxPeriodRepository.findByStartDate(startDate);
        return taxPeriodMapper.toTaxPeriodResponseDTOList(taxPeriods);
    }

    /**
     * Récupère les périodes fiscales par date de fin.
     * @return Liste des TaxPeriod DTO.
     */
    @Override
    @Transactional(readOnly = true)
    public List<TaxPeriodResponseDTO> getTaxPeriodsByEndDate(LocalDate endDate) {
        Assert.notNull(endDate, "La date de fin de recherche ne peut pas être nulle.");
        logger.debug("Recherche des périodes fiscales par date de fin: {}", endDate);
        List<TaxPeriod> taxPeriods = taxPeriodRepository.findByEndDate(endDate);
        return taxPeriodMapper.toTaxPeriodResponseDTOList(taxPeriods);
    }

    @Override
    @Transactional(readOnly = true)
    public TaxPeriod getCurrentTaxPeriod() {
        // Obtenir la date actuelle
        LocalDate currentDate = LocalDate.now();
        logger.debug("Recherche de la période fiscale actuelle pour la date: {}", currentDate);

        // Rechercher une période qui englobe la date actuelle
        return taxPeriodRepository.findCurrentTaxPeriod(currentDate)
            .orElseThrow(() -> new TaxPeriodNotFoundException("Aucune période fiscale active trouvée pour la date actuelle : " + currentDate));
    }

    /**
     * Valide que la date de début n'est pas après la date de fin.
     * @throws IllegalArgumentException si la validation échoue.
     */
    private void validateDateOrder(LocalDate startDate, LocalDate endDate) {
        Assert.notNull(startDate, "La date de début ne peut pas être nulle.");
        Assert.notNull(endDate, "La date de fin ne peut pas être nulle.");
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("La date de début (" + startDate + ") ne peut pas être après la date de fin (" + endDate + ").");
        }
    }

    /**
     * Valide que l'année de la date de début correspond à l'année de la période fiscale (tperYear).
     * L'année de la date de fin n'est pas vérifiée par cette méthode.
     * @param year Année de la période fiscale (tperYear).
     * @param startDate Date de début de la période.
     * @param endDate Date de fin de la période (nécessaire pour validateDateOrder, mais pas strictement pour cette règle).
     * @throws IllegalArgumentException si l'année de la date de début ne correspond pas à l'année de la période.
     */
    private void validateYearMatch(Integer year, LocalDate startDate, LocalDate endDate) {
        Assert.notNull(year, "L'année de la période fiscale ne peut pas être nulle pour la validation d'année.");
        Assert.notNull(startDate, "La date de début ne peut pas être nulle pour la validation d'année.");

        // --- Règle : L'année de la date de début doit correspondre à l'année de la période fiscale (tperYear). ---
        if (startDate.getYear() != year) {
            logger.warn("Validation échouée: L'année de la date de début ({}) ne correspond pas à l'année fiscale ({}).",
                        startDate.getYear(), year);
            throw new IllegalArgumentException("L'année de la date de début (" + startDate.getYear() + ") doit correspondre à l'année fiscale (" + year + ").");
        }
    }

    /**
     * Valide qu'une nouvelle période (ou modifiée) ne chevauche pas d'autres périodes existantes.
     * @param newStart Date de début de la période à vérifier.
     * @param newEnd Date de fin de la période à vérifier.
     * @param excludeId ID de la période à exclure de la vérification (utile pour la mise à jour), null pour la création.
     * @param periodDescription 
     * @throws TaxPeriodOverlapException si un chevauchement est détecté.
     */
    private void validateOverlap(LocalDate newStart, LocalDate newEnd, Integer excludeId, String periodDescription) {
        List<TaxPeriod> overlapping = taxPeriodRepository.findOverlappingPeriods(newStart, newEnd, excludeId);
        if (!overlapping.isEmpty()) {
            String details = overlapping.stream()
                    .map(p -> String.format("ID %d (Année %d: %s à %s)",
                            p.getTaxPeriodNo(), p.getTperYear(), p.getStartDate(), p.getEndDate()))
                    .collect(Collectors.joining("; "));
            String message = String.format(
                    "%s (%s à %s) chevauche une ou plusieurs périodes fiscales existantes : %s",
                    periodDescription, newStart, newEnd, details
            );
            logger.warn(message);
            throw new TaxPeriodOverlapException(message);
        }
         logger.debug("Aucun chevauchement de période détecté pour {} (Période: [{} à {}]), exclusion ID: {}",
                 periodDescription, newStart, newEnd, excludeId == null ? "aucun" : excludeId);
    }

    /**
     * Vérifie si une période fiscale est utilisée par des Assessments.
     * @param taxPeriodId ID de la période fiscale.
     * @throws TaxPeriodInUseException si elle est utilisée.
     */
     private void checkIfTaxPeriodIsInUse(Integer taxPeriodId) {
        if (assessmentRepository.existsByTaxPeriod_TaxPeriodNo(taxPeriodId)) {
            logger.warn("Tentative de suppression de la période fiscale ID {}, mais elle est utilisée par des évaluations (Assessments).", taxPeriodId);
            throw new TaxPeriodInUseException("Impossible de supprimer la période fiscale ID " + taxPeriodId + " car elle est utilisée par des évaluations.");
        }
        if (taxCalculationDataRepository.existsByTaxPeriod_TaxPeriodNo(taxPeriodId)) {
            logger.warn("Tentative de suppression de la période fiscale ID {}, mais elle est utilisée par des calculation de data (TaxCalculationData).", taxPeriodId);
            throw new TaxPeriodInUseException("Impossible de supprimer la période fiscale ID " + taxPeriodId + " car elle est utilisée par des taxCalculationDatas.");
        }
    }
}