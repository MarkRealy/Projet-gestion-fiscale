package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.Role;
import com.dgi.gestionfiscale.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    /**
     * Recherche un utilisateur par son nom d'utilisateur, insensible à la casse.
     *
     * @param username Le nom d'utilisateur à rechercher.
     * @return Un Optional contenant l'utilisateur trouvé, ou un Optional vide si aucun n'est trouvé.
     */
    Optional<User> findByUsernameIgnoreCase(String username);

    /**
     * Recherche un utilisateur par son adresse e-mail, insensible à la casse.
     *
     * @param email L'adresse e-mail à rechercher.
     * @return Un Optional contenant l'utilisateur trouvé, ou un Optional vide si aucun n'est trouvé.
     */
    Optional<User> findByEmailIgnoreCase(String email);

    /**
     * Recherche les utilisateurs ayant un rôle spécifique.
     *
     * @param Integer Le rôle des utilisateurs à rechercher.
     * @return Une liste des utilisateurs ayant le rôle spécifié.
     */
    List<User> findByRole_RoleId(Integer roleId);

    List<User> findByDateCreationBetween(LocalDateTime start, LocalDateTime end);

    List<User> findByDateModificationBetween(LocalDateTime start, LocalDateTime end);

    // Pour vérifier si un rôle est utilisé (pour RoleService.deleteRole)
    boolean existsByRole_RoleId(Integer roleId);
}