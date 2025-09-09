package com.dgi.gestionfiscale.service.security;

import com.dgi.gestionfiscale.dto.role.RoleCreateDTO;
import com.dgi.gestionfiscale.dto.role.RoleResponseDTO;
import com.dgi.gestionfiscale.dto.role.RoleUpdateDTO;
import com.dgi.gestionfiscale.model.Role;
import java.util.List;

public interface RoleService {
    RoleResponseDTO createRole(RoleCreateDTO dto);
    RoleResponseDTO getRoleById(Integer id);
    Role getRoleEntityById(Integer id);
    RoleResponseDTO getRoleByName(String roleName);
    List<RoleResponseDTO> getAllRoles();
    RoleResponseDTO updateRole(Integer id, RoleUpdateDTO dto);
    void deleteRole(Integer id);
}