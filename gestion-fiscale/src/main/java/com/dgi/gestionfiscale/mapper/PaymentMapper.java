package com.dgi.gestionfiscale.mapper;

import com.dgi.gestionfiscale.dto.assessment.PaymentCreateDTO;
import com.dgi.gestionfiscale.dto.assessment.PaymentResponseDTO;
import com.dgi.gestionfiscale.dto.assessment.PaymentUpdateDTO;
import com.dgi.gestionfiscale.model.Payment;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring",
        uses = {
            AssessmentMapper.class, // Pour mapper Assessment Entity -> DTO
            PaymentTypeMapper.class, // Pour mapper PaymentType Entity -> DTO
            UserMapper.class // Pour mapper User Entity -> DTO
        },
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PaymentMapper {

    // --- DTO -> Entité ---
    @Mapping(target = "paymentId", ignore = true) // PK auto-générée
    @Mapping(target = "assessment", ignore = true) // Relation gérée manuellement dans le service via assessmentId
    @Mapping(target = "paymentType", ignore = true) // Relation gérée manuellement via paymentTypeId
    @Mapping(target = "user", ignore = true) // Relation gérée manuellement (utilisateur connecté)
    @Mapping(target = "dateCreation", ignore = true) // Auto-généré
    @Mapping(target = "dateModification", ignore = true) // Auto-généré
    Payment toPayment(PaymentCreateDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "paymentId", ignore = true) // PK non modifiable
    @Mapping(target = "assessment", ignore = true) // Relation non modifiable
    @Mapping(target = "paymentType", ignore = true) // Relation non modifiable via ce DTO générique
    @Mapping(target = "user", ignore = true) // Relation non modifiable via ce DTO générique
    @Mapping(target = "paymentDate", ignore = true) // Non modifiable via ce DTO générique
    @Mapping(target = "amountPaid", ignore = true) // Non modifiable via ce DTO générique
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    // Si referenceNo et notes sont Optional<String> dans le DTO Update,
    // MapStruct gère leur nullification si la méthode map(Optional<String> value) est définie ou si la stratégie le permet.
    void updatePaymentFromDto(PaymentUpdateDTO dto, @MappingTarget Payment entity);


    // --- Entité -> DTO ---
    // MapStruct utilisera les mappers injectés pour les champs d'entités liées
    @Mapping(source = "assessment", target = "assessment")
    @Mapping(source = "paymentType", target = "paymentType")
    @Mapping(source = "user", target = "user")
    PaymentResponseDTO toPaymentResponseDTO(Payment entity);

    List<PaymentResponseDTO> toPaymentResponseDTOList(List<Payment> entities);
}