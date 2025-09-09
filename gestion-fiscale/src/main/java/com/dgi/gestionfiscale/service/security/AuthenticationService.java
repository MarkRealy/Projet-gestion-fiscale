package com.dgi.gestionfiscale.service.security;

import com.dgi.gestionfiscale.config.JwtService;
import com.dgi.gestionfiscale.model.User;
import com.dgi.gestionfiscale.model.Role;
import com.dgi.gestionfiscale.repository.UserRepository;
import com.dgi.gestionfiscale.repository.RoleRepository;
import com.dgi.gestionfiscale.dto.auth.AuthenticationRequest;
import com.dgi.gestionfiscale.dto.auth.AuthenticationResponse;
import com.dgi.gestionfiscale.dto.auth.RegisterRequest;
import com.dgi.gestionfiscale.dto.user.UserCreateDTO;
import com.dgi.gestionfiscale.dto.user.UserResponseDTO;
import com.dgi.gestionfiscale.exception.notfound.ResourceNotFoundException;
import com.dgi.gestionfiscale.exception.alreadyexist.EmailAlreadyExistsException;
import com.dgi.gestionfiscale.exception.alreadyexist.UsernameAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.Collections;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserService userService;

    @Transactional
    public AuthenticationResponse register(RegisterRequest request) {
        log.info("Tentative d'enregistrement de l'utilisateur avec l'email: {}", request.getEmail());

        // Validation spécifique pour le rôle public.
        if (!"CONTRIBUABLE".equalsIgnoreCase(request.getRoleName())) {
            log.warn("L'enregistrement a échoué: Seuls les utilisateurs avec le rôle CONTRIBUABLE peuvent s'enregistrer via cet endpoint public.");
            throw new IllegalArgumentException("Seuls les utilisateurs avec le rôle CONTRIBUABLE peuvent s'enregistrer via cet endpoint public.");
        }

        // Récupérer le rôle "CONTRIBUABLE" par son nom pour obtenir son ID
        Role contribuableRole = roleRepository.findByRoleNameIgnoreCase("CONTRIBUABLE")
                .orElseThrow(() -> new ResourceNotFoundException("Le rôle 'CONTRIBUABLE' n'a pas été trouvé. Veuillez configurer les rôles."));

        // Créer un UserCreateDTO à partir du RegisterRequest
        UserCreateDTO userCreateDTO = UserCreateDTO.builder()
                .firstName(request.getFirstname())
                .lastName(request.getLastname())
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword()) // Le password est encore en clair ici, il sera haché dans UserServiceImpl
                .roleId(contribuableRole.getRoleId()) // Utilise l'ID du rôle CONTRIBUABLE
                .build();

        // Déléguer la création de l'utilisateur à UserServiceImpl
        // UserServiceImpl gérera les exceptions EmailAlreadyExistsException et UsernameAlreadyExistsException
        UserResponseDTO createdUserDTO = userService.createUser(userCreateDTO);

        // Après la création, récupérer l'entité User managée pour générer le token
        User savedUser = userRepository.findById(createdUserDTO.getUserId())
                                      .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé après création (incohérence)."));

        String jwtToken = jwtService.generateToken(savedUser);
        log.info("Utilisateur enregistré avec succès et token généré: ID={}", savedUser.getUserId());

        Set<String> roles = savedUser.getRole() != null ?
                            Collections.singleton(savedUser.getRole().getRoleName().toUpperCase()) :
                            Collections.emptySet();

        return AuthenticationResponse.builder()
                .token(jwtToken)
                .userId(savedUser.getUserId())
                .roles(roles)
                .build();
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        log.info("Tentative d'authentification pour l'identifiant: {}", request.getUsername());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
        } catch (AuthenticationException e) {
            log.warn("Échec de l'authentification pour l'identifiant {}: {}", request.getUsername(), e.getMessage());
            throw new IllegalArgumentException("Identifiants invalides: " + e.getMessage());
        }

        User user = (User) userRepository.findByUsernameIgnoreCase(request.getUsername())
                .or(() -> userRepository.findByEmailIgnoreCase(request.getUsername()))
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé après authentification avec l'identifiant: " + request.getUsername()));

        String jwtToken = jwtService.generateToken(user);
        log.info("Authentification réussie pour l'utilisateur: {}", user.getUsername());

        Set<String> roles = user.getRole() != null ?
                            Collections.singleton(user.getRole().getRoleName().toUpperCase()) :
                            Collections.emptySet();

        return AuthenticationResponse.builder()
                .token(jwtToken)
                .userId(user.getUserId())
                .roles(roles)
                .build();
    }
}