package com.dgi.gestionfiscale.mapper;

import com.dgi.gestionfiscale.dto.taxtype.TaxTypeCreateDTO;
import com.dgi.gestionfiscale.dto.taxtype.TaxTypeResponseDTO;
import com.dgi.gestionfiscale.dto.taxtype.TaxTypeUpdateDTO;
import com.dgi.gestionfiscale.model.TaxType;
import com.dgi.gestionfiscale.model.enums.PaymentScheduleType; // Pour le mapping de l'enum
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ValueMapping; // Pour mapper des enums String si besoin
import org.mapstruct.ValueMappings; // Pour mapper des enums String si besoin
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TaxTypeMapper {

    // --- DTO -> Entité ---
    @Mapping(target = "taxTypeNo", ignore = true)
    TaxType toTaxType(TaxTypeCreateDTO dto);

    // Pour la mise à jour, ignorer les nulls.
    // La logique de validation de taxTypeDesc (unicité si changé) est dans le service.
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "taxTypeNo", ignore = true)
    @Mapping(target = "taxTypeDesc", ignore = true) // Géré manuellement dans le service pour la validation d'unicité
    void updateTaxTypeFromDto(TaxTypeUpdateDTO dto, @MappingTarget TaxType entity);

    // --- Entité -> DTO ---
    TaxTypeResponseDTO toTaxTypeResponseDTO(TaxType entity);

    List<TaxTypeResponseDTO> toTaxTypeResponseDTOList(List<TaxType> entities);

    // MapStruct gère nativement le mapping Enum <-> Enum si les noms correspondent.
    default PaymentScheduleType mapPaymentScheduleType(String value) {
        if (value == null) return null;
        try {
            return PaymentScheduleType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null; 
        }
    }
}