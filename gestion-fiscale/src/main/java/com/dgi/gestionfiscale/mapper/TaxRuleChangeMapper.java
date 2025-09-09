package com.dgi.gestionfiscale.mapper;

import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeCreateDTO;
import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeResponseDTO;
import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeUpdateDTO;
import com.dgi.gestionfiscale.model.TaxRuleChange;
import com.dgi.gestionfiscale.model.TaxType; // Nécessaire pour le mapping source
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", 
        uses = {TaxTypeMapper.class}, // Indique à MapStruct d'utiliser TaxTypeMapper
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TaxRuleChangeMapper {

    // --- DTO -> Entité ---
    @Mapping(target = "ruleId", ignore = true) // Auto-généré
    @Mapping(target = "taxType", ignore = true) // Sera défini manuellement dans le service après récupération par taxTypeId
    TaxRuleChange toTaxRuleChange(TaxRuleChangeCreateDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "ruleId", ignore = true)
    @Mapping(target = "taxType", ignore = true) // Le TaxType est géré séparément dans le service si son ID change
    void updateTaxRuleChangeFromDto(TaxRuleChangeUpdateDTO dto, @MappingTarget TaxRuleChange entity);


    // --- Entité -> DTO ---
    // MapStruct utilisera TaxTypeMapper pour convertir TaxType en TaxTypeResponseDTO
    @Mapping(source = "taxType", target = "taxType") 
    TaxRuleChangeResponseDTO toTaxRuleChangeResponseDTO(TaxRuleChange entity);

    List<TaxRuleChangeResponseDTO> toTaxRuleChangeResponseDTOList(List<TaxRuleChange> entities);
}