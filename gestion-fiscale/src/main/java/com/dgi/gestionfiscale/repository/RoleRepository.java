package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {
    /**
     * Recherche un rôle par son nom insensible à la casse.
     *
     * @param roleName Le nom du rôle à rechercher.
     * @return Un Optional contenant le rôle trouvé, ou un Optional vide si aucun n'est trouvé.
     */
    Optional<Role> findByRoleNameIgnoreCase(String roleName);
}