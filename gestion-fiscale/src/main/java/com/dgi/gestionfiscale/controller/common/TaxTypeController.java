package com.dgi.gestionfiscale.controller.common;

import com.dgi.gestionfiscale.dto.taxtype.TaxTypeCreateDTO;
import com.dgi.gestionfiscale.dto.taxtype.TaxTypeResponseDTO;
import com.dgi.gestionfiscale.dto.taxtype.TaxTypeUpdateDTO;
import com.dgi.gestionfiscale.model.enums.PaymentScheduleType;
import com.dgi.gestionfiscale.service.common.TaxTypeService;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/common/tax-types")
public class TaxTypeController {

    private static final Logger logger = LoggerFactory.getLogger(TaxTypeController.class);
    private final TaxTypeService taxTypeService;

    @Autowired
    public TaxTypeController(TaxTypeService taxTypeService) {
        this.taxTypeService = taxTypeService;
    }

    @PostMapping
    public ResponseEntity<TaxTypeResponseDTO> createTaxType(@Valid @RequestBody TaxTypeCreateDTO dto) {
        TaxTypeResponseDTO responseDto = taxTypeService.createTaxType(dto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.getTaxTypeNo())
                .toUri();
        logger.info("Type d'impôt créé : ID={}", responseDto.getTaxTypeNo());
        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaxTypeResponseDTO> getTaxTypeById(@PathVariable Integer id) {
        TaxTypeResponseDTO responseDto = taxTypeService.getTaxTypeById(id);
        logger.debug("Type d'impôt trouvé par ID : {}", id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/description") // Si présence d'espace, (ex: "Impôt%20sur%20le%20revenu").
    public ResponseEntity<TaxTypeResponseDTO> getTaxTypeByDescription(@RequestParam(name = "description") String description) {
        TaxTypeResponseDTO responseDto = taxTypeService.getTaxTypeByDescription(description);
        logger.debug("Type d'impôt trouvé par description : {}", description);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping
    public ResponseEntity<List<TaxTypeResponseDTO>> getAllTaxTypes() {
        List<TaxTypeResponseDTO> dtoList = taxTypeService.getAllTaxTypes();
        logger.debug("Récupération de {} types d'impôt.", dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "paymentDeadlineDays") //  /api/common/tax-types?paymentDeadlineDays={days}
    public ResponseEntity<List<TaxTypeResponseDTO>> getTaxTypesByPaymentDeadlineDays(
            @RequestParam Integer paymentDeadlineDays) {
        List<TaxTypeResponseDTO> dtoList = taxTypeService.getTaxTypesByPaymentDeadlineDays(paymentDeadlineDays);
        logger.debug("Recherche de types d'impôt par paymentDeadlineDays={} jours terminée, {} trouvé(s).", paymentDeadlineDays, dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "paymentScheduleType") //  /api/common/tax-types?PaymentScheduleType={type}
    public ResponseEntity<List<TaxTypeResponseDTO>> getTaxTypesByPaymentScheduleType(
            @RequestParam PaymentScheduleType paymentScheduleType) { // Accepte l'enum directement
        List<TaxTypeResponseDTO> dtoList = taxTypeService.getTaxTypesByPaymentScheduleType(paymentScheduleType);
        logger.debug("Recherche de types d'impôt par paymentScheduleType={} terminée, {} trouvé(s).", paymentScheduleType, dtoList.size());
        return ResponseEntity.ok(dtoList);
    }


    @PutMapping("/{id}")
    public ResponseEntity<TaxTypeResponseDTO> updateTaxType(@PathVariable Integer id, @Valid @RequestBody TaxTypeUpdateDTO dto) {
        TaxTypeResponseDTO responseDto = taxTypeService.updateTaxType(id, dto);
        logger.info("Type d'impôt mis à jour : ID={}", responseDto.getTaxTypeNo());
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTaxType(@PathVariable Integer id) {
        taxTypeService.deleteTaxType(id);
        logger.info("Type d'impôt supprimé : ID={}", id);
        return ResponseEntity.noContent().build();
    }
}

// Avant de continuer, avoir les méthodes getUsersByDateCreation et getUsersByDateModification serait utile ou efficace?