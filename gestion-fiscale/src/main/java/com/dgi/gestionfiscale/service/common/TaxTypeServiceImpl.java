package com.dgi.gestionfiscale.service.common;

// Imports Exceptions
import com.dgi.gestionfiscale.exception.alreadyexist.TaxTypeAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.TaxTypeInUseException;
import com.dgi.gestionfiscale.exception.notfound.TaxTypeNotFoundException;
// Import Modèle
import com.dgi.gestionfiscale.model.TaxType;
import com.dgi.gestionfiscale.model.enums.PaymentScheduleType;
// Import DTOs
import com.dgi.gestionfiscale.dto.taxtype.TaxTypeCreateDTO;
import com.dgi.gestionfiscale.dto.taxtype.TaxTypeUpdateDTO;
import com.dgi.gestionfiscale.dto.taxtype.TaxTypeResponseDTO;
// Import Mapper
import com.dgi.gestionfiscale.mapper.TaxTypeMapper;
// Import Repositories
import com.dgi.gestionfiscale.repository.TaxTypeRepository;
import com.dgi.gestionfiscale.repository.AssessmentRepository;
import com.dgi.gestionfiscale.repository.TaxRuleChangeRepository;
import com.dgi.gestionfiscale.repository.TaxCalculationDataRepository;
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
public class TaxTypeServiceImpl implements TaxTypeService {

    private static final Logger logger = LoggerFactory.getLogger(TaxTypeServiceImpl.class);

    private final TaxTypeRepository taxTypeRepository;
    private final AssessmentRepository assessmentRepository;
    private final TaxRuleChangeRepository taxRuleChangeRepository;
    private final TaxCalculationDataRepository taxCalculationDataRepository;
    private final TaxTypeMapper taxTypeMapper;

    /**
     * Crée un nouveau type d'impôt à partir d'un DTO.
     * @param dto DTO contenant les données de création.
     * @return TaxType DTO persistée.
     * @throws TaxTypeAlreadyExistsException Si la description existe déjà.
     */
    @Override
    @Transactional
    public TaxTypeResponseDTO createTaxType(TaxTypeCreateDTO dto) {
        Assert.notNull(dto, "TaxTypeCreateDTO ne peut pas être null.");
        Assert.hasText(dto.getTaxTypeDesc(), "La description du type d'impôt ne peut pas être vide.");
        logger.debug("Tentative de création de type d'impôt: {}", dto.getTaxTypeDesc());

        // Vérification unicité Description (IgnoreCase)
        taxTypeRepository.findByTaxTypeDescIgnoreCase(dto.getTaxTypeDesc()).ifPresent(existing -> {
            logger.warn("Conflit lors de la création du type d'impôt '{}'", dto.getTaxTypeDesc());
            throw new TaxTypeAlreadyExistsException("Un type d'impôt avec la description '" + dto.getTaxTypeDesc() + "' existe déjà.");
        });

        // Gestion de la validation du bloc délai fixe comme une unité à la création
        Integer dtoStartDay = dto.getFixedDeadlineDayStart();
        Integer dtoEndDay = dto.getFixedDeadlineDayEnd();
        Integer dtoFixedMonth = dto.getFixedDeadlineMonth();

        // Détermine si le client essaie de définir un délai fixe
        boolean creatingFixedDeadline = (dtoStartDay != null || dtoEndDay != null || dtoFixedMonth != null);

        if (creatingFixedDeadline) {
            // Si le client fournit UN SEUL champ de délai fixe, il doit fournir LES 3
            if (dtoStartDay == null || dtoEndDay == null || dtoFixedMonth == null) {
                logger.warn("Validation échouée à la création: Tentative de définir un délai fixe, mais un ou plusieurs champs obligatoires sont nuls (mois, jour début, jour fin).");
                throw new IllegalArgumentException("Pour définir un délai fixe, vous devez fournir le mois, le jour de début et le jour de fin simultanément.");
            }

            // Si les 3 champs sont fournis (et non nulls)
            validateDeadlineDays(dtoStartDay, dtoEndDay);
        }

        // Mapper DTO -> Entité
        TaxType taxType = taxTypeMapper.toTaxType(dto);

        // Sauvegarde
        TaxType savedTaxType = taxTypeRepository.save(taxType);
        logger.info("Type d'impôt créé avec succès: ID={}, Description={}", savedTaxType.getTaxTypeNo(), savedTaxType.getTaxTypeDesc());
        return taxTypeMapper.toTaxTypeResponseDTO(savedTaxType);
    }

    /**
     * Récupère un type d'impôt par son ID.
     * @return TaxType DTO.
     * @throws TaxTypeNotFoundException Si non trouvé.
     */
    @Override
    @Transactional(readOnly = true)
    public TaxTypeResponseDTO getTaxTypeById(Integer id) {
        Assert.notNull(id, "L'ID du type d'impôt ne peut pas être null.");
        logger.debug("Recherche de type d'impôt par ID: {}", id);
        TaxType taxType = taxTypeRepository.findById(id)
                .orElseThrow(() -> new TaxTypeNotFoundException("Type d'impôt non trouvé avec le taxTypeNo : " + id));
        return taxTypeMapper.toTaxTypeResponseDTO(taxType);
    }

    @Override
    @Transactional(readOnly = true)
    public TaxType getTaxTypeEntityById(Integer id) {
        Assert.notNull(id, "L'ID du type d'impôt ne peut pas être null.");
        logger.debug("Recherche de l'entité type d'impôt par ID: {}", id);
        return taxTypeRepository.findById(id)
                .orElseThrow(() -> new TaxTypeNotFoundException("Type d'impôt (entité) non trouvé avec le taxTypeNo : " + id));
    }

    /**
     * Récupère un type d'impôt par sa description (insensible à la casse).
     * @return TaxType DTO.
     * @throws TaxTypeNotFoundException Si non trouvé.
     */
    @Override
    @Transactional(readOnly = true)
    public TaxTypeResponseDTO getTaxTypeByDescription(String description) {
        Assert.hasText(description, "La description du type d'impôt ne peut pas être vide.");
        logger.debug("Recherche de type d'impôt par description (IgnoreCase): {}", description);
        TaxType taxType = taxTypeRepository.findByTaxTypeDescIgnoreCase(description)
                .orElseThrow(() -> new TaxTypeNotFoundException("Type d'impôt non trouvé avec la description : " + description));
        return taxTypeMapper.toTaxTypeResponseDTO(taxType);
    }

    @Override
    @Transactional(readOnly = true)
    public TaxType getTaxTypeEntityByDescription(String description) {
        Assert.hasText(description, "La description du type d'impôt ne peut pas être vide.");
        logger.debug("Recherche de type d'impôt par description (IgnoreCase): {}", description);
        return taxTypeRepository.findByTaxTypeDescIgnoreCase(description)
                .orElseThrow(() -> new TaxTypeNotFoundException("Type d'impôt non trouvé avec la description : " + description));
    }

    /**
     * Récupère tous les types d'impôt.
     * @return Liste des TaxType DTO.
     */
    @Override
    @Transactional(readOnly = true)
    public List<TaxTypeResponseDTO> getAllTaxTypes() {
        logger.debug("Récupération de tous les types d'impôt.");
        List<TaxType> taxTypes = taxTypeRepository.findAll();
        return taxTypeMapper.toTaxTypeResponseDTOList(taxTypes);
    }

    /**
     * Met à jour un type d'impôt existant à partir d'un DTO.
     * @param id L'ID du type d'impôt à mettre à jour.
     * @param dto DTO contenant les données de mise à jour.
     * @return TaxType DTO mise à jour.
     * @throws TaxTypeNotFoundException Si l'ID n'existe pas.
     * @throws TaxTypeAlreadyExistsException Si la nouvelle description existe déjà pour un autre type.
     */
    @Override
    @Transactional
    public TaxTypeResponseDTO updateTaxType(Integer id, TaxTypeUpdateDTO dto) {
        Assert.notNull(id, "L'ID du type d'impôt pour la mise à jour ne peut pas être null.");
        Assert.notNull(dto, "TaxTypeUpdateDTO ne peut pas être null.");
        logger.debug("Tentative de mise à jour du type d'impôt ID: {}", id);

        // Récupère l'entité managée
        TaxType existingTaxType = getTaxTypeEntityById(id);

        // Diagnostic : Log TOUTES les valeurs DTO reçues
        logger.debug("Full DTO reçu pour ID {}: {}", id, dto != null ? dto.toString() : "null");

        // Gestion de la mise à jour de la description
        String newDescription = dto.getTaxTypeDesc();
        if (newDescription != null) { // Le client a fourni une description
            if (newDescription.trim().isEmpty()) { // Elle ne doit pas être vide si fournie
                throw new IllegalArgumentException("La description du type d'impôt (si fournie) ne peut pas être vide.");
            }
            // Vérification d'unicité si la description a changé
            if (!newDescription.equalsIgnoreCase(existingTaxType.getTaxTypeDesc())) {
                logger.debug("La description du type d'impôt ID {} change. Vérification de conflit pour '{}'.", id, newDescription);
                taxTypeRepository.findByTaxTypeDescIgnoreCase(newDescription).ifPresent(another -> {
                    if (!another.getTaxTypeNo().equals(id)) {
                        logger.warn("Conflit MAJ TaxType ID {}: desc '{}' existe déjà pour ID {}", id, newDescription, another.getTaxTypeNo());
                        throw new TaxTypeAlreadyExistsException("Un autre type d'impôt avec la description '" + newDescription + "' existe déjà.");
                    }
                });
             }
            // Mettre à jour la description sur l'entité existante
            existingTaxType.setTaxTypeDesc(newDescription);
            logger.debug("Description mise à jour pour TaxType ID {}.", id);
        }


        // Log des valeurs de délai fixe du DTO avant la logique
        Integer dtoStartDay = dto.getFixedDeadlineDayStart();
        Integer dtoEndDay = dto.getFixedDeadlineDayEnd();
        Integer dtoFixedMonth = dto.getFixedDeadlineMonth();
        logger.debug("Valeurs délai fixe du DTO (avant logique): start={}, end={}, month={}",
                     dtoStartDay, dtoEndDay, dtoFixedMonth);

        // Logique de gestion de la mise à jour du bloc délai fixe
        boolean allFixedDeadlineFieldsNonNullInDto = (dtoStartDay != null && dtoEndDay != null && dtoFixedMonth != null);
        boolean allFixedDeadlineFieldsNullInDto = (dtoStartDay == null && dtoEndDay == null && dtoFixedMonth == null);


        // Diagnostic : Log de l'évaluation des conditions
        logger.debug("Tous non-nulls dans DTO : {}", allFixedDeadlineFieldsNonNullInDto);
        logger.debug("Tous nulls dans DTO : {}", allFixedDeadlineFieldsNullInDto);


        if (allFixedDeadlineFieldsNonNullInDto) {
            logger.debug("Cas : Tous les champs de délai fixe non-nulls dans le DTO.");
            // Client veut définir un délai fixe non null -> Valider & Appliquer
            validateDeadlineDays(dtoStartDay, dtoEndDay);

            existingTaxType.setFixedDeadlineDayStart(dtoStartDay);
            existingTaxType.setFixedDeadlineDayEnd(dtoEndDay);
            existingTaxType.setFixedDeadlineMonth(dtoFixedMonth);

            logger.debug("Champs de délai fixe mis à jour avec des valeurs non nulles sur l'entité.");

        } else if (allFixedDeadlineFieldsNullInDto) {
            logger.debug("Cas : Tous les champs de délai fixe nulls dans le DTO.");
            // Client veut mettre le délai fixe à NULL -> Appliquer nulls
            existingTaxType.setFixedDeadlineDayStart(null);
            existingTaxType.setFixedDeadlineDayEnd(null);
            existingTaxType.setFixedDeadlineMonth(null);

            logger.debug("Champs de délai fixe mis à jour avec des valeurs nulles sur l'entité.");

        } else { // <-- CE BLOC est atteint si NI allNonNull NI allNull n'est vrai (donc c'est un mélange)
            logger.debug("Cas : Mélange de valeurs nulles et non-nulles pour les champs de délai fixe.");
            // Client a fourni un MÉLANGE de champs délai fixe -> Tentative invalide de mise à jour partielle
            logger.warn("Validation échouée à la mise à jour: Tentative de mettre à jour le délai fixe avec un mélange de valeurs nulles et non nulles.");
            throw new IllegalArgumentException("Pour mettre à jour le délai fixe, vous devez fournir le mois, le jour de début et le jour de fin simultanément (soit tous non nuls, soit tous nulls).");
        }
        // Fin Logique de gestion délai fixe


        // Laissez l'appel au mapper COMMENTÉ pour l'instant (version diagnostique)
        // taxTypeMapper.updateTaxTypeFromDto(dto, existingTaxType);
        // FIN DU COMMENTAIRE


        // Diagnostic: Log des valeurs Entité après logique délai fixe (gardez ces logs)
        logger.debug("Valeurs Entité après logique délai fixe (avant sauvegarde): start={}, end={}, month={}",
                     existingTaxType.getFixedDeadlineDayStart(),
                     existingTaxType.getFixedDeadlineDayEnd(),
                     existingTaxType.getFixedDeadlineMonth());
        // Fin Diagnostic


        // Sauvegarder
        // L'entité 'existingTaxType' contient maintenant les modifications (ou l'absence de modifications) des délais fixes
        // appliquées par la logique ci-dessus (pas par le mapper sur ces champs).
        TaxType savedTaxType = taxTypeRepository.save(existingTaxType);
        logger.info("Type d'impôt mis à jour avec succès: ID={}", savedTaxType.getTaxTypeNo());

        // Map the saved entity back to DTO for response
        // NOTE: La réponse DTO ne contiendra que les champs mis à jour manuellement (description, délais fixes)
        // ou ceux qui avaient déjà une valeur dans l'entité si d'autres champs n'ont pas été mappés.
        // C'est normal car le mapper a été commenté.
        return taxTypeMapper.toTaxTypeResponseDTO(savedTaxType);
    }

    /**
     * Supprime un type d'impôt par son ID.
     * Vérifie l'utilisation avant suppression.
     * @param id L'ID du type d'impôt à supprimer.
     * @throws TaxTypeNotFoundException Si non trouvé.
     * @throws TaxTypeInUseException Si le type d'impôt est utilisé.
     */
    @Override
    @Transactional
    public void deleteTaxType(Integer id) {
        Assert.notNull(id, "L'ID du type d'impôt pour la suppression ne peut pas être null.");
        logger.debug("Tentative de suppression du type d'impôt ID: {}", id);

        if (!taxTypeRepository.existsById(id)) {
            logger.warn("Type d'impôt non trouvé lors de la tentative de suppression par ID: {}", id);
            throw new TaxTypeNotFoundException("Impossible de supprimer : type d'impôt non trouvé avec le taxTypeNo : " + id);
        }

        // VÉRIFICATION PROACTIVE D'UTILISATION DANS LES AUTRES ENTITÉS
        checkIfTaxTypeIsInUse(id);

        try {
            taxTypeRepository.deleteById(id);
            logger.info("Type d'impôt ID: {} supprimé avec succès.", id);
        } catch (DataIntegrityViolationException e) {
            // Normalement couvert par check, mais sécurité
            logger.error("Violation de contrainte d'intégrité inattendue lors de la suppression du type d'impôt ID {}: {}", id, e.getMessage());
            throw new TaxTypeInUseException("Impossible de supprimer le type d'impôt ID " + id + " en raison d'une violation de contrainte d'intégrité.", e);
        }
    }

     /**
     * Récupère les types d'impôt par nombre de jours pour la date limite.
     * @return Liste des TaxType DTO.
     */
    @Override
    @Transactional(readOnly = true)
    public List<TaxTypeResponseDTO> getTaxTypesByPaymentDeadlineDays(Integer deadlineDays) {
        Assert.notNull(deadlineDays, "Le nombre de jours pour l'échéance ne peut pas être null.");
        Assert.isTrue(deadlineDays >= 0, "Le nombre de jours pour l'échéance doit être positif ou nul.");
        logger.debug("Recherche des types d'impôt avec paymentDeadlineDays = {} jours", deadlineDays);
        List<TaxType> taxTypes = taxTypeRepository.findByPaymentDeadlineDays(deadlineDays);
        return taxTypeMapper.toTaxTypeResponseDTOList(taxTypes);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxTypeResponseDTO> getTaxTypesByPaymentScheduleType(PaymentScheduleType scheduleType) {
        Assert.notNull(scheduleType, "Le type de calendrier de paiement ne peut pas être null.");
        logger.debug("Recherche des types d'impôt avec paymentScheduleType = {}", scheduleType);
        List<TaxType> taxTypes = taxTypeRepository.findByPaymentScheduleType(scheduleType);
        return taxTypeMapper.toTaxTypeResponseDTOList(taxTypes);
    }

    /**
     * Méthode helper pour vérifier si un type d'impôt est référencé.
     * @param taxTypeId ID du type d'impôt.
     * @throws TaxTypeInUseException si utilisé.
     */
    private void checkIfTaxTypeIsInUse(Integer taxTypeId) {
        boolean inUseByTaxRuleChange = taxRuleChangeRepository.existsByTaxType_TaxTypeNo(taxTypeId);
        boolean inUseByTaxCalculationData = taxCalculationDataRepository.existsByTaxType_TaxTypeNo(taxTypeId);
        if (inUseByTaxRuleChange || inUseByTaxCalculationData) {
            StringBuilder usageDetails = new StringBuilder();
            if (inUseByTaxRuleChange) usageDetails.append("TaxRuleChanges, ");
            if (inUseByTaxCalculationData) usageDetails.append("TaxCalculationData, ");
            // Enlever la dernière virgule et espace
            String details = usageDetails.substring(0, Math.max(0, usageDetails.length() - 2));

            logger.warn("Tentative de suppression du type d'impôt ID {}, mais il est utilisé par : {}.", taxTypeId, details);
            throw new TaxTypeInUseException("Impossible de supprimer le type d'impôt ID " + taxTypeId + " car il est actuellement utilisé par : " + details + ".");
        }
    }

    /**
     * Logique de validation pour fixedDeadlineDayStart et fixedDeadlineDayEnd.
     * Lève IllegalArgumentException si la validation échoue.
     * Gère le cas où les jours ne sont pas renseignés.
     */
    private void validateDeadlineDays(Integer startDay, Integer endDay) {
        if (startDay > endDay) {
            logger.warn("Validation échouée: fixedDeadlineDayStart ({}) > fixedDeadlineDayEnd ({})", startDay, endDay);
            throw new IllegalArgumentException("La date de fin du délai fixe doit être égale ou supérieure à la date de début.");
        }
    }
}