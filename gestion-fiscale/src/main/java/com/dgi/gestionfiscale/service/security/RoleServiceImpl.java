package com.dgi.gestionfiscale.service.security;

// Exceptions
import com.dgi.gestionfiscale.exception.alreadyexist.RoleAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.RoleInUseException;
import com.dgi.gestionfiscale.exception.notfound.RoleNotFoundException;

// Model, DTO, Mappper
import com.dgi.gestionfiscale.model.Role;
import com.dgi.gestionfiscale.dto.role.RoleCreateDTO;
import com.dgi.gestionfiscale.dto.role.RoleResponseDTO;
import com.dgi.gestionfiscale.dto.role.RoleUpdateDTO;
import com.dgi.gestionfiscale.mapper.RoleMapper;

// Repositories
import com.dgi.gestionfiscale.repository.RoleRepository;
import com.dgi.gestionfiscale.repository.UserRepository;

// Spring et autres
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private static final Logger logger = LoggerFactory.getLogger(RoleServiceImpl.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final RoleMapper roleMapper;

    @Override
    @Transactional
    public RoleResponseDTO createRole(RoleCreateDTO dto) {
        Assert.notNull(dto, "RoleCreateDTO ne peut pas être null.");
        Assert.hasText(dto.getRoleName(), "Le nom du rôle ne peut pas être vide.");
        logger.debug("Tentative de création de rôle: {}", dto.getRoleName());

        roleRepository.findByRoleNameIgnoreCase(dto.getRoleName()).ifPresent(existing -> {
            logger.warn("Conflit lors de la création du rôle '{}'", dto.getRoleName());
            throw new RoleAlreadyExistsException("Un rôle avec le nom '" + dto.getRoleName() + "' existe déjà.");
        });

        Role role = roleMapper.toRole(dto);
        Role savedRole = roleRepository.save(role);
        logger.info("Rôle créé avec succès: ID={}, Nom={}", savedRole.getRoleId(), savedRole.getRoleName());
        return roleMapper.toRoleResponseDTO(savedRole);
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponseDTO getRoleById(Integer id) {
        Assert.notNull(id, "L'ID de recherche ne peut pas être null.");
        logger.debug("Recherche de rôle par ID: {}", id);
        Role role= roleRepository.findById(id)
                    .orElseThrow(() -> new RoleNotFoundException("Rôle non trouvé avec le roleId : " + id));
        return roleMapper.toRoleResponseDTO(role);
    }

    @Override
    @Transactional(readOnly = true)
    public Role getRoleEntityById(Integer id) {
        Assert.notNull(id, "L'ID de recherche ne peut pas être null.");
        logger.debug("Recherche de rôle par ID: {}", id);
        Role role= roleRepository.findById(id)
                    .orElseThrow(() -> new RoleNotFoundException("Rôle non trouvé avec le roleId : " + id));
        return role;
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponseDTO getRoleByName(String roleName) {
        Assert.hasText(roleName, "Le nom du rôle de recherche ne peut pas être vide.");
        logger.debug("Recherche de rôle par nom (IgnoreCase): {}", roleName);
        Role role = roleRepository.findByRoleNameIgnoreCase(roleName)
                .orElseThrow(() -> new RoleNotFoundException("Rôle non trouvé avec le nom : " + roleName));
        return roleMapper.toRoleResponseDTO(role);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponseDTO> getAllRoles() {
        logger.debug("Récupération de tous les rôles.");
        List<Role> roles = roleRepository.findAll();
        return roleMapper.toRoleResponseDTOList(roles);
    }

    @Override
    @Transactional
    public RoleResponseDTO updateRole(Integer id, RoleUpdateDTO dto) {
        Assert.notNull(id, "L'ID du rôle pour la mise à jour ne peut pas être null.");
        Assert.notNull(dto, "RoleUpdateDTO ne peut pas être null.");
        Assert.hasText(dto.getRoleName(), "Le nom du rôle dans RoleUpdateDTO ne peut pas être vide.");
        logger.debug("Tentative de mise à jour du rôle ID: {}", id);

        Role existingRole = getRoleEntityById(id);

        String newRoleName = dto.getRoleName();

        if (!newRoleName.equalsIgnoreCase(existingRole.getRoleName())) {
            logger.debug("Le nom du rôle ID {} change. Vérification de conflit pour '{}'.", id, newRoleName);
            roleRepository.findByRoleNameIgnoreCase(newRoleName).ifPresent(another -> {
                if (!another.getRoleId().equals(id)) {
                    logger.warn("Conflit MAJ Rôle ID {}: nom '{}' existe déjà pour ID {}", id, newRoleName, another.getRoleId());
                    throw new RoleAlreadyExistsException("Un autre rôle avec le nom '" + newRoleName + "' existe déjà.");
                }
            });
            // Si d'autres champs étaient dans RoleUpdateDTO, roleMapper.updateRoleFromDto(dto, existingRole); serait utilisé ici.
            existingRole.setRoleName(newRoleName);
        } else {
            logger.debug("Le nom du rôle ID {} ({}) n'a pas changé.", id, existingRole.getRoleName());
        }

        Role savedRole = roleRepository.save(existingRole);
        logger.info("Rôle mis à jour avec succès: ID={}", savedRole.getRoleId());
        return roleMapper.toRoleResponseDTO(savedRole);
    }

    @Override
    @Transactional
    public void deleteRole(Integer id) {
        logger.debug("Tentative de suppression du rôle ID: {}", id);
        Assert.notNull(id, "L'ID pour la suppression ne peut pas être null.");

        if (!roleRepository.existsById(id)) {
            logger.warn("Rôle non trouvé lors de la tentative de suppression par ID: {}", id);
            throw new RoleNotFoundException("Impossible de supprimer : rôle non trouvé avec le roleId : " + id);
        }
        checkIfRoleIsInUse(id);
        try {
            roleRepository.deleteById(id);
            logger.info("Rôle ID: {} supprimé avec succès.", id);
        } catch (DataIntegrityViolationException e) {
            logger.error("Erreur de contrainte d'intégrité lors de la suppression du rôle ID {}: {}", id, e.getMessage());
            throw new RoleInUseException("Impossible de supprimer le rôle ID " + id + " en raison d'une violation de contrainte d'intégrité.", e);
        }
    }

    private void checkIfRoleIsInUse(Integer roleId) {
        if (userRepository.existsByRole_RoleId(roleId)) {
            logger.warn("Tentative de suppression du rôle ID {}, mais il est utilisé par des utilisateurs.", roleId);
            throw new RoleInUseException("Impossible de supprimer le rôle ID " + roleId + " car il est actuellement assigné à un ou plusieurs utilisateurs.");
        }
    }
}