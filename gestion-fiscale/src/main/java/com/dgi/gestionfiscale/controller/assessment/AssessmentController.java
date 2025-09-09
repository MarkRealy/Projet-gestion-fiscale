package com.dgi.gestionfiscale.controller.assessment;

import com.dgi.gestionfiscale.dto.assessment.AssessmentCreateDTO;
import com.dgi.gestionfiscale.dto.assessment.AssessmentResponseDTO;
import com.dgi.gestionfiscale.dto.assessment.AssessmentUpdateDTO;
import com.dgi.gestionfiscale.model.enums.PaymentStatus;
import com.dgi.gestionfiscale.model.enums.DeclarationStatus;
import com.dgi.gestionfiscale.service.assessment.AssessmentService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/assessment/assessments")
@Slf4j
public class AssessmentController {

    private final AssessmentService assessmentService;

    @Autowired
    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @PostMapping
    public ResponseEntity<AssessmentResponseDTO> createAssessment(@Valid @RequestBody AssessmentCreateDTO dto) {
        AssessmentResponseDTO responseDto = assessmentService.createAssessment(dto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.getAssessNo())
                .toUri();
        log.info("Assessment créé : Assess No={}", responseDto.getAssessNo());
        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssessmentResponseDTO> getAssessmentById(@PathVariable Long id) {
        AssessmentResponseDTO responseDto = assessmentService.getAssessmentById(id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping(params = {"taxPayerNo", "taxPeriodNo"})
    public ResponseEntity<AssessmentResponseDTO> findByBusinessKey(
            @RequestParam Long taxPayerNo,
            @RequestParam Integer taxPeriodNo) {
        return assessmentService.findByBusinessKey(taxPayerNo, taxPeriodNo)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping(params = "declarationStatus")
    public ResponseEntity<List<AssessmentResponseDTO>> findByDeclarationStatus(@RequestParam DeclarationStatus declarationStatus) {
        List<AssessmentResponseDTO> dtoList = assessmentService.findByDeclarationStatus(declarationStatus);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "paymentStatus")
    public ResponseEntity<List<AssessmentResponseDTO>> findByPaymentStatus(@RequestParam PaymentStatus paymentStatus) {
        List<AssessmentResponseDTO> dtoList = assessmentService.findByPaymentStatus(paymentStatus);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "paymentDate")
    public ResponseEntity<List<AssessmentResponseDTO>> findByPaymentDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate paymentDate) {
        List<AssessmentResponseDTO> dtoList = assessmentService.findByPaymentDate(paymentDate);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "paymentDueDate")
    public ResponseEntity<List<AssessmentResponseDTO>> findByPaymentDueDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate paymentDueDate) {
        List<AssessmentResponseDTO> dtoList = assessmentService.findByPaymentDueDate(paymentDueDate);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/by-payment-due-date-between")
    public ResponseEntity<List<AssessmentResponseDTO>> findByPaymentDueDateBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<AssessmentResponseDTO> dtoList = assessmentService.findByPaymentDueDateBetween(startDate, endDate);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "assessmentDate")
    public ResponseEntity<List<AssessmentResponseDTO>> findByAssessmentDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate assessmentDate) {
        List<AssessmentResponseDTO> dtoList = assessmentService.findByAssessmentDate(assessmentDate);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/by-assessment-date-between")
    public ResponseEntity<List<AssessmentResponseDTO>> findByAssessmentDateBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<AssessmentResponseDTO> dtoList = assessmentService.findByAssessmentDateBetween(startDate, endDate);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "taxPayerNo")
    public ResponseEntity<List<AssessmentResponseDTO>> findByTaxPayerId(@RequestParam Long taxPayerNo) {
        List<AssessmentResponseDTO> dtoList = assessmentService.findByTaxPayerId(taxPayerNo);
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping(params = "taxPeriodNo")
    public ResponseEntity<List<AssessmentResponseDTO>> findByTaxPeriodId(@RequestParam Integer taxPeriodNo) {
        List<AssessmentResponseDTO> dtoList = assessmentService.findByTaxPeriodId(taxPeriodNo);
        return ResponseEntity.ok(dtoList);
    }

    // Rechercher les assessments qui contiennent un détail pour un certain taxTypeNo
    @GetMapping(path = "/by-tax-type", params = "taxTypeNo")
    public ResponseEntity<List<AssessmentResponseDTO>> findByTaxTypeId(@RequestParam Integer taxTypeNo) {
        List<AssessmentResponseDTO> dtoList = assessmentService.findByTaxTypeId(taxTypeNo);
        return ResponseEntity.ok(dtoList);
    }

    // Rechercher l'assessment qui contient un certain resultId dans ses détails
    @GetMapping(path = "/by-tax-calculation-result", params = "taxCalculationResultId")
    public ResponseEntity<AssessmentResponseDTO> findByTaxCalculationResultId(@RequestParam Integer taxCalculationResultId) {
        return assessmentService.findByTaxCalculationResultId(taxCalculationResultId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<AssessmentResponseDTO>> getAllAssessments() {
        List<AssessmentResponseDTO> dtoList = assessmentService.getAllAssessments();
        return ResponseEntity.ok(dtoList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssessmentResponseDTO> updateAssessment(
            @PathVariable Long id,
            @Valid @RequestBody AssessmentUpdateDTO dto) {
        AssessmentResponseDTO responseDto = assessmentService.updateAssessment(id, dto);
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAssessment(@PathVariable Long id) {
        assessmentService.deleteAssessment(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/submit")
    public ResponseEntity<AssessmentResponseDTO> submitAssessment(@PathVariable Long id) {
        AssessmentResponseDTO responseDto = assessmentService.submitAssessment(id);
        return ResponseEntity.ok(responseDto);
    }

    @PutMapping("/{id}/validate")
    public ResponseEntity<AssessmentResponseDTO> validateAssessment(@PathVariable Long id) {
        AssessmentResponseDTO responseDto = assessmentService.validateAssessment(id);
        return ResponseEntity.ok(responseDto);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<AssessmentResponseDTO> cancelAssessment(@PathVariable Long id) {
        AssessmentResponseDTO responseDto = assessmentService.cancelAssessment(id);
        return ResponseEntity.ok(responseDto);
    }

    @PutMapping("/{id}/payment-status")
    public ResponseEntity<AssessmentResponseDTO> updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam PaymentStatus newStatus) {
        AssessmentResponseDTO responseDto = assessmentService.updatePaymentStatus(id, newStatus);
        return ResponseEntity.ok(responseDto);
    }
}