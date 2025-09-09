package com.dgi.gestionfiscale.mapper;

// Model, DTOs
import com.dgi.gestionfiscale.dto.user.UserCreateDTO;
import com.dgi.gestionfiscale.dto.user.UserResponseDTO;
import com.dgi.gestionfiscale.dto.user.UserUpdateDTO;
import com.dgi.gestionfiscale.model.Role; // Import nécessaire pour le mapping du rôle
import com.dgi.gestionfiscale.model.User;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", uses = {RoleMapper.class}, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    // --- DTO -> Entité ---

    /**
     * Pour UserCreateDTO: roleId sera géré dans le service pour attacher l'entité Role.
     * Le mot de passe est copié tel quel (en clair), le service le hachera.
     */
    @Mapping(target = "userId", ignore = true) // L'ID sera généré par la BDD
    @Mapping(target = "role", ignore = true) // Le rôle sera défini manuellement dans le service après récupération par ID
    @Mapping(source = "password", target = "passwordHash") // Mapper le champ 'password' du DTO vers 'passwordHash' de l'entité
    @Mapping(target = "enabled", ignore = true) // Géré manuellement si besoin d'une logique spécifique à la création
    @Mapping(target = "accountExpired", ignore = true) // Initialisé par défaut
    @Mapping(target = "accountLocked", ignore = true) // Initialisé par défaut
    @Mapping(target = "credentialsExpired", ignore = true) // Initialisé par défaut
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    User toUser(UserCreateDTO dto);

    /**
     * Pour UserUpdateDTO: ignore les nulls, ne met à jour que les champs fournis.
     *Le mot de passe et le rôle sont gérés spécifiquement dans le service.
     * @param dto          Données de mise à jour (peuvent contenir des nulls).
     * @param existingUser L'entité User à mettre à jour (sera modifiée).
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "userId", ignore = true) // Ne pas mettre à jour l'ID
    @Mapping(target = "passwordHash", ignore = true) // Géré manuellement dans le service si password est dans DTO
    @Mapping(target = "role", ignore = true) // Géré manuellement dans le service si roleId est dans DTO
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    void updateUserFromDto(UserUpdateDTO dto, @MappingTarget User existingUser);


    // --- Entité -> DTO ---

    /**
     * Mappe User vers UserResponseDTO.
     * Récupère le nom du rôle à partir de l'objet Role imbriqué.
     * Ignore le passwordHash.
     */
    @Mapping(source = "role", target = "role") // Le champ 'role' de User (type Role) vers 'role' de UserResponseDTO (type RoleResponseDTO)
    UserResponseDTO toUserResponseDTO(User user);

    List<UserResponseDTO> toUserResponseDTOList(List<User> users);
}