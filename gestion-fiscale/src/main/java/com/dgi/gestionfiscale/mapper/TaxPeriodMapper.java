package com.dgi.gestionfiscale.mapper;

import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodCreateDTO;
import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodResponseDTO;
import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodUpdateDTO;
import com.dgi.gestionfiscale.model.TaxPeriod;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TaxPeriodMapper {

    // --- DTO -> Entité ---
    @Mapping(target = "taxPeriodNo", ignore = true) // Auto-généré
    TaxPeriod toTaxPeriod(TaxPeriodCreateDTO dto);

    // Pour la mise à jour, ignorer les nulls.
    // La logique de validation complexe (chevauchement, unicité si modifié) est dans le service.
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "taxPeriodNo", ignore = true)
    // Les champs tperYear, startDate, endDate seront mappés s'ils sont non nuls dans le DTO.
    // Le service gérera la logique de validation si ces champs changent.
    void updateTaxPeriodFromDto(TaxPeriodUpdateDTO dto, @MappingTarget TaxPeriod entity);


    // --- Entité -> DTO ---
    TaxPeriodResponseDTO toTaxPeriodResponseDTO(TaxPeriod entity);

    List<TaxPeriodResponseDTO> toTaxPeriodResponseDTOList(List<TaxPeriod> entities);
}