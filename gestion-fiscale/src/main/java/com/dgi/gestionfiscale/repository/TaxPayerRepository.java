package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.TaxPayer;
import com.dgi.gestionfiscale.model.enums.EntityType;
import com.dgi.gestionfiscale.model.enums.RegimeFiscal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaxPayerRepository extends JpaRepository<TaxPayer, Long> {
    /**
     * Recherche un contribuable par son Numéro d'Identification Fiscale (NIF).
     *
     * @param nif Le NIF du contribuable à rechercher.
     * @return Un Optional contenant le contribuable trouvé, ou un Optional vide si aucun n'est trouvé.
     */
    Optional<TaxPayer> findByNif(String nif);

    /**
     * Recherche les contribuables inscrits à une date spécifique.
     *
     * @param registrationDate La date d'inscription à rechercher.
     * @return Une liste des contribuables inscrits à cette date.
     */
    List<TaxPayer> findByRegistrationDate(LocalDate registrationDate);

    /**
     * Recherche les contribuables par type d'entité.
     */
    List<TaxPayer> findByEntityType(EntityType entityType);

    /**
     * Recherche les contribuables selon leur statut salarié.
     */
    List<TaxPayer> findByEstSalarie(boolean estSalarie);

    /**
     * Recherche les contribuables par régime fiscal (pour l'année en cours/stockée).
     */
    List<TaxPayer> findByRegimeFiscal(RegimeFiscal regimeFiscal);

    Optional<TaxPayer> findByUser_Username(String username);
}