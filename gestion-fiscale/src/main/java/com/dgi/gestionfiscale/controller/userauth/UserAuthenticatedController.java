package com.dgi.gestionfiscale.controller.userauth;

import com.dgi.gestionfiscale.dto.user.UserResponseDTO;
import com.dgi.gestionfiscale.dto.user.UserUpdateDTO;
import com.dgi.gestionfiscale.dto.user.ChangePasswordDTO;
import com.dgi.gestionfiscale.service.security.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users") // Base path for user-specific actions
public class UserAuthenticatedController {

    private static final Logger logger = LoggerFactory.getLogger(UserAuthenticatedController.class);
    private final UserService userService;

    @Autowired
    public UserAuthenticatedController(UserService userService) {
        this.userService = userService;
    }

    // --- Endpoint pour récupérer les informations de l'utilisateur connecté ---
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()") // Seul un utilisateur authentifié peut accéder à ses propres infos
    public ResponseEntity<UserResponseDTO> getAuthenticatedUser() {
        // La méthode getUserEntityById dans le service peut être utilisée ou une nouvelle méthode getAuthenticatedUserResponseDTO
        UserResponseDTO userResponse = userService.getUserById(userService.getAuthenticatedUserEntity().getUserId());
        logger.debug("Informations de l'utilisateur connecté récupérées : {}", userResponse.getUsername());
        return ResponseEntity.ok(userResponse);
    }

    // --- Endpoint pour permettre à l'utilisateur de modifier ses propres informations ---
    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponseDTO> updateAuthenticatedUser(@Valid @RequestBody UserUpdateDTO userDto) {
        Integer authenticatedUserId = userService.getAuthenticatedUserEntity().getUserId();
        // Le service updateUser gérera les permissions spécifiques pour l'auto-modification
        UserResponseDTO responseDto = userService.updateUser(authenticatedUserId, userDto);
        logger.info("L'utilisateur connecté (ID={}) a mis à jour ses informations.", authenticatedUserId);
        return ResponseEntity.ok(responseDto);
    }

    // --- Endpoint dédié au changement de mot de passe ---
    @PatchMapping("/me/change-password") // PATCH est plus sémantique pour une mise à jour partielle
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordDTO changePasswordDto) {
        userService.changeUserPassword(userService.getAuthenticatedUserEntity().getUserId(), changePasswordDto.getOldPassword(), changePasswordDto.getNewPassword());
        logger.info("Le mot de passe de l'utilisateur connecté a été modifié.");
        return ResponseEntity.noContent().build();
    }
}