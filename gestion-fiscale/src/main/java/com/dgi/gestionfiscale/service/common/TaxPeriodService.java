package com.dgi.gestionfiscale.service.common;

import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodCreateDTO;
import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodResponseDTO;
import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodUpdateDTO;
import com.dgi.gestionfiscale.model.TaxPeriod;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaxPeriodService {
    TaxPeriodResponseDTO createTaxPeriod(TaxPeriodCreateDTO dto);
    TaxPeriodResponseDTO getTaxPeriodById(Integer id);
    TaxPeriod getTaxPeriodEntityById(Integer id);
    List<TaxPeriodResponseDTO> getTaxPeriodsByYear(Integer year);
    List<TaxPeriodResponseDTO> getAllTaxPeriods();
    TaxPeriodResponseDTO updateTaxPeriod(Integer id, TaxPeriodUpdateDTO dto);
    void deleteTaxPeriod(Integer id);
    List<TaxPeriodResponseDTO> getTaxPeriodsByStartDate(LocalDate startDate);
    List<TaxPeriodResponseDTO> getTaxPeriodsByEndDate(LocalDate endDate);
    TaxPeriod getCurrentTaxPeriod();
}