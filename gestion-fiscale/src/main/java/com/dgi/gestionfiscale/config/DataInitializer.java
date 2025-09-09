package com.dgi.gestionfiscale.config;

import com.dgi.gestionfiscale.model.Role;
import com.dgi.gestionfiscale.model.User;
import com.dgi.gestionfiscale.repository.RoleRepository;
import com.dgi.gestionfiscale.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Optional;

@Configuration
public class DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    @Transactional // S'assure que toutes les opérations de création/sauvegarde sont atomiques
    public CommandLineRunner initDatabase(RoleRepository roleRepository,
                                          UserRepository userRepository,
                                          PasswordEncoder passwordEncoder) {
        return args -> {
            logger.info("Démarrage de l'initialisation des données de base...");

            // 1. Création des rôles
            Role superAdminRole = createRoleIfNotExists(roleRepository, "SUPER_ADMIN");
            Role adminRole = createRoleIfNotExists(roleRepository, "ADMIN");
            Role contribuableRole = createRoleIfNotExists(roleRepository, "CONTRIBUABLE");

            // 2. Création des utilisateurs de test
            // Mots de passe pour les tests (à ne jamais faire en production !)
            String defaultPassword = "password"; // Vous pouvez changer cela
            String encodedPassword = passwordEncoder.encode(defaultPassword);

            createUserIfNotExists(userRepository, passwordEncoder, "superadmin", encodedPassword, superAdminRole, "Super", "Admin", "superadmin@dgi.com");
            createUserIfNotExists(userRepository, passwordEncoder, "admin", encodedPassword, adminRole, "Regular", "Admin", "admin@dgi.com");
            createUserIfNotExists(userRepository, passwordEncoder, "contribuable1", encodedPassword, contribuableRole, "Jean", "Dupont", "jean.dupont@contribuable.com");
            createUserIfNotExists(userRepository, passwordEncoder, "contribuable2", encodedPassword, contribuableRole, "Marie", "Curie", "marie.curie@contribuable.com");

            logger.info("Initialisation des données de base terminée.");
        };
    }

    private Role createRoleIfNotExists(RoleRepository roleRepository, String roleName) {
        Optional<Role> existingRole = roleRepository.findByRoleNameIgnoreCase(roleName);
        if (existingRole.isPresent()) {
            logger.debug("Le rôle '{}' existe déjà.", roleName);
            return existingRole.get();
        } else {
            Role newRole = new Role();
            newRole.setRoleName(roleName);
            Role savedRole = roleRepository.save(newRole);
            logger.info("Le rôle '{}' a été créé (ID:{}).", roleName, savedRole.getRoleId());
            return savedRole;
        }
    }

    private void createUserIfNotExists(UserRepository userRepository, PasswordEncoder passwordEncoder,
                                       String username, String encodedPassword, Role role,
                                       String firstName, String lastName, String email) {
        if (userRepository.findByUsernameIgnoreCase(username).isEmpty()) {
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setPasswordHash(encodedPassword);
            newUser.setRole(role);
            newUser.setFirstName(firstName);
            newUser.setLastName(lastName);
            newUser.setEmail(email);
            newUser.setEnabled(true);
            newUser.setAccountExpired(false);
            newUser.setAccountLocked(false);
            newUser.setCredentialsExpired(false);
            // Les dates de création/modification seront automatiquement gérées par @EnableJpaAuditing

            userRepository.save(newUser);
            logger.info("L'utilisateur '{}' ({}) a été créé.", username, role.getRoleName());
        } else {
            logger.debug("L'utilisateur '{}' existe déjà.", username);
        }
    }
}