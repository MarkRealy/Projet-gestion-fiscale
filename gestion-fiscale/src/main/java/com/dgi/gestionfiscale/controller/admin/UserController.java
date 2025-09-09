package com.dgi.gestionfiscale.controller.admin;

import com.dgi.gestionfiscale.dto.user.UserCreateDTO;
import com.dgi.gestionfiscale.dto.user.UserResponseDTO;
import com.dgi.gestionfiscale.dto.user.UserUpdateDTO;
import com.dgi.gestionfiscale.service.security.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/admin/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserCreateDTO userDto) {
        UserResponseDTO responseDto = userService.createUser(userDto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest().path("/{id}")
                .buildAndExpand(responseDto.getUserId()).toUri();
        logger.info("Utilisateur créé : ID={}", responseDto.getUserId());
        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Integer id) {
        UserResponseDTO responseDto = userService.getUserById(id);
        logger.debug("Utilisateur trouvé par ID : {}", id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/username")
    public ResponseEntity<UserResponseDTO> getUserByUsername(@RequestParam(name = "username") String username) {
        UserResponseDTO responseDto = userService.getUserByUsername(username);
        logger.debug("Utilisateur trouvé par username : {}", username);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/email")
    public ResponseEntity<UserResponseDTO> getUserByEmail(@RequestParam(name = "email") String email) {
        UserResponseDTO responseDto = userService.getUserByEmail(email);
        logger.debug("Utilisateur trouvé par email : {}", email);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        List<UserResponseDTO> dtoList = userService.getAllUsers();
        logger.info("Récupération de {} utilisateurs.", dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/by-role-name")
    public ResponseEntity<List<UserResponseDTO>> getUsersByRoleName(@RequestParam(name = "role-name") String roleName) {
        List<UserResponseDTO> dtoList = userService.getUsersByRoleName(roleName);
        logger.debug("Recherche d'utilisateurs pour le rôle '{}' terminée, {} trouvé(s).", roleName, dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(@PathVariable Integer id, @Valid @RequestBody UserUpdateDTO userDto) {
        UserResponseDTO responseDto = userService.updateUser(id, userDto);
        logger.info("Utilisateur mis à jour : ID={}", id);
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserById(@PathVariable Integer id) {
        userService.deleteUserById(id);
        logger.info("Utilisateur supprimé : ID={}", id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/username")
    public ResponseEntity<Void> deleteUserByUsername(@RequestParam(name = "username") String username) {
        userService.deleteUserByUsername(username);
        logger.info("Utilisateur supprimé : username={}", username);
        return ResponseEntity.noContent().build();
    }

    /**
     * Récupère les utilisateurs créés dans une plage de dates/heures.
     * Format attendu pour les dates/heures ISO 8601 (ex: ?start=2023-01-01T10:15:30&end=2025-05-19T05:50:00).
     */
    @GetMapping("/by-creation-date")
    public ResponseEntity<List<UserResponseDTO>> getUsersByDateCreationBetween(
        @RequestParam(name = "start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
        @RequestParam(name = "end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        List<UserResponseDTO> dtoList = userService.getUsersByDateCreationBetween(start, end);
        logger.debug("Recherche d'utilisateurs par date de création entre {} et {} terminée, {} trouvé(s).", start, end, dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    /**
     * Récupère les utilisateurs modifiés dans une plage de dates/heures.
     * Format attendu pour les dates/heures ISO 8601 (ex: ?start=2023-01-01T10:15:30&end=2025-05-19T05:50:00).
     */
    @GetMapping("/by-modification-date")
    public ResponseEntity<List<UserResponseDTO>> getUsersByDateModificationBetween(
        @RequestParam(name = "start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
        @RequestParam(name = "end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        List<UserResponseDTO> dtoList = userService.getUsersByDateModificationBetween(start, end);
        logger.debug("Recherche d'utilisateurs par date de modification entre {} et {} terminée, {} trouvé(s).", start, end, dtoList.size());
        return ResponseEntity.ok(dtoList);
    }
}