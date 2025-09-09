package com.dgi.gestionfiscale.service.common;

// Imports Exceptions
import com.dgi.gestionfiscale.exception.alreadyexist.CalcStatusAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.CalcStatusInUseException;
import com.dgi.gestionfiscale.exception.notfound.CalcStatusNotFoundException;
// Import Modèle
import com.dgi.gestionfiscale.model.CalcStatus;
// Import DTOs
import com.dgi.gestionfiscale.dto.calcstatus.CalcStatusCreateDTO;
import com.dgi.gestionfiscale.dto.calcstatus.CalcStatusUpdateDTO;
import com.dgi.gestionfiscale.dto.calcstatus.CalcStatusResponseDTO;
// Import Mapper
import com.dgi.gestionfiscale.mapper.CalcStatusMapper;
// Import Repositories
import com.dgi.gestionfiscale.repository.CalcStatusRepository;
import com.dgi.gestionfiscale.repository.AssessmentRepository;
import com.dgi.gestionfiscale.repository.TaxCalculationResultRepository;
// Imports Spring et autres
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import java.util.List;
import lombok.RequiredArgsConstructor;
// Imports Logging
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class CalcStatusServiceImpl implements CalcStatusService {

    private static final Logger logger = LoggerFactory.getLogger(CalcStatusServiceImpl.class);

    private final CalcStatusRepository calcStatusRepository;
    private final AssessmentRepository assessmentRepository;
    private final TaxCalculationResultRepository taxCalculationResultRepository;
    private final CalcStatusMapper calcStatusMapper;

    /**
     * Crée un nouveau statut de calcul à partir d'un DTO.
     * @param dto DTO contenant les données de création.
     * @return CalcStatus DTO persistée.
     * @throws CalcStatusAlreadyExistsException Si la description existe déjà.
     */
    @Override
    @Transactional
    public CalcStatusResponseDTO createCalcStatus(CalcStatusCreateDTO dto) {
        Assert.notNull(dto, "CalcStatusCreateDTO ne peut pas être null.");
        Assert.hasText(dto.getCalcStatusDesc(), "La description du statut de calcul ne peut pas être vide.");
        logger.debug("Tentative de création de statut de calcul: {}", dto.getCalcStatusDesc());

        // Vérification unicité Description (IgnoreCase)
        calcStatusRepository.findByCalcStatusDescIgnoreCase(dto.getCalcStatusDesc()).ifPresent(existing -> {
            logger.warn("Conflit lors de la création du statut de calcul '{}'", dto.getCalcStatusDesc());
            throw new CalcStatusAlreadyExistsException("Un statut de calcul avec la description '" + dto.getCalcStatusDesc() + "' existe déjà.");
        });

        // Mapper DTO -> Entité
        CalcStatus calcStatus = calcStatusMapper.toCalcStatus(dto);

        // Sauvegarde
        CalcStatus savedCalcStatus = calcStatusRepository.save(calcStatus);
        logger.info("Statut de calcul créé avec succès: ID={}, Description={}", savedCalcStatus.getCalcStatusNo(), savedCalcStatus.getCalcStatusDesc());
        return calcStatusMapper.toCalcStatusResponseDTO(savedCalcStatus);
    }

    /**
     * Récupère un statut de calcul par son ID.
     * @return CalcStatus DTO.
     * @throws CalcStatusNotFoundException Si non trouvé.
     */
    @Override
    @Transactional(readOnly = true)
    public CalcStatusResponseDTO getCalcStatusById(Integer id) {
        Assert.notNull(id, "L'ID du statut de calcul ne peut pas être null.");
        logger.debug("Recherche de statut de calcul par ID: {}", id);
        CalcStatus calcStatus = calcStatusRepository.findById(id)
                .orElseThrow(() -> new CalcStatusNotFoundException("Statut de calcul non trouvé avec le calcStatusNo : " + id));
        return calcStatusMapper.toCalcStatusResponseDTO(calcStatus);
    }

    @Override
    @Transactional(readOnly = true)
    public CalcStatus getCalcStatusEntityById(Integer id) {
        Assert.notNull(id, "L'ID du statut de calcul ne peut pas être null.");
        logger.debug("Recherche de statut de calcul par ID: {}", id);
        CalcStatus calcStatus = calcStatusRepository.findById(id)
                .orElseThrow(() -> new CalcStatusNotFoundException("Statut de calcul non trouvé avec le calcStatusNo : " + id));
        return calcStatus;
    }

    /**
     * Récupère un statut de calcul par sa description (insensible à la casse).
     * @return CalcStatus DTO.
     * @throws CalcStatusNotFoundException Si non trouvé.
     */
    @Override
    @Transactional(readOnly = true)
    public CalcStatusResponseDTO getCalcStatusByDescription(String description) {
        Assert.hasText(description, "La description du statut de calcul ne peut pas être vide.");
        logger.debug("Recherche de statut de calcul par description (IgnoreCase): {}", description);
        CalcStatus calcStatus = calcStatusRepository.findByCalcStatusDescIgnoreCase(description)
                .orElseThrow(() -> new CalcStatusNotFoundException("Statut de calcul non trouvé avec la description : " + description));
        return calcStatusMapper.toCalcStatusResponseDTO(calcStatus);
    }

    /**
     * Récupère un statut de calcul par sa description (insensible à la casse).
     * @return CalcStatus.
     * @throws CalcStatusNotFoundException Si non trouvé.
     */
    @Override
    @Transactional(readOnly = true)
    public CalcStatus getCalcStatusEntityByDescription(String description) {
        Assert.hasText(description, "La description du statut de calcul ne peut pas être vide.");
        logger.debug("Recherche de statut de calcul par description (IgnoreCase): {}", description);
        CalcStatus calcStatus = calcStatusRepository.findByCalcStatusDescIgnoreCase(description)
                .orElseThrow(() -> new CalcStatusNotFoundException("Statut de calcul non trouvé avec la description : " + description));
        return calcStatus;
    }

    /**
     * Récupère tous les statuts de calcul.
     * @return Liste des CalcStatus DTO.
     */
    @Override
    @Transactional(readOnly = true)
    public List<CalcStatusResponseDTO> getAllCalcStatuses() {
        logger.debug("Récupération de tous les statuts de calcul.");
        List<CalcStatus> statuses = calcStatusRepository.findAll();
        return calcStatusMapper.toCalcStatusResponseDTOList(statuses);
    }

    /**
     * Met à jour un statut de calcul existant à partir d'un DTO.
     * @param id L'ID du statut à mettre à jour.
     * @param dto DTO contenant la nouvelle description.
     * @return CalcStatus DTO mise à jour.
     * @throws CalcStatusNotFoundException Si l'ID n'existe pas.
     * @throws CalcStatusAlreadyExistsException Si la nouvelle description existe déjà pour un autre statut.
     */
    @Override
    @Transactional
    public CalcStatusResponseDTO updateCalcStatus(Integer id, CalcStatusUpdateDTO dto) {
        Assert.notNull(id, "L'ID du statut pour la mise à jour ne peut pas être null.");
        Assert.notNull(dto, "CalcStatusUpdateDTO ne peut pas être null.");
        Assert.hasText(dto.getCalcStatusDesc(), "La nouvelle description du statut de calcul ne peut pas être vide.");
        logger.debug("Tentative de mise à jour du statut de calcul ID: {}", id);

        // Récupère l'entité managée
        CalcStatus existingCalcStatus = getCalcStatusEntityById(id);

        String newDescription = dto.getCalcStatusDesc();

        // Vérifie conflit seulement si la description change
        if (!newDescription.equalsIgnoreCase(existingCalcStatus.getCalcStatusDesc())) {
            logger.debug("La description du statut ID {} change. Vérification de conflit pour '{}'.", id, newDescription);
            calcStatusRepository.findByCalcStatusDescIgnoreCase(newDescription).ifPresent(another -> {
                if (!another.getCalcStatusNo().equals(id)) { // Exclut le statut actuel
                    logger.warn("Conflit MAJ Statut ID {}: desc '{}' existe déjà pour ID {}", id, newDescription, another.getCalcStatusNo());
                    throw new CalcStatusAlreadyExistsException("Un autre statut de calcul avec la description '" + newDescription + "' existe déjà.");
                }
            });
            // Met à jour la description manuellement après vérification
            existingCalcStatus.setCalcStatusDesc(newDescription);
        } else {
            logger.debug("La description du statut ID {} n'a pas changé.", id);
        }

        // Sauvegarde
        CalcStatus savedCalcStatus = calcStatusRepository.save(existingCalcStatus);
        logger.info("Statut de calcul mis à jour avec succès: ID={}", savedCalcStatus.getCalcStatusNo());
        return calcStatusMapper.toCalcStatusResponseDTO(savedCalcStatus);
    }

    /**
     * Supprime un statut de calcul par son ID.
     * Vérifie l'utilisation avant suppression.
     * @param id L'ID du statut à supprimer.
     * @throws CalcStatusNotFoundException Si non trouvé.
     * @throws CalcStatusInUseException Si le statut est utilisé.
     */
    @Override
    @Transactional
    public void deleteCalcStatus(Integer id) {
        Assert.notNull(id, "L'ID pour la suppression ne peut pas être null.");
        logger.debug("Tentative de suppression du statut de calcul ID: {}", id);

        if (!calcStatusRepository.existsById(id)) {
            logger.warn("Statut de calcul non trouvé lors de la tentative de suppression par ID: {}", id);
            throw new CalcStatusNotFoundException("Impossible de supprimer : statut de calcul non trouvé avec le calcStatusNo : " + id);
        }

        // Vérification d'utilisation
        checkIfCalcStatusIsInUse(id);

        try {
            calcStatusRepository.deleteById(id);
            logger.info("Statut de calcul ID: {} supprimé avec succès.", id);
        } catch (DataIntegrityViolationException e) {
            logger.error("Erreur de contrainte d'intégrité lors de la suppression du statut de calcul ID {}: {}", id, e.getMessage());
            throw new CalcStatusInUseException("Impossible de supprimer le statut de calcul ID " + id + " en raison d'une violation de contrainte d'intégrité.", e);
        }
    }

    /**
     * Méthode helper pour vérifier si un statut est utilisé.
     * @param calcStatusId ID du statut.
     * @throws CalcStatusInUseException si utilisé.
     */
    private void checkIfCalcStatusIsInUse(Integer calcStatusId) {
        if (taxCalculationResultRepository.existsByCalcStatus_CalcStatusNo(calcStatusId)) {
            logger.warn("Tentative de suppression du statut de calcul ID {}, mais il est utilisé par des résultats de status de calcul (TaxCalculationResult).", calcStatusId);
            throw new CalcStatusInUseException("Impossible de supprimer le statut de calcul ID " + calcStatusId + " car il est actuellement utilisé par des résultats de status de calcul.");
        }
    }
}