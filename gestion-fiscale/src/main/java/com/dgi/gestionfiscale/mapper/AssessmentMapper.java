package com.dgi.gestionfiscale.mapper;

import com.dgi.gestionfiscale.dto.assessment.AssessmentCreateDTO;
import com.dgi.gestionfiscale.dto.assessment.AssessmentResponseDTO;
import com.dgi.gestionfiscale.dto.assessment.AssessmentUpdateDTO;
import com.dgi.gestionfiscale.dto.assessment.TaxAssessmentDetailResponseDTO;
import com.dgi.gestionfiscale.model.Assessment;
import com.dgi.gestionfiscale.model.TaxAssessmentDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring",
        uses = {TaxPayerMapper.class, TaxPeriodMapper.class,
            TaxTypeMapper.class, TaxCalculationResultMapper.class, TaxAssessmentDetailMapper.class})
public interface AssessmentMapper {

    // Mapping de AssessmentCreateDTO vers Assessment (partiel, les détails sont traités dans le service)
    @Mapping(target = "assessNo", ignore = true)
    @Mapping(target = "taxPayer", ignore = true)
    @Mapping(target = "taxPeriod", ignore = true)
    @Mapping(target = "taxAssessmentDetails", ignore = true) // Les détails sont gérés manuellement dans le service
    @Mapping(target = "totalAmountToPay", ignore = true) // Calculé par le service
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    @Mapping(source = "declarationStatus", target = "declarationStatus")
    @Mapping(source = "paymentStatus", target = "paymentStatus")
    @Mapping(target = "paymentDate", ignore = true)
    Assessment toAssessment(AssessmentCreateDTO dto);

    // Mapping d'Assessment vers AssessmentResponseDTO
    @Mapping(source = "taxPayer", target = "taxPayer")
    @Mapping(source = "taxPeriod", target = "taxPeriod")
    @Mapping(source = "totalAmountToPay", target = "totalAmountToPay")
    @Mapping(source = "declarationStatus", target = "declarationStatus")
    @Mapping(source = "paymentStatus", target = "paymentStatus")
    AssessmentResponseDTO toAssessmentResponseDTO(Assessment assessment);

    List<AssessmentResponseDTO> toAssessmentResponseDTOList(List<Assessment> assessments);

    // Mise à jour d'un Assessment existant à partir d'un DTO de mise à jour
    @Mapping(target = "assessNo", ignore = true)
    @Mapping(target = "taxPayer", ignore = true)
    @Mapping(target = "taxPeriod", ignore = true)
    @Mapping(target = "taxAssessmentDetails", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    @Mapping(source = "totalAmountToPay", target = "totalAmountToPay")
    @Mapping(source = "declarationStatus", target = "declarationStatus")
    @Mapping(source = "paymentStatus", target = "paymentStatus")
    void updateAssessmentFromDto(AssessmentUpdateDTO dto, @MappingTarget Assessment entity);
}