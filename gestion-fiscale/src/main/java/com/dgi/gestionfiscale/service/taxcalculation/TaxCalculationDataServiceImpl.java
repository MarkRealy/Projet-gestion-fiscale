package com.dgi.gestionfiscale.service.taxcalculation;

// Exceptions
import com.dgi.gestionfiscale.exception.alreadyexist.TaxCalculationDataAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.TaxCalculationDataInUseException;
import com.dgi.gestionfiscale.exception.notfound.TaxCalculationDataNotFoundException;
// Models
import com.dgi.gestionfiscale.model.TaxCalculationData;
import com.dgi.gestionfiscale.model.TaxPayer;
import com.dgi.gestionfiscale.model.TaxPeriod;
import com.dgi.gestionfiscale.model.TaxType;
import com.dgi.gestionfiscale.model.User; // Import pour la méthode isOwner
// DTOs
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationDataCreateDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationDataUpdateDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationDataResponseDTO;
// Mapper
import com.dgi.gestionfiscale.mapper.TaxCalculationDataMapper;
// Repositories
import com.dgi.gestionfiscale.repository.TaxCalculationDataRepository;
import com.dgi.gestionfiscale.repository.TaxCalculationResultRepository;
// Services pour valider/récupérer les entités liées
import com.dgi.gestionfiscale.service.taxpayer.TaxPayerService;
import com.dgi.gestionfiscale.service.common.TaxTypeService;
import com.dgi.gestionfiscale.service.common.TaxPeriodService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class TaxCalculationDataServiceImpl implements TaxCalculationDataService {

    private static final Logger logger = LoggerFactory.getLogger(TaxCalculationDataServiceImpl.class);

    private final TaxCalculationDataRepository taxCalculationDataRepository;
    private final TaxPayerService taxPayerService;
    private final TaxTypeService taxTypeService;  
    private final TaxPeriodService taxPeriodService;
    private final TaxCalculationResultRepository taxCalculationResultRepository;
    private final TaxCalculationDataMapper taxCalculationDataMapper;

    @Override
    @Transactional
    public TaxCalculationDataResponseDTO createTaxCalculationData(TaxCalculationDataCreateDTO dto) {
        Assert.notNull(dto, "TaxCalculationDataCreateDTO ne peut pas être null.");
        Assert.notNull(dto.getTaxPayerNo(), "taxPayerNo ne peut pas être null.");
        Assert.notNull(dto.getTaxTypeNo(), "taxTypeNo ne peut pas être null.");
        Assert.notNull(dto.getTaxPeriodNo(), "taxPeriodNo ne peut pas être null.");
        logger.debug("Création de TaxCalculationData pour Contribuable ID: {}, Type ID: {}, Période ID: {}",
                dto.getTaxPayerNo(), dto.getTaxTypeNo(), dto.getTaxPeriodNo());

        // 1. Valider et récupérer les entités liées en appelant leur service getById
        // Ces appels lèveront une NotFoundException si l'entité n'existe pas.
        TaxPayer taxPayer = taxPayerService.getTaxPayerEntityById(dto.getTaxPayerNo());
        TaxType taxType = taxTypeService.getTaxTypeEntityById(dto.getTaxTypeNo());
        TaxPeriod taxPeriod = taxPeriodService.getTaxPeriodEntityById(dto.getTaxPeriodNo());

        // 2. Vérifier l'unicité de la combinaison métier
        taxCalculationDataRepository.findByTaxPayer_TaxPayerNoAndTaxType_TaxTypeNoAndTaxPeriod_TaxPeriodNo(
                dto.getTaxPayerNo(), dto.getTaxTypeNo(), dto.getTaxPeriodNo()
        ).ifPresent(existing -> {
            String errorMsg = String.format("Des données de calcul existent déjà pour le contribuable No %d, type d'impôt No %d, et période No %d (Calculation ID: %d)",
                    dto.getTaxPayerNo(), dto.getTaxTypeNo(), dto.getTaxPeriodNo(), existing.getCalculationId());
            logger.warn(errorMsg);
            throw new TaxCalculationDataAlreadyExistsException(errorMsg);
        });

        TaxCalculationData taxCalculationData = taxCalculationDataMapper.toTaxCalculationData(dto);
        taxCalculationData.setTaxPayer(taxPayer);
        taxCalculationData.setTaxType(taxType);
        taxCalculationData.setTaxPeriod(taxPeriod);

        if (dto.getCalculationDate() != null) {
            taxCalculationData.setCalculationDate(dto.getCalculationDate());
        } else {
            taxCalculationData.setCalculationDate(LocalDate.now()); // Valeur par défaut dans l'entité si non fourni
        }

        TaxCalculationData savedData = taxCalculationDataRepository.save(taxCalculationData);
        logger.info("TaxCalculationData créé avec succès. ID: {}", savedData.getCalculationId());
        return taxCalculationDataMapper.toTaxCalculationDataResponseDTO(savedData);
    }

    @Override
    @Transactional(readOnly = true)
    public TaxCalculationDataResponseDTO getTaxCalculationDataById(Integer id) {
        Assert.notNull(id, "L'ID de TaxCalculationData ne peut pas être null.");
        TaxCalculationData data = taxCalculationDataRepository.findById(id)
                .orElseThrow(() -> new TaxCalculationDataNotFoundException("Données de calcul fiscal non trouvées avec l'ID: " + id));
        return taxCalculationDataMapper.toTaxCalculationDataResponseDTO(data);
    }

    @Override
    @Transactional(readOnly = true)
    public TaxCalculationData getTaxCalculationDataEntityById(Integer id) {
        Assert.notNull(id, "L'ID de TaxCalculationData ne peut pas être null.");
        TaxCalculationData data = taxCalculationDataRepository.findById(id)
                .orElseThrow(() -> new TaxCalculationDataNotFoundException("Données de calcul fiscal non trouvées avec l'ID: " + id));
        return data;
    }

    @Override
    @Transactional(readOnly = true)
    public TaxCalculationDataResponseDTO findByBusinessKey(Long taxPayerNo, Integer taxTypeNo, Integer taxPeriodNo) {
        Assert.notNull(taxPayerNo, "taxPayerNo ne peut pas être null.");
        Assert.notNull(taxTypeNo, "taxTypeNo ne peut pas être null.");
        Assert.notNull(taxPeriodNo, "taxPeriodNo ne peut pas être null.");

        // Pour valider l'existence des TaxPayer, TaxType, TaxPeriod
        taxPayerService.getTaxPayerEntityById(taxPayerNo);
        taxTypeService.getTaxTypeEntityById(taxTypeNo);
        taxPeriodService.getTaxPeriodEntityById(taxPeriodNo);
            
        TaxCalculationData data = taxCalculationDataRepository.findByTaxPayer_TaxPayerNoAndTaxType_TaxTypeNoAndTaxPeriod_TaxPeriodNo(taxPayerNo, taxTypeNo, taxPeriodNo)
            .orElseThrow(() -> { // Déballe l'Optional, ou lève une exception si vide
            String errorMessage = String.format(
                "Données de calcul fiscal (TaxCalculationData) non trouvées pour la clé métier: Contribuable No %d, Type de Taxe No %d, Période de Taxe No %d",
                taxPayerNo, taxTypeNo, taxPeriodNo
            );
            logger.warn(errorMessage);
            return new TaxCalculationDataNotFoundException(errorMessage);
        });

        return taxCalculationDataMapper.toTaxCalculationDataResponseDTO(data);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxCalculationDataResponseDTO> getAllTaxCalculationData() {
        return taxCalculationDataMapper.toTaxCalculationDataResponseDTOList(
            taxCalculationDataRepository.findAll()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxCalculationDataResponseDTO> findByTaxPayerNo(Long taxPayerNo) {
        Assert.notNull(taxPayerNo, "L'ID du contribuable ne peut pas être null.");
        taxPayerService.getTaxPayerEntityById(taxPayerNo);
        return taxCalculationDataMapper.toTaxCalculationDataResponseDTOList(
            taxCalculationDataRepository.findByTaxPayer_TaxPayerNo(taxPayerNo)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxCalculationDataResponseDTO> findByTaxTypeNo(Integer taxTypeNo) {
        Assert.notNull(taxTypeNo, "L'ID du type d'impôt ne peut pas être null.");
        taxTypeService.getTaxTypeEntityById(taxTypeNo);
        return taxCalculationDataMapper.toTaxCalculationDataResponseDTOList(
            taxCalculationDataRepository.findByTaxType_TaxTypeNo(taxTypeNo)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxCalculationDataResponseDTO> findByTaxPeriodNo(Integer taxPeriodNo) {
        Assert.notNull(taxPeriodNo, "L'ID de la période fiscale ne peut pas être null.");
        taxPeriodService.getTaxPeriodEntityById(taxPeriodNo);
        return taxCalculationDataMapper.toTaxCalculationDataResponseDTOList(
            taxCalculationDataRepository.findByTaxPeriod_TaxPeriodNo(taxPeriodNo)
        );
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TaxCalculationDataResponseDTO> findByTaxPayerNoAndTaxPeriodNo(Long taxPayerNo, Integer taxPeriodNo) {
        Assert.notNull(taxPayerNo, "taxPayerNo ne peut pas être null.");
        Assert.notNull(taxPeriodNo, "taxPeriodNo ne peut pas être null.");
        taxPayerService.getTaxPayerEntityById(taxPayerNo);
        taxPeriodService.getTaxPeriodEntityById(taxPeriodNo);
        return taxCalculationDataMapper.toTaxCalculationDataResponseDTOList(
            taxCalculationDataRepository.findByTaxPayer_TaxPayerNoAndTaxPeriod_TaxPeriodNo(taxPayerNo, taxPeriodNo)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxCalculationDataResponseDTO> findByTaxTypeNoAndTaxPeriodNo(Integer taxTypeNo, Integer taxPeriodNo) {
        Assert.notNull(taxTypeNo, "taxTypeNo ne peut pas être null.");
        Assert.notNull(taxPeriodNo, "taxPeriodNo ne peut pas être null.");
        taxTypeService.getTaxTypeEntityById(taxTypeNo);
        taxPeriodService.getTaxPeriodEntityById(taxPeriodNo);
        return taxCalculationDataMapper.toTaxCalculationDataResponseDTOList(
            taxCalculationDataRepository.findByTaxType_TaxTypeNoAndTaxPeriod_TaxPeriodNo(taxTypeNo, taxPeriodNo)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxCalculationDataResponseDTO> findByCalculationDate(LocalDate calculationDate) {
        Assert.notNull(calculationDate, "La date de calcul ne peut pas être nulle.");
        return taxCalculationDataMapper.toTaxCalculationDataResponseDTOList(
            taxCalculationDataRepository.findByCalculationDate(calculationDate)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaxCalculationDataResponseDTO> findByCalculationDateBetween(LocalDate startDate, LocalDate endDate) {
        Assert.notNull(startDate, "La date de début ne peut pas être nulle.");
        Assert.notNull(endDate, "La date de fin ne peut pas être nulle.");
        Assert.isTrue(!endDate.isBefore(startDate), "La date de fin ne doit pas être antérieure à la date de début.");
        return taxCalculationDataMapper.toTaxCalculationDataResponseDTOList(
            taxCalculationDataRepository.findByCalculationDateBetween(startDate, endDate)
        );
    }

    @Override
    @Transactional
    public TaxCalculationDataResponseDTO updateTaxCalculationData(Integer id, TaxCalculationDataUpdateDTO dto) {
        Assert.notNull(id, "L'ID de TaxCalculationData pour la mise à jour ne peut pas être null.");
        Assert.notNull(dto, "TaxCalculationDataUpdateDTO ne peut pas être null.");

        TaxCalculationData existingData = getTaxCalculationDataEntityById(id);
        
        logger.debug("Mise à jour de TaxCalculationData ID: {}", id);

        taxCalculationDataMapper.updateTaxCalculationDataFromDto(dto, existingData);
        // dateModification sera mis à jour par @UpdateTimestamp de l'entité

        TaxCalculationData updatedData = taxCalculationDataRepository.save(existingData);
        logger.info("TaxCalculationData ID: {} mis à jour avec succès.", updatedData.getCalculationId());
        return taxCalculationDataMapper.toTaxCalculationDataResponseDTO(updatedData);
    }

    @Override
    @Transactional
    public void deleteTaxCalculationData(Integer id) {
        Assert.notNull(id, "L'ID de TaxCalculationData pour la suppression ne peut pas être null.");
        logger.debug("Tentative de suppression de TaxCalculationData ID: {}", id);

        if (!taxCalculationDataRepository.existsById(id)) {
            throw new TaxCalculationDataNotFoundException("Impossible de supprimer : Données de calcul fiscal non trouvées avec l'ID: " + id);
        }

        // VÉRIFICATION D'UTILISATION par TaxCalculationResult
        if (taxCalculationResultRepository.existsByTaxCalculationData_CalculationId(id)) {
            logger.warn("TaxCalculationData ID {} est utilisé par des TaxCalculationResult.", id);
            throw new TaxCalculationDataInUseException("Ces données de calcul (ID: " + id + ") sont utilisées par un résultat de calcul et ne peuvent pas être supprimées.");
        }

        try {
            taxCalculationDataRepository.deleteById(id);
            logger.info("TaxCalculationData ID: {} supprimé avec succès.", id);
        } catch (DataIntegrityViolationException e) {
            logger.error("Erreur d'intégrité lors de la suppression de TaxCalculationData ID {}: {}", id, e.getMessage());
            throw new TaxCalculationDataInUseException("Impossible de supprimer les données de calcul fiscal ID " + id + " en raison d'une violation de contrainte BDD.", e);
        }
    }

    // --- Méthode d'aide pour @PreAuthorize ---

    /**
     * Vérifie si l'utilisateur courant est le propriétaire des données de calcul fiscal.
     * Cette méthode est publique pour être appelée par SpEL dans @PreAuthorize.
     * @param calculationId L'ID des données de calcul fiscal.
     * @param currentUsername Le nom d'utilisateur de l'utilisateur actuellement authentifié.
     * @return true si l'utilisateur est le propriétaire, false sinon.
     */
    public boolean isOwner(Integer calculationId, String currentUsername) {
        return taxCalculationDataRepository.findById(calculationId)
                .map(TaxCalculationData::getTaxPayer) // Obtenez le contribuable associé aux données
                .map(TaxPayer::getUser) // Obtenez l'utilisateur associé au contribuable
                .map(User::getUsername) // Obtenez le nom d'utilisateur de cet utilisateur
                .map(username -> username.equalsIgnoreCase(currentUsername)) // Comparez avec le nom d'utilisateur courant
                .orElse(false); // Si une partie de la chaîne est nulle, ce n'est pas le propriétaire
    }
}