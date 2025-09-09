package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.CalcStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CalcStatusRepository extends JpaRepository<CalcStatus, Integer> {
    /**
     * Recherche un statut de calcul par sa description, insensible à la casse.
     *
     * @param calcStatusDesc La description du statut de calcul à rechercher.
     * @return Un Optional contenant le statut de calcul trouvé, ou un Optional vide si aucun n'est trouvé.
     */
    Optional<CalcStatus> findByCalcStatusDescIgnoreCase(String calcStatusDesc);
}