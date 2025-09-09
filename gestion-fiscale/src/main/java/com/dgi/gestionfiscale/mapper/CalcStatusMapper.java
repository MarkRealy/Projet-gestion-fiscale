package com.dgi.gestionfiscale.mapper;

import com.dgi.gestionfiscale.dto.calcstatus.CalcStatusCreateDTO;
import com.dgi.gestionfiscale.dto.calcstatus.CalcStatusResponseDTO;
import com.dgi.gestionfiscale.dto.calcstatus.CalcStatusUpdateDTO;
import com.dgi.gestionfiscale.model.CalcStatus;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CalcStatusMapper {

    // --- DTO -> Entité ---
    @Mapping(target = "calcStatusNo", ignore = true) // Auto-généré
    CalcStatus toCalcStatus(CalcStatusCreateDTO dto);

    // Pour la mise à jour, la description est le seul champ modifiable.
    // Le mapper peut directement copier cette propriété.
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "calcStatusNo", ignore = true)
    void updateCalcStatusFromDto(CalcStatusUpdateDTO dto, @MappingTarget CalcStatus entity);


    // --- Entité -> DTO ---
    CalcStatusResponseDTO toCalcStatusResponseDTO(CalcStatus entity);

    List<CalcStatusResponseDTO> toCalcStatusResponseDTOList(List<CalcStatus> entities);
}