package com.dgi.gestionfiscale.mapper;

import com.dgi.gestionfiscale.dto.role.RoleCreateDTO;
import com.dgi.gestionfiscale.dto.role.RoleResponseDTO;
import com.dgi.gestionfiscale.dto.role.RoleUpdateDTO;
import com.dgi.gestionfiscale.model.Role;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RoleMapper {

    // --- DTO -> Entité ---

    @Mapping(target = "roleId", ignore = true) // Auto-généré
    Role toRole(RoleCreateDTO dto);

    //@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "roleId", ignore = true)
    //@Mapping(target = "roleName", ignore = true)
    void updateRoleFromDto(RoleUpdateDTO dto, @MappingTarget Role entity);


    // --- Entité -> DTO ---
    RoleResponseDTO toRoleResponseDTO(Role entity);

    List<RoleResponseDTO> toRoleResponseDTOList(List<Role> entities);
}