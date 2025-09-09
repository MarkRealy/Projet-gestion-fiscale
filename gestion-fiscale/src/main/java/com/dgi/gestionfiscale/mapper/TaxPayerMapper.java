package com.dgi.gestionfiscale.mapper;

import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerCreateDTO;
import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerResponseDTO;
import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerUpdateDTO;
import com.dgi.gestionfiscale.model.TaxPayer;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TaxPayerMapper {

    // --- DTO -> Entité ---
    // taxPayerNo est fourni dans le DTO de création
    TaxPayer toTaxPayer(TaxPayerCreateDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "taxPayerNo", ignore = true) // L'ID n'est pas modifié
    @Mapping(target = "nif", ignore = true) // Le NIF est non modifiable
    @Mapping(target = "registrationDate", ignore = true) // La date d'enregistrement est non modifiable
    void updateTaxPayerFromDto(TaxPayerUpdateDTO dto, @MappingTarget TaxPayer entity);


    // --- Entité -> DTO ---
    TaxPayerResponseDTO toTaxPayerResponseDTO(TaxPayer entity);

    List<TaxPayerResponseDTO> toTaxPayerResponseDTOList(List<TaxPayer> entities);
}