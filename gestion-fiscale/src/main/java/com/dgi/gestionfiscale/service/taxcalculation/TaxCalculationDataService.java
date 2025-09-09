package com.dgi.gestionfiscale.service.taxcalculation;

import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationDataCreateDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationDataResponseDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationDataUpdateDTO;

import com.dgi.gestionfiscale.model.TaxCalculationData;

import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaxCalculationDataService {
    // Méthodes accessibles seulement aux ADMIN/SUPER_ADMIN pour la création de nouvelles données (car elles peuvent assigner à n'importe quel contribuable)
    // OU si c'est un CONTRIBUABLE, il ne peut créer des données que pour LUI-MÊME.
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxPayerService.getTaxPayerForCurrentUser(authentication.principal.username).taxPayerId == #dto.taxPayerNo)")
    TaxCalculationDataResponseDTO createTaxCalculationData(TaxCalculationDataCreateDTO dto);

    // Accès restreint : ADMIN/SUPER_ADMIN ou CONTRIBUABLE si c'est sa propre donnée
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxCalculationDataServiceImpl.isOwner(#id, authentication.principal.username))")
    TaxCalculationDataResponseDTO getTaxCalculationDataById(Integer id);

    // Accès restreint : ADMIN/SUPER_ADMIN ou CONTRIBUABLE si c'est sa propre donnée (souvent une méthode interne appelée par d'autres services)
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxCalculationDataServiceImpl.isOwner(#id, authentication.principal.username))")
    TaxCalculationData getTaxCalculationDataEntityById(Integer id);

    // Seulement les ADMIN/SUPER_ADMIN peuvent voir TOUTES les données de calcul
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxCalculationDataResponseDTO> getAllTaxCalculationData();

    // Accès restreint : ADMIN/SUPER_ADMIN ou CONTRIBUABLE si c'est sa propre donnée
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxCalculationDataServiceImpl.isOwner(#id, authentication.principal.username))")
    TaxCalculationDataResponseDTO updateTaxCalculationData(Integer id, TaxCalculationDataUpdateDTO dto);

    // Suppression : Seulement les ADMIN/SUPER_ADMIN
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    void deleteTaxCalculationData(Integer id);

    // Accès restreint : ADMIN/SUPER_ADMIN ou CONTRIBUABLE si c'est sa propre donnée
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxPayerService.getTaxPayerForCurrentUser(authentication.principal.username).taxPayerId == #taxPayerNo)")
    TaxCalculationDataResponseDTO findByBusinessKey(Long taxPayerNo, Integer taxTypeNo, Integer taxPeriodNo);

    // Accès restreint : ADMIN/SUPER_ADMIN ou CONTRIBUABLE si c'est sa propre donnée
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxPayerService.getTaxPayerForCurrentUser(authentication.principal.username).taxPayerId == #taxPayerNo)")
    List<TaxCalculationDataResponseDTO> findByTaxPayerNo(Long taxPayerNo);

    // Pour simplifier, celles-ci seront réservées aux ADMIN/SUPER_ADMIN pour éviter des expositions involontaires de données croisées.
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")    
    List<TaxCalculationDataResponseDTO> findByTaxTypeNo(Integer taxTypeNo); 

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxCalculationDataResponseDTO> findByTaxPeriodNo(Integer taxPeriodNo);

    // Accès restreint : ADMIN/SUPER_ADMIN ou CONTRIBUABLE si c'est sa propre donnée
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxPayerService.getTaxPayerForCurrentUser(authentication.principal.username).taxPayerId == #taxPayerNo)")
    List<TaxCalculationDataResponseDTO> findByTaxPayerNoAndTaxPeriodNo(Long taxPayerNo, Integer taxPeriodNo);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxCalculationDataResponseDTO> findByTaxTypeNoAndTaxPeriodNo(Integer taxTypeNo, Integer taxPeriodNo);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxCalculationDataResponseDTO> findByCalculationDate(LocalDate calculationDate);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxCalculationDataResponseDTO> findByCalculationDateBetween(LocalDate startDate, LocalDate endDate);
}