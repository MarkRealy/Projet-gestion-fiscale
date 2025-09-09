package com.dgi.gestionfiscale.service.taxrulechange;

import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeCreateDTO;
import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeResponseDTO;
import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeUpdateDTO;

import com.dgi.gestionfiscale.model.TaxRuleChange;

import java.time.LocalDate;
import java.util.List;

public interface TaxRuleChangeService {
    TaxRuleChangeResponseDTO createTaxRuleChange(TaxRuleChangeCreateDTO dto);
    TaxRuleChangeResponseDTO getTaxRuleChangeById(Integer id);
    TaxRuleChange getTaxRuleChangeEntityById(Integer id);
    List<TaxRuleChangeResponseDTO> getAllTaxRuleChanges();
    
    // Méthodes de recherche spécifiques, retournant des DTOs
    List<TaxRuleChangeResponseDTO> getCurrentEffectiveRules(Integer taxTypeId, String ruleName, LocalDate searchDate);
    List<TaxRuleChange> getCurrentEffectiveRulesEntities(Integer taxTypeId, String ruleName, LocalDate searchDate);

    List<TaxRuleChangeResponseDTO> getHistoryByTaxTypeAndRule(Integer taxTypeId, String ruleName);
    List<TaxRuleChange> getHistoryByTaxTypeAndRuleEntities(Integer taxTypeId, String ruleName);

    List<TaxRuleChangeResponseDTO> getRulesHistoryUpToDate(Integer taxTypeId, String ruleName, LocalDate dateLimite);
    List<TaxRuleChange> getRulesHistoryUpToDateEntities(Integer taxTypeId, String ruleName, LocalDate dateLimite);

    List<TaxRuleChangeResponseDTO> getRulesEffectiveDuringYear(Integer taxTypeId, String ruleName, LocalDate startDate, LocalDate endDate);
    List<TaxRuleChange> getRulesEffectiveDuringYearEntities(Integer taxTypeId, String ruleName, LocalDate startDate, LocalDate endDate);
    
    List<TaxRuleChangeResponseDTO> getTaxRuleChangesByEffectiveDate(LocalDate effectiveDate);
    List<TaxRuleChangeResponseDTO> getTaxRuleChangesByEndDate(LocalDate endDate); // Si pertinent

    TaxRuleChangeResponseDTO updateTaxRuleChange(Integer id, TaxRuleChangeUpdateDTO dto);
    void deleteTaxRuleChange(Integer id);
}