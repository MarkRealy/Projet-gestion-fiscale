package com.dgi.gestionfiscale.mapper;

import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationDataCreateDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationDataResponseDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationDataUpdateDTO;
import com.dgi.gestionfiscale.model.TaxCalculationData;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", 
        uses = {TaxPayerMapper.class, TaxTypeMapper.class, TaxPeriodMapper.class}, 
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TaxCalculationDataMapper {

    // --- DTO -> Entité ---
    @Mapping(target = "calculationId", ignore = true)
    @Mapping(target = "taxPayer", ignore = true)    
    @Mapping(target = "taxType", ignore = true)     
    @Mapping(target = "taxPeriod", ignore = true)   
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    // Les champs comme chiffreAffaire, depenses, calculationDate seront mappés directement si les noms correspondent.
    // Le DTO TaxCalculationDataCreateDTO a taxPayerNo, taxTypeNo, taxPeriodNo, mais ils ne sont pas
    // mappés directement aux objets TaxPayer, TaxType, TaxPeriod par cette méthode.
    TaxCalculationData toTaxCalculationData(TaxCalculationDataCreateDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "calculationId", ignore = true)
    @Mapping(target = "taxPayer", ignore = true)
    @Mapping(target = "taxType", ignore = true)
    @Mapping(target = "taxPeriod", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    void updateTaxCalculationDataFromDto(TaxCalculationDataUpdateDTO dto, @MappingTarget TaxCalculationData entity);


    // --- Entité -> DTO ---
    @Mapping(source = "taxPayer", target = "taxPayer")
    @Mapping(source = "taxType", target = "taxType")
    @Mapping(source = "taxPeriod", target = "taxPeriod")
    TaxCalculationDataResponseDTO toTaxCalculationDataResponseDTO(TaxCalculationData entity);

    List<TaxCalculationDataResponseDTO> toTaxCalculationDataResponseDTOList(List<TaxCalculationData> entities);
}