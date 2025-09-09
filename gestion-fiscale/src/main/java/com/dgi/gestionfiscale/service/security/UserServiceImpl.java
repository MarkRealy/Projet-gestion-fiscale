package com.dgi.gestionfiscale.service.security;

// Imports Exceptions
import com.dgi.gestionfiscale.exception.alreadyexist.EmailAlreadyExistsException;
import com.dgi.gestionfiscale.exception.alreadyexist.UsernameAlreadyExistsException;
import com.dgi.gestionfiscale.exception.notfound.RoleNotFoundException;
import com.dgi.gestionfiscale.exception.notfound.UserNotFoundException;
import com.dgi.gestionfiscale.exception.inuse.UserInUseException;
import com.dgi.gestionfiscale.exception.security.UserNotAuthenticatedException;
import com.dgi.gestionfiscale.exception.security.UnauthorizedActionException;
import com.dgi.gestionfiscale.exception.security.InvalidPasswordException;
// Imports Modèles
import com.dgi.gestionfiscale.model.Role;
import com.dgi.gestionfiscale.model.User;
// Imports DTOs (utilisés en paramètres)
import com.dgi.gestionfiscale.dto.user.UserCreateDTO;
import com.dgi.gestionfiscale.dto.user.UserUpdateDTO;
import com.dgi.gestionfiscale.dto.user.UserResponseDTO;
// Import Mapper Interface
import com.dgi.gestionfiscale.mapper.UserMapper;
// Model
import com.dgi.gestionfiscale.service.security.RoleService;
// Imports Repositories
import com.dgi.gestionfiscale.repository.RoleRepository;
import com.dgi.gestionfiscale.repository.UserRepository;
import com.dgi.gestionfiscale.repository.AdminTaskRepository;
import com.dgi.gestionfiscale.repository.ApprovalLogRepository;
import com.dgi.gestionfiscale.repository.PaymentRepository;
// Imports Spring et autres
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    // Repositories et PasswordEncoder
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final AdminTaskRepository adminTaskRepository;
    private final ApprovalLogRepository approvalLogRepository;
    private final PaymentRepository paymentRepository;

    // Injection du Mapper généré par MapStruct
    private final UserMapper userMapper;

    /**
     * Crée un nouvel utilisateur à partir d'un DTO.
     * Cette méthode est appelée à la fois par l'enregistrement public
     * et par les administrateurs pour créer des utilisateurs.
     * Les règles de permission sont gérées EN INTERNE en fonction de l'authentification actuelle.
     *
     * @param userDto DTO contenant les informations de création.
     * @return User DTO persistée.
     */
    @Override
    @Transactional
    public UserResponseDTO createUser(UserCreateDTO userDto) {
        Assert.notNull(userDto, "UserCreateDTO ne peut pas être null.");
        Assert.hasText(userDto.getUsername(), "Le nom d'utilisateur est obligatoire.");
        Assert.hasText(userDto.getEmail(), "L'email est obligatoire.");
        Assert.hasText(userDto.getPassword(), "Le mot de passe est obligatoire.");
        logger.debug("Tentative de création d'utilisateur pour username: {}", userDto.getUsername());

        // --- Vérifications d'unicité (IgnoreCase) ---
        userRepository.findByUsernameIgnoreCase(userDto.getUsername()).ifPresent(existing -> {
            throw new EmailAlreadyExistsException("Un utilisateur avec le nom d'utilisateur '" + userDto.getUsername() + "' existe déjà.");
        });
        userRepository.findByEmailIgnoreCase(userDto.getEmail()).ifPresent(existing -> {
            throw new EmailAlreadyExistsException("Un utilisateur avec l'email '" + userDto.getEmail() + "' existe déjà.");
        });

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isAuthenticatedAdmin = (authentication != null && authentication.isAuthenticated() &&
                                        !(authentication instanceof AnonymousAuthenticationToken) &&
                                        (authentication.getAuthorities().stream()
                                            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_SUPER_ADMIN"))));

        Role roleToAssign;
        String authenticatedUserRoleName = getAuthenticatedUserRoleNameSafe(); // Utilise la méthode sécurisée

        // Logique de gestion des rôles :
        if (isAuthenticatedAdmin) {
            // C'est un ADMIN ou SUPER_ADMIN qui crée l'utilisateur
            Assert.notNull(userDto.getRoleId(), "L'ID du rôle est obligatoire pour la création par un administrateur.");
            roleToAssign = roleRepository.findById(userDto.getRoleId())
                    .orElseThrow(() -> new RoleNotFoundException("Rôle spécifié non trouvé avec le roleId : " + userDto.getRoleId()));

            // Vérifier les permissions de l'administrateur pour créer ce rôle
            if ("ADMIN".equals(authenticatedUserRoleName) && !"CONTRIBUABLE".equals(roleToAssign.getRoleName().toUpperCase())) {
                logger.warn("ADMIN {} a tenté de créer un utilisateur avec le rôle {}.",
                    getAuthenticatedUserEntitySafe() != null ? getAuthenticatedUserEntitySafe().getUsername() : "N/A", roleToAssign.getRoleName());
                throw new UnauthorizedActionException("Un ADMIN ne peut créer que des utilisateurs de type CONTRIBUABLE.");
            }
            // SUPER_ADMIN n'a pas de restriction de rôle ici.

        } else {
            // C'est une inscription publique (utilisateur non authentifié)
            // S'assurer que seul le rôle CONTRIBUABLE peut être assigné via l'inscription publique
            if (userDto.getRoleId() != null) { // Si un rôle est passé par erreur lors de l'inscription publique
                logger.warn("Tentative d'inscription publique avec un roleId spécifié ({}). Ignoré.", userDto.getRoleId());
            }
            roleToAssign = roleRepository.findByRoleNameIgnoreCase("CONTRIBUABLE")
                    .orElseThrow(() -> new RoleNotFoundException("Rôle 'CONTRIBUABLE' non trouvé. Impossible de s'enregistrer."));
            userDto.setRoleId(roleToAssign.getRoleId()); // S'assurer que le DTO a le bon roleId
        }

        User user = userMapper.toUser(userDto);
        user.setRole(roleToAssign);
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));

        // Définir les états par défaut pour les nouveaux utilisateurs
        user.setEnabled(true);
        user.setAccountExpired(false);
        user.setAccountLocked(false);
        user.setCredentialsExpired(false);
        user.setDateCreation(LocalDateTime.now());
        user.setDateModification(LocalDateTime.now());


        User savedUser = userRepository.save(user);
        logger.info("Utilisateur créé avec succès : ID={}", savedUser.getUserId());
        return userMapper.toUserResponseDTO(savedUser);
    }

    /**
     * Récupère un utilisateur par son ID.
     * @param id L'ID de l'utilisateur.
     * @return User DTO trouvée.
     * @throws UserNotFoundException Si non trouvé.
     */
    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Integer id) {
        Assert.notNull(id, "L'ID utilisateur ne peut être null.");
        logger.debug("Recherche d'utilisateur par ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Utilisateur non trouvé avec l'userId : " + id));
        return userMapper.toUserResponseDTO(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserEntityById(Integer id) {
        Assert.notNull(id, "L'ID utilisateur ne peut être null.");
        logger.debug("Recherche d'utilisateur par ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Utilisateur non trouvé avec l'userId : " + id));
        return user;
    }

    /**
     * Récupère un utilisateur par son nom d'utilisateur (insensible à la casse).
     * @param username Le nom d'utilisateur.
     * @return User DTO trouvée.
     * @throws UserNotFoundException Si non trouvé.
     */
    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserByUsername(String username) {
        Assert.hasText(username, "Le nom d'utilisateur ne peut être vide.");
        logger.debug("Recherche d'utilisateur par username (insensible casse): {}", username);
        User user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UserNotFoundException("Utilisateur non trouvé avec le nom d'utilisateur : " + username));
        return userMapper.toUserResponseDTO(user);
    }

    /**
     * Récupère un utilisateur par son email (insensible à la casse).
     * @param email L'email de l'utilisateur.
     * @return User DTO trouvée.
     * @throws UserNotFoundException Si non trouvé.
     */
    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserByEmail(String email) {
        Assert.hasText(email, "L'email ne peut être vide.");
        logger.debug("Recherche d'utilisateur par email (insensible casse): {}", email);
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UserNotFoundException("Utilisateur non trouvé avec l'email : " + email));
        return userMapper.toUserResponseDTO(user);
    }

    /**
     * Récupère tous les utilisateurs.
     * @return La liste des User DTO.
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {
        logger.debug("Récupération de tous les utilisateurs.");
        List<User> users = userRepository.findAll();
        return userMapper.toUserResponseDTOList(users);
    }

    /**
     * Met à jour un utilisateur existant à partir d'un DTO.
     * Les règles de permission sont appliquées :
     * - SUPER_ADMIN peut mettre à jour n'importe quel autre utilisateur.
     * - ADMIN ne peut mettre à jour que des CONTRIBUABLEs ou ses propres informations.
     * - L'utilisateur connecté peut toujours modifier toutes ses propres informations.
     * - Pour SUPER_ADMIN et ADMIN, lors de la mise à jour d'AUTRES utilisateurs, seuls les champs UserDetails (enabled, etc.) peuvent être modifiés.
     * @param id L'ID de l'utilisateur à mettre à jour.
     * @param dto DTO contenant les informations de mise à jour.
     * @return User DTO mise à jour.
     */
    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN') or (authentication.principal.username == #username and hasRole('CONTRIBUABLE'))") // Example: User can update own, admin can update others
    public UserResponseDTO updateUser(Integer userId, UserUpdateDTO userDto) {
        Assert.notNull(userId, "L'ID de l'utilisateur à mettre à jour ne peut pas être null.");
        Assert.notNull(userDto, "UserUpdateDTO ne peut pas être null.");

        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Utilisateur non trouvé avec l'ID : " + userId));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String authenticatedUsername = authentication.getName();
        boolean isSelfUpdate = existingUser.getUsername().equalsIgnoreCase(authenticatedUsername);

        // Logic for self-update (CONTRIBUABLE)
        if (isSelfUpdate && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CONTRIBUABLE"))) {
            // A CONTRIBUABLE can only update their own firstName, lastName, email.
            // Password change is handled by a separate endpoint.
            // Role, enabled, locked, expired cannot be changed by self.
            userDto.setEnabled(null); // Ensure these are not updated by self
            userDto.setAccountExpired(null);
            userDto.setAccountLocked(null);
            userDto.setCredentialsExpired(null);
            userDto.setRoleId(null);
            userDto.setPassword(null); // Password change is separate
        } else if (!authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_SUPER_ADMIN"))) {
            // If not self-update and not admin, then unauthorized
             throw new UnauthorizedActionException("Vous n'êtes pas autorisé à modifier cet utilisateur.");
        }


        logger.debug("Tentative de mise à jour de l'utilisateur ID: {}", userId);

        // Traitement des champs booléens optionnels pour la mise à jour
        userDto.getEnabled().ifPresent(existingUser::setEnabled);
        userDto.getAccountExpired().ifPresent(existingUser::setAccountExpired);
        userDto.getAccountLocked().ifPresent(existingUser::setAccountLocked);
        userDto.getCredentialsExpired().ifPresent(existingUser::setCredentialsExpired);

        // Mappage des autres champs (username, firstName, lastName, email)
        userMapper.updateUserFromDto(userDto, existingUser);

        existingUser.setDateModification(LocalDateTime.now());

        User updatedUser = userRepository.save(existingUser);
        logger.info("Utilisateur mis à jour avec succès: ID={}", updatedUser.getUserId());
        return userMapper.toUserResponseDTO(updatedUser);
    }

    // --- Méthode pour changer le mot de passe ---
    @Override
    @Transactional
    public void changeUserPassword(Integer userId, String oldPassword, String newPassword) {
        Assert.notNull(userId, "L'ID utilisateur ne peut être null.");
        Assert.hasText(oldPassword, "L'ancien mot de passe ne peut être vide.");
        Assert.hasText(newPassword, "Le nouveau mot de passe ne peut être vide.");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Utilisateur non trouvé avec l'ID: " + userId));

        // Vérifier l'ancien mot de passe
        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new InvalidPasswordException("L'ancien mot de passe est incorrect.");
        }

        // Hacher et définir le nouveau mot de passe
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        logger.info("Mot de passe de l'utilisateur {} (ID: {}) changé avec succès.", user.getUsername(), userId);
    }

    // Méthode pour appliquer les mises à jour des champs UserDetails seulement
    private void applyUserDetailsUpdateOnly(UserUpdateDTO dto, User existingUser) {
        // Logique pour mettre à jour les champs UserDetails uniquement
        if (dto.getEnabled().isPresent()) {
            existingUser.setEnabled(dto.getEnabled().get());
            logger.debug("Mise à jour de l'état 'enabled' pour l'utilisateur ID {} vers {}", existingUser, dto.getEnabled().get());
        }
        if (dto.getAccountExpired().isPresent()) {
            existingUser.setAccountExpired(dto.getAccountExpired().get());
            logger.debug("Mise à jour de l'état 'accountExpired' pour l'utilisateur ID {} vers {}", existingUser.getUserId(), dto.getAccountExpired().get());
        }
        if (dto.getAccountLocked().isPresent()) {
            existingUser.setAccountLocked(dto.getAccountLocked().get());
            logger.debug("Mise à jour de l'état 'accountLocked' pour l'utilisateur ID {} vers {}", existingUser.getUserId(), dto.getAccountLocked().get());
        }
        if (dto.getCredentialsExpired().isPresent()) {
            existingUser.setCredentialsExpired(dto.getCredentialsExpired().get());
            logger.debug("Mise à jour de l'état 'credentialsExpired' pour l'utilisateur ID {} vers {}", existingUser.getUserId(), dto.getCredentialsExpired().get());
        }

        // Pour les autres champs non-UserDetails dans le DTO, ils sont ignorés pour cette logique.
        // Si d'autres champs que username, email, first/lastName sont dans UserUpdateDTO et devraient être ignorés,
        // assurez-vous que userMapper.updateUserFromDto ne les applique pas ou nullifiez-les ici.
        // Ici, userMapper.updateUserFromDto ne sera PAS appelé pour les mises à jour par admins sur d'autres.
    }


    /**
     * Supprime un utilisateur par son ID.
     * Les règles de permission sont appliquées :
     * - SUPER_ADMIN peut supprimer n'importe quel rôle.
     * - ADMIN ne peut supprimer que des CONTRIBUABLEs.
     * - Personne ne peut se supprimer soi-même.
     * @param id L'ID de l'utilisateur à supprimer.
     * @throws UserNotFoundException Si l'utilisateur n'existe pas.
     * @throws UserInUseException Si l'utilisateur est référencé ailleurs.
     * @throws UnauthorizedActionException Si l'action n'est pas autorisée.
     */
    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')") // Seuls SUPER_ADMIN et ADMIN peuvent supprimer des utilisateurs
    public void deleteUserById(Integer id) {
        Assert.notNull(id, "L'ID de l'utilisateur pour la suppression ne peut pas être null.");
        logger.debug("Tentative de suppression de l'utilisateur ID: {}", id);

        User authenticatedUser = getAuthenticatedUserEntity();
        Integer authenticatedUserId = authenticatedUser.getUserId();
        String authenticatedUserRole = authenticatedUser.getRole() != null ? authenticatedUser.getRole().getRoleName().toUpperCase() : null;

        // Ne pas permettre à un utilisateur de se supprimer lui-même
        if (authenticatedUserId.equals(id)) {
            logger.warn("L'utilisateur {} (ID: {}) a tenté de supprimer son propre compte.", authenticatedUser.getUsername(), authenticatedUserId);
            throw new UnauthorizedActionException("Vous ne pouvez pas supprimer votre propre compte.");
        }

        // Récupérer l'utilisateur cible de la suppression
        User userToDelete = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Impossible de supprimer : utilisateur non trouvé avec l'userId : " + id));
        String targetUserRole = userToDelete.getRole().getRoleName().toUpperCase();

        // Vérifications de permissions
        if ("SUPER_ADMIN".equals(authenticatedUserRole)) {
            // SUPER_ADMIN peut tout supprimer
            logger.info("SUPER_ADMIN {} (ID: {}) supprime l'utilisateur {} (ID: {}) avec le rôle {}.",
                authenticatedUser.getUsername(), authenticatedUserId, userToDelete.getUsername(), id, targetUserRole);
        } else if ("ADMIN".equals(authenticatedUserRole)) {
            // ADMIN ne peut supprimer que des CONTRIBUABLEs
            if (!"CONTRIBUABLE".equals(targetUserRole)) {
                logger.warn("ADMIN {} (ID: {}) a tenté de supprimer l'utilisateur {} (ID: {}) avec le rôle {}.",
                    authenticatedUser.getUsername(), authenticatedUserId, userToDelete.getUsername(), id, targetUserRole);
                throw new UnauthorizedActionException("Un ADMIN ne peut supprimer que des utilisateurs de type CONTRIBUABLE.");
            }
            logger.info("ADMIN {} (ID: {}) supprime l'utilisateur CONTRIBUABLE {} (ID: {}).",
                authenticatedUser.getUsername(), authenticatedUserId, userToDelete.getUsername(), id);
        } else {
            // Aucun autre rôle n'est autorisé à supprimer des utilisateurs via ce endpoint (déjà bloqué par @PreAuthorize, mais pour la clarté)
            throw new UnauthorizedActionException("Vous n'êtes pas autorisé à supprimer des utilisateurs.");
        }

        checkIfUserIsInUse(id); // Vérifie si l'utilisateur est référencé avant de supprimer

        try {
            userRepository.deleteById(id);
            logger.info("Utilisateur ID: {} supprimé avec succès.", id);
        } catch (DataIntegrityViolationException e) {
            throw new UserInUseException("Impossible de supprimer l'utilisateur ID " + id + " car il est référencé (violation BDD).", e);
        }
    }

    /**
     * Supprime un utilisateur par son nom d'utilisateur.
     * Applique les mêmes règles de permission que deleteUserById.
     * @param username Le nom d'utilisateur.
     * @throws UserNotFoundException Si l'utilisateur n'existe pas.
     * @throws UserInUseException Si l'utilisateur est référencé ailleurs.
     * @throws UnauthorizedActionException Si l'action n'est pas autorisée.
     */
    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')") // Mêmes permissions que deleteUserById
    public void deleteUserByUsername(String username) {
        Assert.hasText(username, "Le nom d'utilisateur pour la suppression ne peut pas être vide.");
        logger.debug("Tentative de suppression de l'utilisateur par username: {}", username);

        User authenticatedUser = getAuthenticatedUserEntity();
        Integer authenticatedUserId = authenticatedUser.getUserId();
        String authenticatedUserRole = authenticatedUser.getRole() != null ? authenticatedUser.getRole().getRoleName().toUpperCase() : null;

        User userToDelete = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UserNotFoundException("Utilisateur non trouvé avec le nom d'utilisateur : " + username));

        Integer userId = userToDelete.getUserId();
        String targetUserRole = userToDelete.getRole().getRoleName().toUpperCase();

        // Ne pas permettre à un utilisateur de se supprimer lui-même
        if (authenticatedUserId.equals(userId)) {
            logger.warn("L'utilisateur {} (ID: {}) a tenté de supprimer son propre compte via username.", authenticatedUser.getUsername(), authenticatedUserId);
            throw new UnauthorizedActionException("Vous ne pouvez pas supprimer votre propre compte.");
        }

        // Vérifications de permissions
        if ("SUPER_ADMIN".equals(authenticatedUserRole)) {
            logger.info("SUPER_ADMIN {} supprime l'utilisateur {} (ID: {}) avec le rôle {}.",
                authenticatedUser.getUsername(), userToDelete.getUsername(), userId, targetUserRole);
        } else if ("ADMIN".equals(authenticatedUserRole)) {
            if (!"CONTRIBUABLE".equals(targetUserRole)) {
                logger.warn("ADMIN {} a tenté de supprimer l'utilisateur {} (ID: {}) avec le rôle {}.",
                    authenticatedUser.getUsername(), userToDelete.getUsername(), userId, targetUserRole);
                throw new UnauthorizedActionException("Un ADMIN ne peut supprimer que des utilisateurs de type CONTRIBUABLE.");
            }
            logger.info("ADMIN {} supprime l'utilisateur CONTRIBUABLE {} (ID: {}).",
                authenticatedUser.getUsername(), userToDelete.getUsername(), userId);
        } else {
            throw new UnauthorizedActionException("Vous n'êtes pas autorisé à supprimer des utilisateurs.");
        }

        checkIfUserIsInUse(userId);

        try {
            userRepository.delete(userToDelete);
            logger.info("Utilisateur username: {} (ID: {}) supprimé avec succès.", username, userId);
        } catch (DataIntegrityViolationException e) {
            throw new UserInUseException("Impossible de supprimer l'utilisateur '" + username + "' en raison d'une violation de contrainte BDD.", e);
        }
    }

    /**
     * Récupère les utilisateurs associés à un nom de rôle spécifique.
     * @param roleName Le nom du rôle (insensible à la casse).
     * @return Liste des User DTO.
     * @throws RoleNotFoundException Si le rôle n'est pas trouvé.
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getUsersByRoleName(String roleName) {
        Assert.hasText(roleName, "Le nom du rôle ne peut être vide.");
        logger.debug("Recherche des utilisateurs pour le rôle (insensible casse): {}", roleName);
        Role role = roleRepository.findByRoleNameIgnoreCase(roleName)
                .orElseThrow(() -> new RoleNotFoundException("Rôle non trouvé avec le nom : " + roleName));
        logger.debug("Rôle ID {} trouvé pour le nom {}. Recherche des utilisateurs...", role.getRoleId(), roleName);
        List<User> users = userRepository.findByRole_RoleId(role.getRoleId());
        return userMapper.toUserResponseDTOList(users);
    }

    @Override
    @Transactional(readOnly = true)
    public User getAuthenticatedUserEntity() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            throw new UserNotAuthenticatedException("Aucun utilisateur authentifié trouvé.");
        }

        Object principal = authentication.getPrincipal();
        String username;

        if (principal instanceof User) {
            username = ((User) principal).getUsername();
        } else if (principal instanceof UserDetails) {
            username = ((UserDetails) principal).getUsername();
        } else {
            String principalType = (principal != null) ? principal.getClass().getName() : "null";
            logger.error("Principal de type inattendu dans getAuthenticatedUserEntity: {}", principalType);
            throw new UserNotAuthenticatedException("Principal de sécurité de type inattendu.");
        }

        return userRepository.findByUsernameIgnoreCase(username)
               .orElseThrow(() -> {
                   logger.error("Utilisateur authentifié '{}' non trouvé en base de données. Incohérence du système.", username);
                   throw new UserNotFoundException("L'utilisateur authentifié est introuvable en base de données.");
               });
    }

    /**
     * Récupère les utilisateurs créés dans une plage de dates spécifiée.
     * @param start Date et heure de début de la plage (inclusive).
     * @param end Date et heure de fin de la plage (inclusive).
     * @return Liste des User DTO créés dans la plage.
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getUsersByDateCreationBetween(LocalDateTime start, LocalDateTime end) {
        Assert.notNull(start, "La date de début de la plage de création ne peut pas être null.");
        Assert.notNull(end, "La date de fin de la plage de création ne peut pas être null.");
                // Validation de l'ordre des dates de la plage
                if (start.isAfter(end)) {
                    throw new IllegalArgumentException("La date de début de la plage de création (" + start + ") ne peut pas être après la date de fin (" + end + ").");
                }
        logger.debug("Recherche d'utilisateurs créés entre {} et {}.", start, end);
        List<User> users = userRepository.findByDateCreationBetween(start, end);
        return userMapper.toUserResponseDTOList(users);
    }

    /**
     * Récupère les utilisateurs modifiés dans une plage de dates spécifiée.
     * @param start Date et heure de début de la plage (inclusive).
     * @param end Date et heure de fin de la plage (inclusive).
     * @return Liste des User DTO modifiés dans la plage.
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getUsersByDateModificationBetween(LocalDateTime start, LocalDateTime end) {
        Assert.notNull(start, "La date de début de la plage de modification ne peut pas être null.");
        Assert.notNull(end, "La date de fin de la plage de modification ne peut pas être null.");
                // Validation de l'ordre des dates de la plage
                if (start.isAfter(end)) {
                    throw new IllegalArgumentException("La date de début de la plage de modification (" + start + ") ne peut pas être après la date de fin (" + end + ").");
                }
        logger.debug("Recherche d'utilisateurs modifiés entre {} et {}.", start, end);
        List<User> users = userRepository.findByDateModificationBetween(start, end);
        return userMapper.toUserResponseDTOList(users);
    }


    /**
     * Méthode privée pour vérifier si un utilisateur est référencé par d'autres entités avant suppression.
     * @param userId L'ID de l'utilisateur à vérifier.
     * @throws UserInUseException Si l'utilisateur est utilisé.
     */
    private void checkIfUserIsInUse(Integer userId) {
        // Vérifie les tables où User est une clé étrangère
        if (adminTaskRepository.existsByUser_UserId(userId)) {
            logger.warn("Tentative de suppression de l'utilisateur ID {}, mais il est utilisé par AdminTask.", userId);
            throw new UserInUseException("Impossible de supprimer l'utilisateur ID " + userId + " car il est référencé par d'autres opérations (tâches).");
        }
        if (approvalLogRepository.existsBySubmittedByUser_UserId(userId) || approvalLogRepository.existsByApprovedByUser_UserId(userId)) {
            logger.warn("Tentative de suppression de l'utilisateur ID {}, mais il est utilisé par ApprovalLog.", userId);
            throw new UserInUseException("Impossible de supprimer l'utilisateur ID " + userId + " car il est référencé par d'autres opérations (approbations).");
        }
        if (paymentRepository.existsByUser_UserId(userId)) {
            logger.warn("Tentative de suppression de l'utilisateur ID {}, mais il est utilisé par Payment.", userId);
            throw new UserInUseException("Impossible de supprimer l'utilisateur ID " + userId + " car il est référencé par d'autres opérations (payments).");
        }
    }

    // Méthode utilitaire pour obtenir le rôle de l'utilisateur authentifié pour les logiques de permission plus fines.
    private String getAuthenticatedUserRoleName() {
        User authenticatedUser = getAuthenticatedUserEntity();
        return authenticatedUser.getRole() != null ? authenticatedUser.getRole().getRoleName().toUpperCase() : null;
    }

    // Méthode utilitaire pour obtenir le rôle d'un utilisateur cible par son ID
    private String getTargetUserRoleName(Integer userId) {
        return getUserEntityById(userId).getRole().getRoleName().toUpperCase();
    }

    /**
     * Méthode sûre pour obtenir l'entité User authentifiée, retourne null si non authentifié ou anonyme.
     */
    private User getAuthenticatedUserEntitySafe() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            return null; // Pas d'utilisateur authentifié
        }
        Object principal = authentication.getPrincipal();
        String username;
        if (principal instanceof User) {
            username = ((User) principal).getUsername();
        } else if (principal instanceof UserDetails) {
            username = ((UserDetails) principal).getUsername();
        } else {
            return null; // Type de principal inattendu
        }
        return userRepository.findByUsernameIgnoreCase(username).orElse(null);
    }

    /**
     * Méthode sûre pour obtenir le nom du rôle de l'utilisateur authentifié, retourne null si non authentifié ou anonyme.
     */
    private String getAuthenticatedUserRoleNameSafe() {
        User authenticatedUser = getAuthenticatedUserEntitySafe();
        return authenticatedUser != null && authenticatedUser.getRole() != null ? authenticatedUser.getRole().getRoleName().toUpperCase() : null;
    }
    
}