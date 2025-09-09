package com.dgi.gestionfiscale.service.taxcalculation;

import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationResultCreateDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationResultResponseDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationResultUpdateDTO;
import com.dgi.gestionfiscale.model.TaxCalculationResult;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TaxCalculationResultService {
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    TaxCalculationResultResponseDTO createTaxCalculationResult(TaxCalculationResultCreateDTO dto);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxCalculationResultServiceImpl.isOwner(#resultId, authentication.principal.username))")
    TaxCalculationResultResponseDTO getTaxCalculationResultById(Integer resultId);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxCalculationResultServiceImpl.isOwner(#resultId, authentication.principal.username))")
    TaxCalculationResult getTaxCalculationResultEntityById(Integer resultId);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN') or (hasRole('CONTRIBUABLE') and @taxCalculationResultServiceImpl.isOwnerByTaxCalculationDataId(#taxCalculationDataId, authentication.principal.username))")
    Optional<TaxCalculationResultResponseDTO> findByTaxCalculationDataId(Integer taxCalculationDataId);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxCalculationResultResponseDTO> findByAppliedRateRuleId(Integer ruleId);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxCalculationResultResponseDTO> findByCalcStatusId(Integer calcStatusNo);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxCalculationResultResponseDTO> findByCalculationDatetime(LocalDateTime calculationDatetime);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxCalculationResultResponseDTO> findByCalculationDatetimeBetween(LocalDateTime startDateTime, LocalDateTime endDateTime);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    List<TaxCalculationResultResponseDTO> getAllTaxCalculationResults();

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    TaxCalculationResultResponseDTO updateTaxCalculationResult(Integer id, TaxCalculationResultUpdateDTO dto);

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    void deleteTaxCalculationResult(Integer id);
}