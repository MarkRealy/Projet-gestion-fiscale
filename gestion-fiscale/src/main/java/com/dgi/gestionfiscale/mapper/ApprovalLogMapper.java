package com.dgi.gestionfiscale.mapper;

import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogCreateDTO;
import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogUpdateDTO;
import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogResponseDTO;
import com.dgi.gestionfiscale.model.ApprovalLog;
import com.dgi.gestionfiscale.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface ApprovalLogMapper {

    @Mapping(target = "approvalId", ignore = true)
    @Mapping(target = "submittedByUser", source = "submittedByUser")
    @Mapping(target = "approvedByUser", ignore = true) // Set separately or later
    @Mapping(target = "submissionDate", ignore = true)
    @Mapping(target = "approvalDate", ignore = true) // Set separately
    @Mapping(target = "dateModification", ignore = true)
    ApprovalLog toApprovalLog(ApprovalLogCreateDTO dto, User submittedByUser);

    @Mapping(target = "approvalId", ignore = true)
    @Mapping(target = "tableName", ignore = true)
    @Mapping(target = "recordId", ignore = true)
    @Mapping(target = "actionDescription", ignore = true)
    @Mapping(target = "submittedByUser", ignore = true)
    @Mapping(target = "submissionDate", ignore = true)
    @Mapping(target = "approvedByUser", source = "approvedByUser")
    @Mapping(target = "dateModification", ignore = true)
    void updateApprovalLogFromDto(ApprovalLogUpdateDTO dto, @MappingTarget ApprovalLog entity, User approvedByUser);

    @Mapping(source = "submittedByUser.userId", target = "submittedByUserId")
    @Mapping(source = "submittedByUser.username", target = "submittedByUsername")
    @Mapping(source = "approvedByUser.userId", target = "approvedByUserId")
    @Mapping(source = "approvedByUser.username", target = "approvedByUsername")
    ApprovalLogResponseDTO toApprovalLogResponseDTO(ApprovalLog approvalLog);

    List<ApprovalLogResponseDTO> toApprovalLogResponseDTOList(List<ApprovalLog> approvalLogs);
}