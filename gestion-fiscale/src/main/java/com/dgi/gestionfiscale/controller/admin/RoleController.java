package com.dgi.gestionfiscale.controller.admin;

import com.dgi.gestionfiscale.dto.role.RoleCreateDTO;
import com.dgi.gestionfiscale.dto.role.RoleResponseDTO;
import com.dgi.gestionfiscale.dto.role.RoleUpdateDTO;
import com.dgi.gestionfiscale.service.security.RoleService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder; // Pour créer l'URI de la ressource créée

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/admin/roles")
public class RoleController {

    private static final Logger logger = LoggerFactory.getLogger(RoleController.class);
    private final RoleService roleService;

    @Autowired
    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping
    public ResponseEntity<RoleResponseDTO> createRole(@Valid @RequestBody RoleCreateDTO dto) {
        RoleResponseDTO responseDto = roleService.createRole(dto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.getRoleId())
                .toUri();
        logger.info("Rôle créé : ID={}", responseDto.getRoleId());
        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoleResponseDTO> getRoleById(@PathVariable Integer id) {
        RoleResponseDTO responseDto = roleService.getRoleById(id);
        logger.debug("Rôle trouvé par ID : {}", id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/name")
    public ResponseEntity<RoleResponseDTO> getRoleByName(@RequestParam(name = "role-name") String roleName) {
        RoleResponseDTO responseDto = roleService.getRoleByName(roleName);
        logger.debug("Rôle trouvé par nom : {}", roleName);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping
    public ResponseEntity<List<RoleResponseDTO>> getAllRoles() {
        List<RoleResponseDTO> dtoList = roleService.getAllRoles();
        logger.debug("Récupération de {} rôles.", dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoleResponseDTO> updateRole(@PathVariable Integer id, @Valid @RequestBody RoleUpdateDTO dto) {
        RoleResponseDTO responseDto = roleService.updateRole(id, dto);
        logger.info("Rôle mis à jour : ID={}", responseDto.getRoleId());
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(@PathVariable Integer id) {
        roleService.deleteRole(id);
        logger.info("Rôle supprimé : ID={}", id);
        return ResponseEntity.noContent().build();
    }
}