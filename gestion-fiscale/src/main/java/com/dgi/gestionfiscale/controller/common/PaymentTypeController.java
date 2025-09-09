package com.dgi.gestionfiscale.controller.common;

// Import Service, DTOs, Mapper
import com.dgi.gestionfiscale.service.common.PaymentTypeService;
import com.dgi.gestionfiscale.dto.paymenttype.PaymentTypeCreateDTO;
import com.dgi.gestionfiscale.dto.paymenttype.PaymentTypeUpdateDTO;
import com.dgi.gestionfiscale.dto.paymenttype.PaymentTypeResponseDTO;
import com.dgi.gestionfiscale.mapper.PaymentTypeMapper;
// Import Validation
import jakarta.validation.Valid;
// Imports Spring et autres
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
// Imports Java et Logging
import java.net.URI;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/common/payment-types")
public class PaymentTypeController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentTypeController.class);
    private final PaymentTypeService paymentTypeService;

    @Autowired
    public PaymentTypeController(PaymentTypeService paymentTypeService) {
        this.paymentTypeService = paymentTypeService;
    }

    @PostMapping
    public ResponseEntity<PaymentTypeResponseDTO> createPaymentType(@Valid @RequestBody PaymentTypeCreateDTO dto) {
        PaymentTypeResponseDTO responseDto = paymentTypeService.createPaymentType(dto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.getPaymentTypeNo())
                .toUri();
        logger.info("Type de paiement créé : ID={}", responseDto.getPaymentTypeNo());
        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentTypeResponseDTO> getPaymentTypeById(@PathVariable Integer id) {
        PaymentTypeResponseDTO responseDto = paymentTypeService.getPaymentTypeById(id);
        logger.debug("Type de paiement trouvé par ID : {}", id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/description")
    public ResponseEntity<PaymentTypeResponseDTO> getPaymentTypeByDescription(@RequestParam(name = "description") String description) {
        PaymentTypeResponseDTO responseDto = paymentTypeService.getPaymentTypeByDescription(description);
        logger.debug("Type de paiement trouvé par description : {}", description);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping
    public ResponseEntity<List<PaymentTypeResponseDTO>> getAllPaymentTypes() {
        List<PaymentTypeResponseDTO> dtoList = paymentTypeService.getAllPaymentTypes();
        logger.debug("Récupération de {} types de paiement.", dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaymentTypeResponseDTO> updatePaymentType(
            @PathVariable Integer id, 
            @Valid @RequestBody PaymentTypeUpdateDTO dto) {
        PaymentTypeResponseDTO responseDto = paymentTypeService.updatePaymentType(id, dto);
        logger.info("Type de paiement mis à jour : ID={}", responseDto.getPaymentTypeNo());
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaymentType(@PathVariable Integer id) {
        paymentTypeService.deletePaymentType(id);
        logger.info("Type de paiement supprimé : ID={}", id);
        return ResponseEntity.noContent().build();
    }
}