package com.dgi.gestionfiscale.mapper;

import com.dgi.gestionfiscale.dto.admintask.AdminTaskCreateDTO;
import com.dgi.gestionfiscale.dto.admintask.AdminTaskUpdateDTO;
import com.dgi.gestionfiscale.dto.admintask.AdminTaskResponseDTO;
import com.dgi.gestionfiscale.model.AdminTask;
import com.dgi.gestionfiscale.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface AdminTaskMapper {

    @Mapping(target = "taskId", ignore = true)
    @Mapping(target = "user", source = "user") // Map the User entity explicitly
    @Mapping(target = "startTime", ignore = true)
    @Mapping(target = "endTime", ignore = true)
    @Mapping(target = "targetTableName", source = "dto.targetTableName")
    @Mapping(target = "targetRecordId", source = "dto.targetRecordId")
    AdminTask toAdminTask(AdminTaskCreateDTO dto, User user);

    @Mapping(target = "taskId", ignore = true)
    @Mapping(target = "user", ignore = true) // User reference should not be updated via AdminTaskUpdateDTO
    @Mapping(target = "startTime", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    @Mapping(target = "targetTableName", source = "dto.targetTableName")
    @Mapping(target = "targetRecordId", source = "dto.targetRecordId")
    void updateAdminTaskFromDto(AdminTaskUpdateDTO dto, @MappingTarget AdminTask entity);

    @Mapping(source = "user.userId", target = "userId")
    @Mapping(source = "user.username", target = "username")
    AdminTaskResponseDTO toAdminTaskResponseDTO(AdminTask adminTask);

    List<AdminTaskResponseDTO> toAdminTaskResponseDTOList(List<AdminTask> adminTasks);
}