package com.dgi.gestionfiscale.mapper;

import com.dgi.gestionfiscale.dto.paymenttype.PaymentTypeCreateDTO;
import com.dgi.gestionfiscale.dto.paymenttype.PaymentTypeResponseDTO;
import com.dgi.gestionfiscale.dto.paymenttype.PaymentTypeUpdateDTO;
import com.dgi.gestionfiscale.model.PaymentType;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PaymentTypeMapper {

    @Mapping(target = "paymentTypeNo", ignore = true) // Auto-généré
    PaymentType toPaymentType(PaymentTypeCreateDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "paymentTypeNo", ignore = true)
    void updatePaymentTypeFromDto(PaymentTypeUpdateDTO dto, @MappingTarget PaymentType entity);

    PaymentTypeResponseDTO toPaymentTypeResponseDTO(PaymentType entity);

    List<PaymentTypeResponseDTO> toPaymentTypeResponseDTOList(List<PaymentType> entities);
}