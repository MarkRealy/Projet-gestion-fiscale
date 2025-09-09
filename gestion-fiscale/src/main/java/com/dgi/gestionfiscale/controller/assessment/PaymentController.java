package com.dgi.gestionfiscale.controller.assessment;

import com.dgi.gestionfiscale.dto.assessment.PaymentCreateDTO;
import com.dgi.gestionfiscale.dto.assessment.PaymentResponseDTO;
import com.dgi.gestionfiscale.dto.assessment.PaymentUpdateDTO;
import com.dgi.gestionfiscale.service.assessment.PaymentService;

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
@RequestMapping("/api/assessment/payments") // Chemin de base pour les Paiements
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    private final PaymentService paymentService;

    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // --- Endpoint pour créer un paiement (utilise processPayment du Service) ---
    @PostMapping
    public ResponseEntity<PaymentResponseDTO> createPayment(@Valid @RequestBody PaymentCreateDTO dto) {
        // Appel de la nouvelle méthode processPayment dans le service
        PaymentResponseDTO responseDto = paymentService.processPayment(dto);
        // Payment utilise un Integer comme PK (id)
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.getPaymentId()) // Utiliser getPaymentId() de la PK de Payment
                .toUri();
        logger.info("Paiement créé : ID={}", responseDto.getPaymentId());
        return ResponseEntity.created(location).body(responseDto);
    }

    // --- Endpoints Read ---

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponseDTO> getPaymentById(@PathVariable Integer id) {
        PaymentResponseDTO responseDto = paymentService.getPaymentById(id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping(params = "assessmentId") // Rechercher les paiements d'un Assessment par son ID (AssessNo)
    public ResponseEntity<List<PaymentResponseDTO>> findByAssessmentId(@RequestParam Integer assessmentId) {
        List<PaymentResponseDTO> dtoList = paymentService.findByAssessmentNo(assessmentId);
        return ResponseEntity.ok(dtoList);
    }

     @GetMapping(params = "paymentDate") // Rechercher les paiements par date exacte
     public ResponseEntity<List<PaymentResponseDTO>> findByPaymentDate(
         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate paymentDate) {
         List<PaymentResponseDTO> dtoList = paymentService.findByPaymentDate(paymentDate);
         return ResponseEntity.ok(dtoList);
     }

     @GetMapping("/by-payment-date-between") // Rechercher les paiements par plage de dates
     public ResponseEntity<List<PaymentResponseDTO>> findByPaymentDateBetween(
             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
         List<PaymentResponseDTO> dtoList = paymentService.findByPaymentDateBetween(startDate, endDate);
         return ResponseEntity.ok(dtoList);
     }

    @GetMapping(params = "userId") // Rechercher les paiements enregistrés par un utilisateur par son ID
    public ResponseEntity<List<PaymentResponseDTO>> findByUserId(@RequestParam Integer userId) {
        List<PaymentResponseDTO> dtoList = paymentService.findByUserId(userId);
        return ResponseEntity.ok(dtoList);
    }

     @GetMapping(params = "username") // Rechercher les paiements enregistrés par un nom d'utilisateur
     public ResponseEntity<List<PaymentResponseDTO>> findByUsername(@RequestParam String username) {
         List<PaymentResponseDTO> dtoList = paymentService.findByUsername(username);
         return ResponseEntity.ok(dtoList);
     }

    @GetMapping // Récupérer tous les paiements (potentiellement paginé/filtré dans une application réelle)
    public ResponseEntity<List<PaymentResponseDTO>> getAllPayments() {
        List<PaymentResponseDTO> dtoList = paymentService.getAllPayments();
        return ResponseEntity.ok(dtoList);
    }

    // --- Endpoint Update ---
    // Note : Ce endpoint ne gère que la mise à jour des champs qui ne modifient pas
    // le montant payé ou la date de paiement (ex: referenceNo, notes).
    // Des méthodes de service dédiées seraient nécessaires pour gérer les corrections
    // qui affectent le montant ou la date (avec la logique de mise à jour de l'Assessment).

    @PutMapping("/{id}")
    public ResponseEntity<PaymentResponseDTO> updatePayment(
            @PathVariable Integer id,
            @Valid @RequestBody PaymentUpdateDTO dto) {
        PaymentResponseDTO responseDto = paymentService.updatePayment(id, dto);
        return ResponseEntity.ok(responseDto);
    }

    // --- Endpoint Delete ---

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(@PathVariable Integer id) {
        paymentService.deletePayment(id);
        return ResponseEntity.noContent().build();
    }
}