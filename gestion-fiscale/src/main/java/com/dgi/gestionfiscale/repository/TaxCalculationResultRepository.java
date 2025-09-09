package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.TaxCalculationData;
import com.dgi.gestionfiscale.model.TaxCalculationResult;
import com.dgi.gestionfiscale.model.TaxRuleChange;
import com.dgi.gestionfiscale.model.CalcStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaxCalculationResultRepository extends JpaRepository<TaxCalculationResult, Integer> {

    /**
     * Recherche le résultat par l'enregistrement de données d'entrée associé.
     * Utile car la relation est OneToOne.
     */
    Optional<TaxCalculationResult> findByTaxCalculationData_CalculationId(Integer calculationDataId);

    /**
     * Recherche les résultats basés sur la règle fiscale appliquée.
     */
    List<TaxCalculationResult> findByAppliedRateRule_RuleId(Integer ruleId);

    /**
     * Recherche les résultats par statut de calcul.
     */
    List<TaxCalculationResult> findByCalcStatus_CalcStatusNo(Integer calcStatusNo);

    /**
     * Recherche les résultats effectués à une date/heure spécifique ou dans une plage.
     */
    List<TaxCalculationResult> findByCalculationDatetime(LocalDateTime calculationDatetime);
    List<TaxCalculationResult> findByCalculationDatetimeBetween(LocalDateTime startDateTime, LocalDateTime endDateTime);

    // Utile pour vérifier si un statut de calcul est utilisé
    boolean existsByCalcStatus_CalcStatusNo(Integer calcStatusNo);

    // Utile pour vérifier si une règle a été utilisée dans un calcul
    boolean existsByAppliedRateRule_RuleId(Integer ruleId);

    boolean existsByTaxCalculationData_CalculationId(Integer calculationId);
}