package com.dgi.gestionfiscale.mapper;

import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationResultCreateDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationResultResponseDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationResultUpdateDTO;
import com.dgi.gestionfiscale.model.TaxCalculationResult;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", 
        uses = {
            TaxCalculationDataMapper.class, 
            TaxRuleChangeMapper.class, 
            CalcStatusMapper.class
        }, 
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TaxCalculationResultMapper {

    // --- DTO -> Entité ---
    @Mapping(target = "resultId", ignore = true)
    @Mapping(target = "taxCalculationData", ignore = true) // Sera défini manuellement dans le service via taxCalculationDataId
    @Mapping(target = "appliedRateRule", ignore = true)    // Sera défini manuellement dans le service via appliedRateRuleId
    @Mapping(target = "calcStatus", ignore = true)         // Sera défini manuellement dans le service via calcStatusId
    @Mapping(target = "calculationDatetime", ignore = true) // Auto-généré par @CreationTimestamp sur ce champ
    @Mapping(target = "dateCreation", ignore = true)        // Auto-généré
    @Mapping(target = "dateModification", ignore = true)    // Auto-généré
    TaxCalculationResult toTaxCalculationResult(TaxCalculationResultCreateDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "resultId", ignore = true)
    @Mapping(target = "taxCalculationData", ignore = true) // Non modifiable via ce DTO
    @Mapping(target = "appliedRateRule", ignore = true)    // Géré manuellement si l'ID change
    @Mapping(target = "calcStatus", ignore = true)         // Géré manuellement si l'ID change
    @Mapping(target = "calculationDatetime", ignore = true) // Non modifiable
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    void updateTaxCalculationResultFromDto(TaxCalculationResultUpdateDTO dto, @MappingTarget TaxCalculationResult entity);


    // --- Entité -> DTO ---
    // MapStruct utilisera les mappers injectés pour les champs d'entités liées
    @Mapping(source = "taxCalculationData", target = "taxCalculationData")
    @Mapping(source = "appliedRateRule", target = "appliedRateRule")
    @Mapping(source = "calcStatus", target = "calcStatus")
    TaxCalculationResultResponseDTO toTaxCalculationResultResponseDTO(TaxCalculationResult entity);

    List<TaxCalculationResultResponseDTO> toTaxCalculationResultResponseDTOList(List<TaxCalculationResult> entities);
}