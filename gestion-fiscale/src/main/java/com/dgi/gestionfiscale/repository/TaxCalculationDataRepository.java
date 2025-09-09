package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.TaxCalculationData;
import com.dgi.gestionfiscale.model.TaxPeriod;
import com.dgi.gestionfiscale.model.TaxPayer;
import com.dgi.gestionfiscale.model.TaxType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaxCalculationDataRepository extends JpaRepository<TaxCalculationData, Integer> {
    /**
     * Recherche l'enregistrement unique par la combinaison métier (contribuable, type, période).
     * @param taxPayerNo ID du contribuable.
     * @param taxTypeNo ID du type d'impôt.
     * @param taxPeriodNo ID de la période fiscale.
     * @return Optional contenant les données si trouvées.
     */
    Optional<TaxCalculationData> findByTaxPayer_TaxPayerNoAndTaxType_TaxTypeNoAndTaxPeriod_TaxPeriodNo(
            Long taxPayerNo, Integer taxTypeNo, Integer taxPeriodNo
    );

    /**
     * Recherche tous les enregistrements pour un contribuable donné.
     */
    List<TaxCalculationData> findByTaxPayer_TaxPayerNo(Long taxPayerNo);

    /**
     * Recherche tous les enregistrements pour un type d'impôt donné.
     */
    List<TaxCalculationData> findByTaxType_TaxTypeNo(Integer taxTypeNo);

    /**
     * Recherche tous les enregistrements pour une période fiscale donnée.
     */
    List<TaxCalculationData> findByTaxPeriod_TaxPeriodNo(Integer taxPeriodNo);

    /**
     * Recherche les enregistrements pour un contribuable et une période donnés (tous types d'impôts).
     */
    List<TaxCalculationData> findByTaxPayer_TaxPayerNoAndTaxPeriod_TaxPeriodNo(Long taxPayerNo, Integer taxPeriodNo);

    /**
     * Recherche les enregistrements pour un type d'impôt et une période donnés (tous contribuables).
     */
    List<TaxCalculationData> findByTaxType_TaxTypeNoAndTaxPeriod_TaxPeriodNo(Integer taxTypeNo, Integer taxPeriodNo);

    List<TaxCalculationData> findByCalculationDate(LocalDate calculationDate);

    /**
     * Recherche les enregistrements dont la date de calcul est dans une plage donnée.
     */
    List<TaxCalculationData> findByCalculationDateBetween(LocalDate startDate, LocalDate endDate);

    boolean existsByTaxType_TaxTypeNo(Integer taxTypeNo);
    boolean existsByTaxPayer_TaxPayerNo(Long taxPayerNo);
    boolean existsByTaxPeriod_TaxPeriodNo(Integer taxPeriodNo);
}