package com.dgi.gestionfiscale.service.common;

// Imports Exceptions
import com.dgi.gestionfiscale.exception.alreadyexist.PaymentTypeAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.PaymentTypeInUseException;
import com.dgi.gestionfiscale.exception.notfound.PaymentTypeNotFoundException;
// Import Modèle
import com.dgi.gestionfiscale.model.PaymentType;
// Import DTOs
import com.dgi.gestionfiscale.dto.paymenttype.PaymentTypeCreateDTO;
import com.dgi.gestionfiscale.dto.paymenttype.PaymentTypeUpdateDTO;
import com.dgi.gestionfiscale.dto.paymenttype.PaymentTypeResponseDTO;
// Import Mapper
import com.dgi.gestionfiscale.mapper.PaymentTypeMapper;
// Import Repository
import com.dgi.gestionfiscale.repository.PaymentTypeRepository;
import com.dgi.gestionfiscale.repository.PaymentRepository;
// Imports Spring et autres
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import lombok.RequiredArgsConstructor;

import java.util.List;
// Imports Logging
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class PaymentTypeServiceImpl implements PaymentTypeService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentTypeServiceImpl.class);

    private final PaymentTypeRepository paymentTypeRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentTypeMapper paymentTypeMapper;

    private static final int MAX_PAYMENT_TYPE_DESC_LENGTH = 100;

    /**
     * Crée un nouveau type de paiement à partir d'un DTO.
     * @param dto DTO contenant les données de création.
     * @return PaymentType DTO persistée.
     * @throws PaymentTypeAlreadyExistsException Si la description existe déjà (insensible à la casse).
     */
    @Override
    @Transactional
    public PaymentTypeResponseDTO createPaymentType(PaymentTypeCreateDTO dto) {
        Assert.notNull(dto, "PaymentTypeCreateDTO ne peut pas être null.");
        validatePaymentTypeDescriptionFormat(dto.getPaymentTypeDesc(), null);
        logger.debug("Tentative de création de type de paiement: {}", dto.getPaymentTypeDesc());


        // Vérification unicité Description (IgnoreCase)
        paymentTypeRepository.findByPaymentTypeDescIgnoreCase(dto.getPaymentTypeDesc()).ifPresent(existing -> {
            logger.warn("Conflit lors de la création du type de paiement '{}'", dto.getPaymentTypeDesc());
            throw new PaymentTypeAlreadyExistsException("Un type de paiement avec la description '" + dto.getPaymentTypeDesc() + "' existe déjà.");
        });

        PaymentType paymentType = paymentTypeMapper.toPaymentType(dto);

        PaymentType savedPaymentType = paymentTypeRepository.save(paymentType);
        logger.info("Type de paiement créé avec succès: ID={}, Description={}", savedPaymentType.getPaymentTypeNo(), savedPaymentType.getPaymentTypeDesc());
        return paymentTypeMapper.toPaymentTypeResponseDTO(savedPaymentType);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentTypeResponseDTO getPaymentTypeById(Integer id) {
        Assert.notNull(id, "L'ID du type de paiement ne peut pas être null.");
        logger.debug("Recherche de type de paiement par ID: {}", id);
        PaymentType paymentType = paymentTypeRepository.findById(id)
                .orElseThrow(() -> new PaymentTypeNotFoundException("Type de paiement non trouvé avec l'ID : " + id));
        return paymentTypeMapper.toPaymentTypeResponseDTO(paymentType);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentType getPaymentTypeEntityById(Integer id) {
        Assert.notNull(id, "L'ID du type de paiement ne peut pas être null.");
        logger.debug("Recherche de type de paiement par ID: {}", id);
        PaymentType paymentType = paymentTypeRepository.findById(id)
                .orElseThrow(() -> new PaymentTypeNotFoundException("Type de paiement non trouvé avec l'ID : " + id));
        return paymentType;
    }

    /**
     * Récupère un type de paiement par sa description (insensible à la casse).
     */
    @Override
    @Transactional(readOnly = true)
    public PaymentTypeResponseDTO getPaymentTypeByDescription(String description) {
        validatePaymentTypeDescriptionFormat(description, null); // Valide la description
        logger.debug("Recherche de type de paiement par description (IgnoreCase): {}", description);
        PaymentType paymentType = paymentTypeRepository.findByPaymentTypeDescIgnoreCase(description)
                .orElseThrow(() -> new PaymentTypeNotFoundException("Type de paiement non trouvé avec la description : " + description));
        return paymentTypeMapper.toPaymentTypeResponseDTO(paymentType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentTypeResponseDTO> getAllPaymentTypes() {
        logger.debug("Récupération de tous les types de paiement.");
        List<PaymentType> paymentTypes = paymentTypeRepository.findAll();
        return paymentTypeMapper.toPaymentTypeResponseDTOList(paymentTypes);    }

    /**
     * Met à jour un type de paiement existant à partir d'un DTO.
     * @param id L'ID du type de paiement à mettre à jour.
     * @param dto DTO contenant la nouvelle description.
     * @return PaymentType DTO mise à jour.
     */
    @Override
    @Transactional
    public PaymentTypeResponseDTO updatePaymentType(Integer id, PaymentTypeUpdateDTO dto) {
        Assert.notNull(id, "L'ID du type de paiement pour la mise à jour ne peut pas être null.");
        Assert.notNull(dto, "PaymentTypeUpdateDTO ne peut pas être null.");
        validatePaymentTypeDescriptionFormat(dto.getPaymentTypeDesc(), id);
        logger.debug("Tentative de mise à jour du type de paiement ID: {}", id);

        PaymentType existingPaymentType = getPaymentTypeEntityById(id);
        String newDescription = dto.getPaymentTypeDesc();

        // Vérifie conflit seulement si la description change (IgnoreCase)
        if (!newDescription.equalsIgnoreCase(existingPaymentType.getPaymentTypeDesc())) {
            logger.debug("La description du type de paiement ID {} change. Vérification de conflit pour '{}'.", id, newDescription);
            paymentTypeRepository.findByPaymentTypeDescIgnoreCase(newDescription).ifPresent(another -> {
                if(!another.getPaymentTypeNo().equals(id)) { // Exclut l'entité actuelle
                    logger.warn("Conflit MAJ type paiement ID {}: desc '{}' existe déjà pour ID {}", id, newDescription, another.getPaymentTypeNo());
                    throw new PaymentTypeAlreadyExistsException("Un autre type de paiement avec la description '" + newDescription + "' existe déjà.");
                }
            });
            existingPaymentType.setPaymentTypeDesc(newDescription); // Appliquer le changement
        } else {
            logger.debug("La description du type de paiement ID {} n'a pas changé.", id);
        }

        PaymentType savedPaymentType = paymentTypeRepository.save(existingPaymentType);
        logger.info("Type de paiement mis à jour avec succès: ID={}", savedPaymentType.getPaymentTypeNo());
        return paymentTypeMapper.toPaymentTypeResponseDTO(savedPaymentType);
    }

    @Override
    @Transactional
    public void deletePaymentType(Integer id) {
        Assert.notNull(id, "L'ID pour la suppression ne peut pas être null.");
        logger.debug("Tentative de suppression du type de paiement ID: {}", id);

        if (!paymentTypeRepository.existsById(id)) {
            logger.warn("Type de paiement non trouvé lors de la tentative de suppression par ID: {}", id);
            throw new PaymentTypeNotFoundException("Impossible de supprimer : type de paiement non trouvé avec le paymentTypeNo : " + id);
        }

        checkIfPaymentTypeIsInUse(id);

        try {
            paymentTypeRepository.deleteById(id);
            logger.info("Type de paiement supprimé avec succès: ID={}", id);
        } catch (DataIntegrityViolationException e) {
            logger.error("Erreur de contrainte d'intégrité lors de la suppression du type de paiement ID {}: {}", id, e.getMessage());
            throw new PaymentTypeInUseException("Impossible de supprimer le type de paiement ID " + id + " en raison d'une violation de contrainte BDD.", e);
        }
    }

    /**
     * Valide le format et la longueur de la description du type de paiement.
     * @param description La description à valider.
     * @param idContext L'ID du type de paiement (pour le log en cas de mise à jour), null en cas de création.
     * @throws IllegalArgumentException si la validation échoue.
     */
    private void validatePaymentTypeDescriptionFormat(String description, Integer idContext) {
        Assert.hasText(description, "La description du type de paiement ne peut pas être vide.");

        if (description.length() > MAX_PAYMENT_TYPE_DESC_LENGTH) {
            String errorMessage = "La description du type de paiement ne peut pas dépasser " + MAX_PAYMENT_TYPE_DESC_LENGTH + " caractères.";
            String context = (idContext != null) ? "mise à jour ID " + idContext : "création";
            logger.warn("Validation échouée pour {} : {}", context, errorMessage);
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private void checkIfPaymentTypeIsInUse(Integer paymentTypeId) {
        if (paymentRepository.existsByPaymentType_PaymentTypeNo(paymentTypeId)) {
                logger.warn("Tentative de suppression du type de paiement ID {}, mais il est utilisé.", paymentTypeId);
                throw new PaymentTypeInUseException("Impossible de supprimer le type de paiement ID " + paymentTypeId + " car il est utilisé par un Payment.");
        }
        }
}