package com.dgi.gestionfiscale.controller.common;

import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodCreateDTO;
import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodResponseDTO;
import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodUpdateDTO;
import com.dgi.gestionfiscale.service.common.TaxPeriodService;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/common/tax-periods")
public class TaxPeriodController {

    private static final Logger logger = LoggerFactory.getLogger(TaxPeriodController.class);
    private final TaxPeriodService taxPeriodService;

    @Autowired
    public TaxPeriodController(TaxPeriodService taxPeriodService) {
        this.taxPeriodService = taxPeriodService;
    }

    @PostMapping
    public ResponseEntity<TaxPeriodResponseDTO> createTaxPeriod(@Valid @RequestBody TaxPeriodCreateDTO dto) {
        TaxPeriodResponseDTO responseDto = taxPeriodService.createTaxPeriod(dto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.getTaxPeriodNo())
                .toUri();
        logger.info("Période fiscale créée : ID={}, Année={}", responseDto.getTaxPeriodNo(), responseDto.getTperYear());
        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaxPeriodResponseDTO> getTaxPeriodById(@PathVariable Integer id) {
        TaxPeriodResponseDTO responseDto = taxPeriodService.getTaxPeriodById(id);
        logger.debug("Période fiscale trouvée par ID : {}", id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping
    public ResponseEntity<List<TaxPeriodResponseDTO>> getAllTaxPeriods() {
        List<TaxPeriodResponseDTO> dtoList = taxPeriodService.getAllTaxPeriods();
        logger.debug("Récupération de {} périodes fiscales.", dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "year") // /api/common/tax-periods?year=2023
    public ResponseEntity<List<TaxPeriodResponseDTO>> getTaxPeriodsByYear(@RequestParam Integer year) {
        List<TaxPeriodResponseDTO> dtoList = taxPeriodService.getTaxPeriodsByYear(year);
        logger.debug("Recherche de périodes fiscales par année {} terminée, {} trouvé(s).", year, dtoList.size());
        return ResponseEntity.ok(dtoList);
    }
    
    @GetMapping(params = "startDate") // /api/common/tax-periods?startDate=2023-01-01
    public ResponseEntity<List<TaxPeriodResponseDTO>> getTaxPeriodsByStartDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate) {
        List<TaxPeriodResponseDTO> dtoList = taxPeriodService.getTaxPeriodsByStartDate(startDate);
        logger.debug("Recherche de périodes fiscales par date de début {} terminée, {} trouvé(s).", startDate, dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "endDate") // /api/common/tax-periods?endDate=2023-12-31
    public ResponseEntity<List<TaxPeriodResponseDTO>> getTaxPeriodsByEndDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<TaxPeriodResponseDTO> dtoList = taxPeriodService.getTaxPeriodsByEndDate(endDate);
        logger.debug("Recherche de périodes fiscales par date de fin {} terminée, {} trouvé(s).", endDate, dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaxPeriodResponseDTO> updateTaxPeriod(@PathVariable Integer id, @Valid @RequestBody TaxPeriodUpdateDTO dto) {
        TaxPeriodResponseDTO responseDto = taxPeriodService.updateTaxPeriod(id, dto);
        logger.info("Période fiscale mise à jour : ID={}", responseDto.getTaxPeriodNo());
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTaxPeriod(@PathVariable Integer id) {
        taxPeriodService.deleteTaxPeriod(id);
        logger.info("Période fiscale supprimée : ID={}", id);
        return ResponseEntity.noContent().build();
    }
}