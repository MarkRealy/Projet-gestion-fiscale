package com.dgi.gestionfiscale.service.security;

import com.dgi.gestionfiscale.dto.user.UserCreateDTO;
import com.dgi.gestionfiscale.dto.user.UserResponseDTO;
import com.dgi.gestionfiscale.dto.user.UserUpdateDTO;
import java.util.List;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import com.dgi.gestionfiscale.model.User;


public interface UserService {
    UserResponseDTO createUser(UserCreateDTO userDto);
    UserResponseDTO getUserById(Integer id);
    User getUserEntityById(Integer id);
    UserResponseDTO getUserByUsername(String username);
    UserResponseDTO getUserByEmail(String email);
    List<UserResponseDTO> getAllUsers();
    List<UserResponseDTO> getUsersByRoleName(String roleName);
    UserResponseDTO updateUser(Integer id, UserUpdateDTO userDto);
    void deleteUserById(Integer id);
    void deleteUserByUsername(String username);

    /**
     * Récupère l'entité User de l'utilisateur actuellement authentifié.
     * @return L'entité User de l'utilisateur connecté.
     * @throws UserNotAuthenticatedException si aucun utilisateur n'est authentifié.
     * @throws UserNotFoundException si l'utilisateur authentifié n'est pas trouvé en base (incohérence).
     */
    User getAuthenticatedUserEntity();

    /**
     * Récupère les utilisateurs créés dans une plage de dates spécifiée.
     * @param start Date et heure de début de la plage (inclusive).
     * @param end Date et heure de fin de la plage (inclusive).
     * @return Liste des User DTO créés dans la plage.
     */
    List<UserResponseDTO> getUsersByDateCreationBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Récupère les utilisateurs modifiés dans une plage de dates spécifiée.
     * @param start Date et heure de début de la plage (inclusive).
     * @param end Date et heure de fin de la plage (inclusive).
     * @return Liste des User DTO modifiés dans la plage.
     */
    List<UserResponseDTO> getUsersByDateModificationBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Permet à un utilisateur de changer son propre mot de passe.
     * @param userId L'ID de l'utilisateur.
     * @param oldPassword L'ancien mot de passe (en clair).
     * @param newPassword Le nouveau mot de passe (en clair).
     */
    void changeUserPassword(Integer userId, String oldPassword, String newPassword);
}