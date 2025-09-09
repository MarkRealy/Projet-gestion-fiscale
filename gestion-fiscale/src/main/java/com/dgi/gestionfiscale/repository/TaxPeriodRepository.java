package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.TaxPeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaxPeriodRepository extends JpaRepository<TaxPeriod, Integer> {
       /**
        * Recherche les périodes fiscales par année.
        * Peut retourner plusieurs périodes (mensuelles, trimestrielles, annuelle) pour une même année.
        * @param tperYear L'année de la période fiscale à rechercher.
        * @return Une liste des périodes fiscales pour cette année car plusieurs périodes peuvent exister pour une année.
        */
       List<TaxPeriod> findByTperYear(Integer tperYear);

       /**
        * Recherche une période fiscale spécifique par année, date de début et date de fin.
        * @param tperYear Année
        * @param startDate Date de début
        * @param endDate Date de fin
        * @return Optional de la période si trouvée.
        */
       Optional<TaxPeriod> findByTperYearAndStartDateAndEndDate(Integer tperYear, LocalDate startDate, LocalDate endDate);

       /**
        * Recherche les périodes fiscales ayant une date de début spécifique.
        *
        * @param startDate La date de début à rechercher.
        * @return Une liste des périodes fiscales ayant cette date de début.
        */
       List<TaxPeriod> findByStartDate(LocalDate startDate);

       /**
        * Recherche les périodes fiscales ayant une date de fin spécifique.
        *
        * @param endDate La date de fin à rechercher.
        * @return Une liste des périodes fiscales ayant cette date de fin.
        */
       List<TaxPeriod> findByEndDate(LocalDate endDate);

       /**
        * Récupère la liste des périodes fiscales qui chevauchent la plage de dates donnée,
        * en excluant potentiellement un ID spécifique.
        * Utile pour des messages d'erreur détaillés ou des analyses.
        *
        * @param newStartDate Date de début de la nouvelle période ou période modifiée.
        * @param newEndDate Date de fin de la nouvelle période ou période modifiée.
        * @param excludeId L'ID de la période à exclure de la vérification.
        * Mettre à null ou une valeur non existante (ex: -1) pour les créations.
        * @return Une liste des périodes fiscales chevauchantes.
        */
       @Query("SELECT tp FROM TaxPeriod tp WHERE " +
              "(:excludeId IS NULL OR tp.taxPeriodNo != :excludeId) AND " +
              "((tp.startDate <= :newEndDate) AND (tp.endDate >= :newStartDate))")
       List<TaxPeriod> findOverlappingPeriods(@Param("newStartDate") LocalDate newStartDate,
                                                 @Param("newEndDate") LocalDate newEndDate,
                                                 @Param("excludeId") Integer excludeId);

       @Query("SELECT tp FROM TaxPeriod tp WHERE :currentDate BETWEEN tp.startDate AND tp.endDate")
       Optional<TaxPeriod> findCurrentTaxPeriod(@Param("currentDate") LocalDate currentDate);

}