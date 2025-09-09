package com.dgi.gestionfiscale.service.taxpayer;

// Imports Exceptions
import com.dgi.gestionfiscale.exception.alreadyexist.TaxPayerAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.TaxPayerInUseException;
import com.dgi.gestionfiscale.exception.notfound.TaxPayerNotFoundException;
// Import Modèle
import com.dgi.gestionfiscale.model.TaxPayer;
import com.dgi.gestionfiscale.model.enums.EntityType;
import com.dgi.gestionfiscale.model.enums.RegimeFiscal;
import com.dgi.gestionfiscale.model.User;
// Import DTOs
import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerCreateDTO;
import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerUpdateDTO;
import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerResponseDTO;
// Import Mapper
import com.dgi.gestionfiscale.mapper.TaxPayerMapper;
// Import Repositories
import com.dgi.gestionfiscale.repository.TaxPayerRepository;
import com.dgi.gestionfiscale.repository.AssessmentRepository;
import com.dgi.gestionfiscale.repository.TaxCalculationDataRepository;
// Imports Spring et autres
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
// Imports Logging
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class TaxPayerServiceImpl implements TaxPayerService {

    private static final Logger logger = LoggerFactory.getLogger(TaxPayerServiceImpl.class);

    private final TaxPayerRepository taxPayerRepository;
    private final AssessmentRepository assessmentRepository;
    private final TaxCalculationDataRepository taxCalculationDataRepository;
    private final TaxPayerMapper taxPayerMapper;

    /**
     * Crée un nouveau contribuable à partir d'un DTO.
     * @param dto DTO contenant les données de création.
     * @return TaxPayerDTO persistée.
     * @throws TaxPayerAlreadyExistsException Si l'ID ou le NIF existe déjà.
     */
    @Override
    @Transactional
    public TaxPayerResponseDTO createTaxPayer(TaxPayerCreateDTO dto) {
        Assert.notNull(dto, "TaxPayerCreateDTO ne peut pas être null.");
        Assert.notNull(dto.getTaxPayerNo(), "Le numéro du contribuable (taxPayerNo) dans le DTO ne peut pas être nul.");
        Assert.hasText(dto.getNif(), "Le NIF dans le DTO ne peut pas être vide.");
        Assert.hasText(dto.getName(), "Le nom dans le DTO ne peut pas être vide.");
        Assert.notNull(dto.getRegistrationDate(), "La date d'enregistrement dans le DTO ne peut pas être nulle.");
        Assert.notNull(dto.getEntityType(), "Le type d'entité dans le DTO ne peut pas être nul.");
        Assert.notNull(dto.getEstSalarie(), "Le statut 'est salarié' dans le DTO ne peut pas être nul.");
        logger.debug("Tentative de création de contribuable: NIF={}, ID={}", dto.getNif(), dto.getTaxPayerNo());

        // Vérification unicité ID (clé primaire)
        if (taxPayerRepository.existsById(dto.getTaxPayerNo())) {
            logger.warn("Conflit lors de la création du contribuable: l'ID {} existe déjà.", dto.getTaxPayerNo());
            throw new TaxPayerAlreadyExistsException("Un contribuable avec l'ID '" + dto.getTaxPayerNo() + "' existe déjà.");
        }

        // Vérification unicité NIF
        taxPayerRepository.findByNif(dto.getNif()).ifPresent(existing -> {
            logger.warn("Conflit lors de la création du contribuable: le NIF '{}' existe déjà pour l'ID {}.", dto.getNif(), existing.getTaxPayerNo());
            throw new TaxPayerAlreadyExistsException("Un contribuable avec le NIF '" + dto.getNif() + "' existe déjà.");
        });

        // Mapper DTO -> Entité
        TaxPayer taxPayer = taxPayerMapper.toTaxPayer(dto);

        // Sauvegarde
        TaxPayer savedTaxPayer = taxPayerRepository.save(taxPayer);
        logger.info("Contribuable créé avec succès: ID={}, NIF={}", savedTaxPayer.getTaxPayerNo(), savedTaxPayer.getNif());
        return taxPayerMapper.toTaxPayerResponseDTO(savedTaxPayer);
    }

    /**
     * Récupère un contribuable par son ID (Long).
     * @return TaxPayerDTO.
     * @throws TaxPayerNotFoundException Si non trouvé.
     */
    @Override
    @Transactional(readOnly = true)
    public TaxPayerResponseDTO getTaxPayerById(Long id) {
        Assert.notNull(id, "L'ID du contribuable ne peut pas être null.");
        logger.debug("Recherche de contribuable par ID: {}", id);
        TaxPayer taxPayer = taxPayerRepository.findById(id)
                .orElseThrow(() -> new TaxPayerNotFoundException("Contribuable non trouvé avec le taxPayerNo : " + id));
        return taxPayerMapper.toTaxPayerResponseDTO(taxPayer);
    }

    @Override
    @Transactional(readOnly = true)
    public TaxPayer getTaxPayerEntityById(Long id) {
        Assert.notNull(id, "L'ID du contribuable ne peut pas être null.");
        logger.debug("Recherche de contribuable par ID: {}", id);
        TaxPayer taxPayer = taxPayerRepository.findById(id)
                .orElseThrow(() -> new TaxPayerNotFoundException("Contribuable non trouvé avec le taxPayerNo : " + id));
        return taxPayer;
    }

    /**
     * Récupère un contribuable par son NIF (insensible à la casse).
     * @return TaxPayerDTO.
     * @throws TaxPayerNotFoundException Si non trouvé.
     */
    @Override
    @Transactional(readOnly = true)
    public TaxPayerResponseDTO getTaxPayerByNif(String nif) {
        Assert.hasText(nif, "Le NIF de recherche ne peut pas être vide.");
        logger.debug("Recherche de contribuable par NIF: {}", nif);
        TaxPayer taxPayer = taxPayerRepository.findByNif(nif)
                .orElseThrow(() -> new TaxPayerNotFoundException("Contribuable non trouvé avec l'identifiant fiscal (NIF) : " + nif));
        return taxPayerMapper.toTaxPayerResponseDTO(taxPayer);
    }

    @Override
    @Transactional(readOnly = true)
    public TaxPayer getTaxPayerEntityByNif(String nif) {
        Assert.hasText(nif, "Le NIF de recherche ne peut pas être vide.");
        logger.debug("Recherche de contribuable par NIF: {}", nif);
        TaxPayer taxPayer = taxPayerRepository.findByNif(nif)
                .orElseThrow(() -> new TaxPayerNotFoundException("Contribuable non trouvé avec l'identifiant fiscal (NIF) : " + nif));
        return taxPayer;
    }

    @Override
    @Transactional(readOnly = true)
    public TaxPayer getTaxPayerByUsername(String username) {
        return taxPayerRepository.findByUser_Username(username)
                .orElseThrow(() -> new TaxPayerNotFoundException("TaxPayer non trouvé pour l'utilisateur: " + username));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TaxPayer> findTaxPayerByUsername(String username) {
        return taxPayerRepository.findByUser_Username(username);
    }

    /**
     * Récupère tous les contribuables.
     * @return Liste des TaxPayer DTO.
     */
    @Override
    @Transactional(readOnly = true)
    public List<TaxPayerResponseDTO> getAllTaxPayers() {
        logger.debug("Récupération de tous les contribuables.");
        List<TaxPayer> taxPayers = taxPayerRepository.findAll();
        return taxPayerMapper.toTaxPayerResponseDTOList(taxPayers);
    }

    /**
     * Met à jour les champs modifiables d'un contribuable existant.
     * Les champs non présents dans le DTO ou null ne sont pas modifiés.
     * NIF et RegistrationDate sont considérés immuables ici.
     * @param id L'ID du contribuable à mettre à jour.
     * @param dto DTO contenant les données de mise à jour.
     * @return TaxPayerDTO mise à jour.
     * @throws TaxPayerNotFoundException Si l'ID n'existe pas.
     */
    @Override
    @Transactional
    public TaxPayerResponseDTO updateTaxPayer(Long id, TaxPayerUpdateDTO dto) {
        Assert.notNull(id, "L'ID du contribuable pour la mise à jour ne peut pas être null.");
        Assert.notNull(dto, "TaxPayerUpdateDTO ne peut pas être null.");
        logger.debug("Tentative de mise à jour du contribuable ID: {}", id);

        // Récupère l'entité managée
        TaxPayer existingTaxPayer = getTaxPayerEntityById(id);

        // Applique les mises à jour simples avec le mapper
        taxPayerMapper.updateTaxPayerFromDto(dto, existingTaxPayer);

        // Sauvegarde (pas strictement nécessaire mais bonne pratique)
        TaxPayer savedTaxPayer = taxPayerRepository.save(existingTaxPayer);
        logger.info("Contribuable mis à jour avec succès: ID={}", savedTaxPayer.getTaxPayerNo());
        return taxPayerMapper.toTaxPayerResponseDTO(savedTaxPayer);
    }

    /**
     * Supprime un contribuable par son ID (Long).
     * Vérifie l'utilisation avant suppression.
     * @throws TaxPayerNotFoundException Si non trouvé.
     * @throws TaxPayerInUseException Si le contribuable est utilisé.
     */
    @Override
    @Transactional
    public void deleteTaxPayerById(Long id) {
        Assert.notNull(id, "L'ID pour la suppression ne peut pas être null.");
        logger.debug("Tentative de suppression du contribuable ID: {}", id);

        if (!taxPayerRepository.existsById(id)) {
            logger.warn("Contribuable non trouvé lors de la tentative de suppression par ID: {}", id);
            throw new TaxPayerNotFoundException("Impossible de supprimer : contribuable non trouvé avec le taxPayerNo : " + id);
        }

        // VÉRIFICATION PROACTIVE D'UTILISATION
        checkIfTaxPayerIsInUse(id);

        try {
            taxPayerRepository.deleteById(id);
            logger.info("Contribuable ID: {} supprimé avec succès.", id);
        } catch (DataIntegrityViolationException e) {
            logger.error("Erreur de contrainte d'intégrité lors de la suppression du contribuable ID {}: {}", id, e.getMessage());
            throw new TaxPayerInUseException("Impossible de supprimer le contribuable ID " + id + " en raison d'une violation de contrainte d'intégrité inattendue.", e);
        }
    }

    /**
     * Supprime un contribuable par son NIF.
     * Vérifie l'utilisation avant suppression.
     * @param nif Le NIF du contribuable à supprimer.
     * @throws TaxPayerNotFoundException Si non trouvé.
     * @throws TaxPayerInUseException Si le contribuable est utilisé.
     */
    @Override
    @Transactional
    public void deleteTaxPayerByNif(String nif) {
        Assert.hasText(nif, "Le NIF pour la suppression ne peut pas être vide.");
        logger.debug("Tentative de suppression du contribuable par NIF: {}", nif);

        TaxPayer taxPayer = taxPayerRepository.findByNif(nif)
                .orElseThrow(() -> new TaxPayerNotFoundException("Contribuable non trouvé avec l'identifiant fiscal (NIF) : " + nif));
                
        Long taxPayerId = taxPayer.getTaxPayerNo();

        // VÉRIFICATION PROACTIVE D'UTILISATION
        checkIfTaxPayerIsInUse(taxPayerId);

        try {
            taxPayerRepository.delete(taxPayer);
            logger.info("Contribuable NIF: {} (ID: {}) supprimé avec succès.", nif, taxPayerId);
        } catch (DataIntegrityViolationException e) {
            logger.error("Erreur de contrainte d'intégrité inattendue lors de la suppression du contribuable NIF {}: {}", nif, e.getMessage());
            throw new TaxPayerInUseException("Impossible de supprimer le contribuable avec NIF " + nif + " en raison d'une violation de contrainte d'intégrité inattendue.", e);
        }
    }

    /**
     * Recherche les contribuables par date d'inscription.
     * @return Liste des TaxPayer DTO.
     */
    @Override
    @Transactional(readOnly = true)
    public List<TaxPayerResponseDTO> findTaxPayersByRegistrationDate(LocalDate registrationDate) {
        Assert.notNull(registrationDate, "La date d'inscription de recherche ne peut pas être nulle.");
        logger.debug("Recherche des contribuables par date d'inscription: {}", registrationDate);
        List<TaxPayer> taxPayers = taxPayerRepository.findByRegistrationDate(registrationDate);
        return taxPayerMapper.toTaxPayerResponseDTOList(taxPayers);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxPayerResponseDTO> findTaxPayersByEntityType(EntityType entityType) {
        Assert.notNull(entityType, "Le type d'entité de recherche ne peut pas être nul.");
        logger.debug("Recherche des contribuables par type d'entité: {}", entityType);
        List<TaxPayer> taxPayers = taxPayerRepository.findByEntityType(entityType);
        return taxPayerMapper.toTaxPayerResponseDTOList(taxPayers);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxPayerResponseDTO> findTaxPayersByEstSalarie(boolean estSalarie) {
        logger.debug("Recherche des contribuables par statut 'est salarié': {}", estSalarie);
        List<TaxPayer> taxPayers = taxPayerRepository.findByEstSalarie(estSalarie);
        return taxPayerMapper.toTaxPayerResponseDTOList(taxPayers);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxPayerResponseDTO> findTaxPayersByRegimeFiscal(RegimeFiscal regimeFiscal) {
        // regimeFiscal peut être null, la recherche findByRegimeFiscal devrait gérer cela.
        logger.debug("Recherche des contribuables par régime fiscal: {}", regimeFiscal);
        List<TaxPayer> taxPayers = taxPayerRepository.findByRegimeFiscal(regimeFiscal);
        return taxPayerMapper.toTaxPayerResponseDTOList(taxPayers);
    }

    /**
     * Méthode helper pour vérifier si un contribuable est référencé.
     * @param taxPayerId ID du contribuable.
     * @throws TaxPayerInUseException si utilisé.
     */
    private void checkIfTaxPayerIsInUse(Long taxPayerId) {
        boolean inUseByAssessment = assessmentRepository.existsByTaxPayer_TaxPayerNo(taxPayerId);
        boolean inUseByTaxCalculationData = taxCalculationDataRepository.existsByTaxPayer_TaxPayerNo(taxPayerId);

        if (inUseByAssessment || inUseByTaxCalculationData) {
            StringBuilder usageDetails = new StringBuilder();
            if (inUseByAssessment) usageDetails.append("Assessments, ");
            if (inUseByTaxCalculationData) usageDetails.append("TaxCalculationData, ");
            String details = usageDetails.substring(0, Math.max(0, usageDetails.length() - 2));

            logger.warn("Tentative de suppression du contribuable ID {}, mais il est utilisé par : {}.", taxPayerId, details);
            throw new TaxPayerInUseException("Impossible de supprimer le contribuable ID " + taxPayerId + " car il est actuellement utilisé par : " + details + ".");
        }
    }

    /**
     * Méthode helper pour Spring Security's @PreAuthorize.
     * Vérifie si l'utilisateur authentifié est le propriétaire du contribuable par son ID.
     * Cette méthode doit être PUBLIQUE pour être accessible par SpEL.
     * @param taxPayerId L'ID du contribuable à vérifier.
     * @param username Le nom d'utilisateur de l'utilisateur authentifié.
     * @return true si l'utilisateur est le propriétaire, false sinon.
     */
    @Transactional(readOnly = true) // Add this!
    public boolean isOwner(Long taxPayerId, String username) {
        if (taxPayerId == null || username == null) {
            logger.warn("isOwner called with null parameters: taxPayerId={}, username={}", taxPayerId, username);
            return false;
        }

        return taxPayerRepository.findById(taxPayerId)
                .map(TaxPayer::getUser)
                .map(User::getUsername)
                .map(u -> u.equalsIgnoreCase(username))
                .orElse(false);
    }

    /**
     * Méthode helper pour Spring Security's @PreAuthorize.
     * Vérifie si l'utilisateur authentifié est le propriétaire du contribuable par son NIF.
     * Cette méthode doit être PUBLIQUE pour être accessible par SpEL.
     * @param nif Le NIF du contribuable à vérifier.
     * @param username Le nom d'utilisateur de l'utilisateur authentifié.
     * @return true si l'utilisateur est le propriétaire, false sinon.
     */
    @Transactional(readOnly = true) // Add this!
    public boolean isOwnerByNif(String nif, String username) {
        if (nif == null || nif.isBlank() || username == null) {
            logger.warn("isOwnerByNif called with null/empty parameters: nif={}, username={}", nif, username);
            return false;
        }

        return taxPayerRepository.findByNif(nif)
                .map(TaxPayer::getUser)
                .map(User::getUsername)
                .map(u -> u.equalsIgnoreCase(username))
                .orElse(false);
    }
}