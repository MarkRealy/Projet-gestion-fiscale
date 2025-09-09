package com.dgi.gestionfiscale.controller.admin;

// Import Enums, Service, DTOs
import com.dgi.gestionfiscale.model.enums.EntityType;
import com.dgi.gestionfiscale.model.enums.RegimeFiscal;
import com.dgi.gestionfiscale.service.taxpayer.TaxPayerService;
import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerCreateDTO;
import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerUpdateDTO;
import com.dgi.gestionfiscale.dto.taxpayer.TaxPayerResponseDTO;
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
@RequestMapping("/api/admin/tax-payers")
public class TaxPayerController {

    private static final Logger logger = LoggerFactory.getLogger(TaxPayerController.class);
    private final TaxPayerService taxPayerService;

    @Autowired
    public TaxPayerController(TaxPayerService taxPayerService) {
        this.taxPayerService = taxPayerService;
    }

    @PostMapping
    public ResponseEntity<TaxPayerResponseDTO> createTaxPayer(@Valid @RequestBody TaxPayerCreateDTO dto) {
        TaxPayerResponseDTO responseDto = taxPayerService.createTaxPayer(dto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.getTaxPayerNo())
                .toUri();
        logger.info("Contribuable créé : ID={}", responseDto.getTaxPayerNo());
        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaxPayerResponseDTO> getTaxPayerById(@PathVariable Long id) {
        TaxPayerResponseDTO responseDto = taxPayerService.getTaxPayerById(id);
        logger.debug("Contribuable trouvé par ID : {}", id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/nif")
    public ResponseEntity<TaxPayerResponseDTO> getTaxPayerByNif(@RequestParam(name = "nif") String nif) {
        TaxPayerResponseDTO responseDto = taxPayerService.getTaxPayerByNif(nif);
        logger.debug("Contribuable trouvé par NIF : {}", nif);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping
    public ResponseEntity<List<TaxPayerResponseDTO>> getAllTaxPayers() {
        List<TaxPayerResponseDTO> dtoList = taxPayerService.getAllTaxPayers();
        logger.debug("Récupération de {} contribuables.", dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "registrationDate")
    public ResponseEntity<List<TaxPayerResponseDTO>> findTaxPayersByRegistrationDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registrationDate) {
        List<TaxPayerResponseDTO> dtoList = taxPayerService.findTaxPayersByRegistrationDate(registrationDate);
        logger.debug("Recherche de contribuables par date d'inscription {} terminée, {} trouvé(s).", registrationDate, dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "entityType")
    public ResponseEntity<List<TaxPayerResponseDTO>> findTaxPayersByEntityType(
            @RequestParam EntityType entityType) {
        List<TaxPayerResponseDTO> dtoList = taxPayerService.findTaxPayersByEntityType(entityType);
        logger.debug("Recherche de contribuables par type d'entité {} terminée, {} trouvé(s).", entityType, dtoList.size());
        return ResponseEntity.ok(dtoList);
    }
    
    @GetMapping(params = "estSalarie")
    public ResponseEntity<List<TaxPayerResponseDTO>> findTaxPayersByEstSalarie(
            @RequestParam boolean estSalarie) {
        List<TaxPayerResponseDTO> dtoList = taxPayerService.findTaxPayersByEstSalarie(estSalarie);
        logger.debug("Recherche de contribuables par 'est salarié'={} terminée, {} trouvé(s).", estSalarie, dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "regimeFiscal")
    public ResponseEntity<List<TaxPayerResponseDTO>> findTaxPayersByRegimeFiscal(
            @RequestParam(required = false) RegimeFiscal regimeFiscal) { // Rend le paramètre optionnel
        List<TaxPayerResponseDTO> dtoList = taxPayerService.findTaxPayersByRegimeFiscal(regimeFiscal);
        logger.debug("Recherche de contribuables par régime fiscal {} terminée, {} trouvé(s).", regimeFiscal, dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaxPayerResponseDTO> updateTaxPayer(@PathVariable Long id, @Valid @RequestBody TaxPayerUpdateDTO dto) {
        TaxPayerResponseDTO responseDto = taxPayerService.updateTaxPayer(id, dto);
        logger.info("Contribuable mis à jour : ID={}", responseDto.getTaxPayerNo());
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTaxPayerById(@PathVariable Long id) {
        taxPayerService.deleteTaxPayerById(id);
        logger.info("Contribuable supprimé par ID: {}", id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/nif")
    public ResponseEntity<Void> deleteTaxPayerByNif(@RequestParam(name = "nif") String nif) {
        taxPayerService.deleteTaxPayerByNif(nif);
        logger.info("Contribuable supprimé par NIF: {}", nif);
        return ResponseEntity.noContent().build();
    }
}