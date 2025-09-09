package com.dgi.gestionfiscale.controller.taxcalculation;

import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationDataCreateDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationDataResponseDTO;
import com.dgi.gestionfiscale.dto.taxcalculation.TaxCalculationDataUpdateDTO;
import com.dgi.gestionfiscale.service.taxcalculation.TaxCalculationDataService;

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
@RequestMapping("/api/taxcalculation/tax-calculation-datas")
public class TaxCalculationDataController {

    private static final Logger logger = LoggerFactory.getLogger(TaxCalculationDataController.class);
    private final TaxCalculationDataService taxCalculationDataService;

    @Autowired
    public TaxCalculationDataController(TaxCalculationDataService taxCalculationDataService) {
        this.taxCalculationDataService = taxCalculationDataService;
    }

    @PostMapping
    public ResponseEntity<TaxCalculationDataResponseDTO> createTaxCalculationData(
            @Valid @RequestBody TaxCalculationDataCreateDTO dto) {
        TaxCalculationDataResponseDTO responseDto = taxCalculationDataService.createTaxCalculationData(dto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.getCalculationId())
                .toUri();
        logger.info("TaxCalculationData créé : ID={}", responseDto.getCalculationId());
        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaxCalculationDataResponseDTO> getTaxCalculationDataById(@PathVariable Integer id) {
        TaxCalculationDataResponseDTO responseDto = taxCalculationDataService.getTaxCalculationDataById(id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/by-business-key")
    public ResponseEntity<TaxCalculationDataResponseDTO> getTaxCalculationDataByBusinessKey(
            @RequestParam Long taxPayerNo,
            @RequestParam Integer taxTypeNo,
            @RequestParam Integer taxPeriodNo) {
        TaxCalculationDataResponseDTO dto = taxCalculationDataService.findByBusinessKey(taxPayerNo, taxTypeNo, taxPeriodNo);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<List<TaxCalculationDataResponseDTO>> getAllTaxCalculationData() {
        List<TaxCalculationDataResponseDTO> dtoList = taxCalculationDataService.getAllTaxCalculationData();
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "taxPayerNo") // Différencié par la présence du paramètre
    public ResponseEntity<List<TaxCalculationDataResponseDTO>> getTaxCalculationDataByTaxPayer(@RequestParam Long taxPayerNo) {
        List<TaxCalculationDataResponseDTO> dtoList = taxCalculationDataService.findByTaxPayerNo(taxPayerNo);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "taxTypeNo")
    public ResponseEntity<List<TaxCalculationDataResponseDTO>> getTaxCalculationDataByTaxType(@RequestParam Integer taxTypeNo) {
        List<TaxCalculationDataResponseDTO> dtoList = taxCalculationDataService.findByTaxTypeNo(taxTypeNo);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "taxPeriodNo")
    public ResponseEntity<List<TaxCalculationDataResponseDTO>> getTaxCalculationDataByTaxPeriod(@RequestParam Integer taxPeriodNo) {
        List<TaxCalculationDataResponseDTO> dtoList = taxCalculationDataService.findByTaxPeriodNo(taxPeriodNo);
        return ResponseEntity.ok(dtoList);
    }
    
    @GetMapping(params = {"taxPayerNo", "taxPeriodNo"})
    public ResponseEntity<List<TaxCalculationDataResponseDTO>> getTaxCalculationDataByTaxPayerAndTaxPeriod(
        @RequestParam Long taxPayerNo, 
        @RequestParam Integer taxPeriodNo) {
        List<TaxCalculationDataResponseDTO> dtoList = taxCalculationDataService.findByTaxPayerNoAndTaxPeriodNo(taxPayerNo, taxPeriodNo);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = {"taxTypeNo", "taxPeriodNo"})
    public ResponseEntity<List<TaxCalculationDataResponseDTO>> getTaxCalculationDataByTaxTypeAndTaxPeriod(
        @RequestParam Integer taxTypeNo, 
        @RequestParam Integer taxPeriodNo) {
        List<TaxCalculationDataResponseDTO> dtoList = taxCalculationDataService.findByTaxTypeNoAndTaxPeriodNo(taxTypeNo, taxPeriodNo);
        return ResponseEntity.ok(dtoList);
    }


    @GetMapping(params = "calculationDate")
    public ResponseEntity<List<TaxCalculationDataResponseDTO>> getByCalculationDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate calculationDate) {
        List<TaxCalculationDataResponseDTO> dtoList = taxCalculationDataService.findByCalculationDate(calculationDate);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/by-calculation-date-between")
    public ResponseEntity<List<TaxCalculationDataResponseDTO>> findByCalculationDateBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<TaxCalculationDataResponseDTO> dtoList = taxCalculationDataService.findByCalculationDateBetween(startDate, endDate);
        return ResponseEntity.ok(dtoList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaxCalculationDataResponseDTO> updateTaxCalculationData(
            @PathVariable Integer id, 
            @Valid @RequestBody TaxCalculationDataUpdateDTO dto) {
        TaxCalculationDataResponseDTO responseDto = taxCalculationDataService.updateTaxCalculationData(id, dto);
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTaxCalculationData(@PathVariable Integer id) {
        taxCalculationDataService.deleteTaxCalculationData(id);
        return ResponseEntity.noContent().build();
    }
}