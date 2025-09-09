package com.dgi.gestionfiscale.controller.result;

import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationResultCreateDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationResultResponseDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationResultUpdateDTO;
import com.dgi.gestionfiscale.service.taxcalculation.TaxCalculationResultService;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/taxcalculation/tax-calculation-results")
public class TaxCalculationResultController {

    private static final Logger logger = LoggerFactory.getLogger(TaxCalculationResultController.class);
    private final TaxCalculationResultService taxCalculationResultService;

    @Autowired
    public TaxCalculationResultController(TaxCalculationResultService taxCalculationResultService) {
        this.taxCalculationResultService = taxCalculationResultService;
    }

    @PostMapping
    public ResponseEntity<TaxCalculationResultResponseDTO> createTaxCalculationResult(
            @Valid @RequestBody TaxCalculationResultCreateDTO dto) {
        TaxCalculationResultResponseDTO responseDto = taxCalculationResultService.createTaxCalculationResult(dto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.getResultId())
                .toUri();
        logger.info("TaxCalculationResult créé : ID={}", responseDto.getResultId());
        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaxCalculationResultResponseDTO> getTaxCalculationResultById(@PathVariable Integer id) {
        TaxCalculationResultResponseDTO responseDto = taxCalculationResultService.getTaxCalculationResultById(id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping(params = "taxCalculationDataId")
    public ResponseEntity<TaxCalculationResultResponseDTO> findByTaxCalculationDataId(@RequestParam Integer taxCalculationDataId) {
        return taxCalculationResultService.findByTaxCalculationDataId(taxCalculationDataId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping(params = "appliedRateRuleId")
    public ResponseEntity<List<TaxCalculationResultResponseDTO>> findByAppliedRateRuleId(@RequestParam Integer appliedRateRuleId) {
        List<TaxCalculationResultResponseDTO> dtoList = taxCalculationResultService.findByAppliedRateRuleId(appliedRateRuleId);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "calcStatusId")
    public ResponseEntity<List<TaxCalculationResultResponseDTO>> findByCalcStatusId(@RequestParam Integer calcStatusId) {
        List<TaxCalculationResultResponseDTO> dtoList = taxCalculationResultService.findByCalcStatusId(calcStatusId);
        return ResponseEntity.ok(dtoList);
    }
    
    @GetMapping(params = "calculationDatetime")
    public ResponseEntity<List<TaxCalculationResultResponseDTO>> findByCalculationDatetime(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime calculationDatetime) {
        List<TaxCalculationResultResponseDTO> dtoList = taxCalculationResultService.findByCalculationDatetime(calculationDatetime);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/by-calculation-datetime-between")
    public ResponseEntity<List<TaxCalculationResultResponseDTO>> findByCalculationDatetimeBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDateTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDateTime) {
        List<TaxCalculationResultResponseDTO> dtoList = taxCalculationResultService.findByCalculationDatetimeBetween(startDateTime, endDateTime);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping
    public ResponseEntity<List<TaxCalculationResultResponseDTO>> getAllTaxCalculationResults() {
        List<TaxCalculationResultResponseDTO> dtoList = taxCalculationResultService.getAllTaxCalculationResults();
        return ResponseEntity.ok(dtoList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaxCalculationResultResponseDTO> updateTaxCalculationResult(
            @PathVariable Integer id,
            @Valid @RequestBody TaxCalculationResultUpdateDTO dto) {
        TaxCalculationResultResponseDTO responseDto = taxCalculationResultService.updateTaxCalculationResult(id, dto);
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTaxCalculationResult(@PathVariable Integer id) {
        taxCalculationResultService.deleteTaxCalculationResult(id);
        return ResponseEntity.noContent().build();
    }
}