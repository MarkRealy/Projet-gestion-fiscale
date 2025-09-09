package com.dgi.gestionfiscale.controller.common;

// Import Service, DTOs
import com.dgi.gestionfiscale.service.taxrulechange.TaxRuleChangeService;
import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeCreateDTO;
import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeUpdateDTO;
import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeResponseDTO;
// Import Validation
import jakarta.validation.Valid;
// Imports Spring et autres
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
// Imports Java et Logging
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/taxrulechange/tax-rule-changes")
public class TaxRuleChangeController {

    private static final Logger logger = LoggerFactory.getLogger(TaxRuleChangeController.class);
    private final TaxRuleChangeService taxRuleChangeService;

    @Autowired
    public TaxRuleChangeController(TaxRuleChangeService taxRuleChangeService) {
        this.taxRuleChangeService = taxRuleChangeService;
    }

    @PostMapping
    public ResponseEntity<TaxRuleChangeResponseDTO> createTaxRuleChange(@Valid @RequestBody TaxRuleChangeCreateDTO dto) {
        TaxRuleChangeResponseDTO responseDto = taxRuleChangeService.createTaxRuleChange(dto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.getRuleId())
                .toUri();
        logger.info("Règle d'imposition créée : ID={}", responseDto.getRuleId());
        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaxRuleChangeResponseDTO> getTaxRuleChangeById(@PathVariable Integer id) {
        TaxRuleChangeResponseDTO responseDto = taxRuleChangeService.getTaxRuleChangeById(id);
        logger.debug("Règle trouvée par ID : {}", id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping
    public ResponseEntity<List<TaxRuleChangeResponseDTO>> getAllTaxRuleChanges() {
        List<TaxRuleChangeResponseDTO> dtoList = taxRuleChangeService.getAllTaxRuleChanges();
        logger.debug("Récupération de {} règles d'imposition.", dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaxRuleChangeResponseDTO> updateTaxRuleChange(@PathVariable Integer id, @Valid @RequestBody TaxRuleChangeUpdateDTO dto) {
        TaxRuleChangeResponseDTO responseDto = taxRuleChangeService.updateTaxRuleChange(id, dto);
        logger.info("Règle d'imposition mise à jour : ID={}", responseDto.getRuleId());
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTaxRuleChange(@PathVariable Integer id) {
        taxRuleChangeService.deleteTaxRuleChange(id);
        logger.info("Règle d'imposition supprimée : ID={}", id);
        return ResponseEntity.noContent().build();
    }

    // --- Endpoints pour les requêtes spécifiques ---
    
    @GetMapping("/query/current-effective-rules")
    public ResponseEntity<List<TaxRuleChangeResponseDTO>> getCurrentEffectiveRules(
            @RequestParam Integer taxTypeId,
            @RequestParam String ruleName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate searchDate) {
        logger.debug("Requête /query/current-effective-rules: TypeID={}, RuleName={}, Date={}", taxTypeId, ruleName, searchDate);
        List<TaxRuleChangeResponseDTO> dtoList = taxRuleChangeService.getCurrentEffectiveRules(taxTypeId, ruleName, searchDate);
        return ResponseEntity.ok(dtoList); 
    }


    @GetMapping("/query/history")
    public ResponseEntity<List<TaxRuleChangeResponseDTO>> getHistoryByTaxTypeAndRule(
            @RequestParam Integer taxTypeId,
            @RequestParam String ruleName) {
        logger.debug("Requête /query/history: TypeID={}, RuleName={}", taxTypeId, ruleName);
        List<TaxRuleChangeResponseDTO> dtoList = taxRuleChangeService.getHistoryByTaxTypeAndRule(taxTypeId, ruleName);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/query/history-up-to-date")
    public ResponseEntity<List<TaxRuleChangeResponseDTO>> getRulesHistoryUpToDate(
            @RequestParam Integer taxTypeId,
            @RequestParam String ruleName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateLimite) {
        logger.debug("Requête /query/history-up-to-date: TypeID={}, RuleName={}, DateLimite={}", taxTypeId, ruleName, dateLimite);
        List<TaxRuleChangeResponseDTO> dtoList = taxRuleChangeService.getRulesHistoryUpToDate(taxTypeId, ruleName, dateLimite);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/query/effective-during-year")
    public ResponseEntity<List<TaxRuleChangeResponseDTO>> getRulesEffectiveDuringYear(
            @RequestParam Integer taxTypeId,
            @RequestParam String ruleName,
            @RequestParam Integer year) { // Accepte Integer directement, Spring le convertira
        logger.debug("Requête /query/effective-during-year: TypeID={}, Nom={}, Année={}", taxTypeId, ruleName, year);
        // La conversion String -> LocalDate pour l'année est faite dans le service maintenant.
        // Le service lèvera IllegalArgumentException si l'année est invalide.
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);
        List<TaxRuleChangeResponseDTO> dtoList = taxRuleChangeService.getRulesEffectiveDuringYear(taxTypeId, ruleName, startDate, endDate);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/query/by-effective-date")
    public ResponseEntity<List<TaxRuleChangeResponseDTO>> getTaxRuleChangesByEffectiveDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate effectiveDate) {
        logger.debug("Requête /query/by-effective-date: DateEffet={}", effectiveDate);
        List<TaxRuleChangeResponseDTO> dtoList = taxRuleChangeService.getTaxRuleChangesByEffectiveDate(effectiveDate);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/query/by-end-date")
    public ResponseEntity<List<TaxRuleChangeResponseDTO>> getTaxRuleChangesByEndDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        logger.debug("Requête /query/by-end-date: DateFin={}", endDate);
        List<TaxRuleChangeResponseDTO> dtoList = taxRuleChangeService.getTaxRuleChangesByEndDate(endDate);
        return ResponseEntity.ok(dtoList);
    }
}