package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.TaxRuleChange;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaxRuleChangeRepository extends JpaRepository<TaxRuleChange, Integer> {

    /**
     * Récupère l'historique des modifications de règle (pour un type d'impôt et un nom de règle spécifiques)
     * dont la date d'effet est antérieure ou égale à la date limite spécifiée.
     * Les règles sont triées par date d'effet décroissante.
    */
    @Query("SELECT trc FROM TaxRuleChange trc " +
            "WHERE trc.taxType.taxTypeNo = :taxTypeId " +
            "AND trc.ruleName = :ruleName " +
            "AND trc.effectiveDate <= :effectiveDate " +
            "ORDER BY trc.effectiveDate DESC")
    List<TaxRuleChange> getRulesHistoryUpToDate(
            @Param("taxTypeId") Integer taxTypeId,
            @Param("ruleName") String ruleName,
            @Param("effectiveDate") LocalDate effectiveDate
    );

    /**
     * Récupère la liste de toutes les modifications de règle (toutes les versions
     * d'une règle spécifique qui avaient commencé à être effectives au plus tard à la dateLimite)
     * pour un type d'impôt et un nom de règle donnés, triées par date d'effet décroissante (historique).
     */
    @Query("SELECT trc FROM TaxRuleChange trc " +
            "WHERE trc.taxType.taxTypeNo = :taxTypeId " +
            "AND trc.ruleName = :ruleName " +
            "ORDER BY trc.effectiveDate DESC")
    List<TaxRuleChange> findHistoryByTaxTypeAndRule(
            @Param("taxTypeId") Integer taxTypeId,
            @Param("ruleName") String ruleName
    );

    /**
     * Récupère la liste des règles d'imposition qui étaient en vigueur à une date spécifique
     * pour un type d'impôt et un nom de règle donnés.
     */
    @Query("SELECT trc FROM TaxRuleChange trc " +
            "WHERE trc.taxType.taxTypeNo = :taxTypeId " +
            "AND trc.ruleName = :ruleName " +
            "AND trc.effectiveDate <= :searchDate " +
            "AND (trc.endDate IS NULL OR trc.endDate >= :searchDate) " +
            "ORDER BY trc.effectiveDate DESC")
    List<TaxRuleChange> findCurrentEffectiveRules(
            @Param("taxTypeId") Integer taxTypeId,
            @Param("ruleName") String ruleName,
            @Param("searchDate") LocalDate searchDate
    );

    /**
     * Récupère la liste des règles d'imposition qui étaient en vigueur à un moment quelconque
     * durant une année spécifique pour un type d'impôt et un nom de règle donnés.
     */
    @Query("SELECT trc FROM TaxRuleChange trc " +
            "WHERE trc.taxType.taxTypeNo = :taxTypeId " +
            "AND trc.ruleName = :ruleName " +
            "AND trc.effectiveDate <= :endDate " +
            "AND (trc.endDate IS NULL OR trc.endDate >= :startDate) " +
            "ORDER BY trc.effectiveDate DESC")
    List<TaxRuleChange> findRulesEffectiveDuringYear(
            @Param("taxTypeId") Integer taxTypeId,
            @Param("ruleName") String ruleName,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * Recherche une règle d'imposition par la combinaison unique de type d'impôt, nom de règle et date d'effet.
     * Utilisée pour vérifier l'unicité avant la création ou la mise à jour.
     *
     * @param taxTypeId L'ID du type d'impôt associé.
     * @param ruleName Le nom de la règle.
     * @param effectiveDate La date d'effet de la règle.
     * @return Un Optional contenant la règle trouvée, ou Optional.empty() si aucune n'est trouvée.
     */
    Optional<TaxRuleChange> findByTaxType_TaxTypeNoAndRuleNameAndEffectiveDate(
            Integer taxTypeId, String ruleName, LocalDate effectiveDate
    );

    /**
     * Récupère toutes les règles pour un type d'impôt et un nom de règle donnés,
     * à l'exception potentielle d'une règle spécifique (par son ID).
     * Utilisé pour vérifier les chevauchements de périodes d'effectivité en Java.
     */
    @Query("SELECT trc FROM TaxRuleChange trc " +
           "WHERE trc.taxType.taxTypeNo = :taxTypeId " +
           "AND trc.ruleName = :ruleName " +
           "AND (:excludeRuleId IS NULL OR trc.ruleId != :excludeRuleId)")
    List<TaxRuleChange> findAllByTaxTypeAndRuleNameExcludingId(
            @Param("taxTypeId") Integer taxTypeId,
            @Param("ruleName") String ruleName,
            @Param("excludeRuleId") Integer excludeRuleId);


    List<TaxRuleChange> findByEffectiveDate(LocalDate effectiveDate);
    List<TaxRuleChange> findByEndDate(LocalDate endDate);
    boolean existsByTaxType_TaxTypeNo(Integer taxTypeNo);
}