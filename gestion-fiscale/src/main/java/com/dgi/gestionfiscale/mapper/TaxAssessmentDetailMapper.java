package com.dgi.gestionfiscale.mapper;

import com.dgi.gestionfiscale.dto.assessment.TaxAssessmentDetailCreateDTO;
import com.dgi.gestionfiscale.dto.assessment.TaxAssessmentDetailResponseDTO;
import com.dgi.gestionfiscale.dto.assessment.TaxAssessmentDetailUpdateDTO;
import com.dgi.gestionfiscale.model.TaxAssessmentDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring",
        uses = {TaxTypeMapper.class, TaxCalculationResultMapper.class}, // Utilise les mappers pour les entités liées
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE) // Ignore les nulls lors de la mise à jour
public interface TaxAssessmentDetailMapper {

    // Mapper de DTO de création vers entité (pour la création de nouveaux détails)
    @Mapping(target = "assessmentDetailId", ignore = true)
    @Mapping(target = "assessment", ignore = true) // La liaison à l'Assessment parent est gérée dans le service
    @Mapping(target = "taxType", ignore = true) // Géré manuellement dans le service
    @Mapping(target = "taxCalculationResult", ignore = true) // Géré manuellement dans le service
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    @Mapping(target = "taxableBase", ignore = true)
    @Mapping(target = "appliedRate", ignore = true)
    @Mapping(target = "calculationDetailsJson", ignore = true)
    @Mapping(target = "calculatedAmount", ignore = true)
    TaxAssessmentDetail toTaxAssessmentDetail(TaxAssessmentDetailCreateDTO dto);

    // Mapper de l'entité vers le DTO de réponse
    @Mapping(source = "taxType", target = "taxType")
    @Mapping(source = "taxCalculationResult", target = "taxCalculationResult")
    TaxAssessmentDetailResponseDTO toTaxAssessmentDetailResponseDTO(TaxAssessmentDetail entity);

    // Mapper pour les listes d'entités vers des listes de DTOs de réponse
    List<TaxAssessmentDetailResponseDTO> toTaxAssessmentDetailResponseDTOList(List<TaxAssessmentDetail> entities);

    // Mapper de DTO de mise à jour vers entité (pour la mise à jour des champs existants)
    @Mapping(target = "assessmentDetailId", ignore = true)
    @Mapping(target = "assessment", ignore = true)
    @Mapping(target = "taxType", ignore = true)
    @Mapping(target = "taxCalculationResult", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    @Mapping(target = "taxableBase", ignore = true)
    @Mapping(target = "appliedRate", ignore = true)
    @Mapping(target = "calculationDetailsJson", ignore = true)
    @Mapping(target = "calculatedAmount", ignore = true)
    void updateTaxAssessmentDetailFromDto(TaxAssessmentDetailUpdateDTO dto, @MappingTarget TaxAssessmentDetail entity);
}