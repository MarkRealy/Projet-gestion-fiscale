package com.dgi.gestionfiscale.controller.admin;

import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogCreateDTO;
import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogUpdateDTO;
import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogResponseDTO;
import com.dgi.gestionfiscale.model.enums.ActionType;
import com.dgi.gestionfiscale.model.enums.ApprovalStatus;
import com.dgi.gestionfiscale.service.admin.ApprovalLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/approval-logs")
@RequiredArgsConstructor
@Tag(name = "ApprovalLog Management", description = "API pour la gestion des journaux d'approbation.")
public class ApprovalLogController {

    private final ApprovalLogService approvalLogService;

    @PostMapping
    @Operation(summary = "Crée un nouvel enregistrement de journal d'approbation")
    public ResponseEntity<ApprovalLogResponseDTO> createApprovalLog(@Valid @RequestBody ApprovalLogCreateDTO approvalLogCreateDTO) {
        ApprovalLogResponseDTO createdLog = approvalLogService.createApprovalLog(approvalLogCreateDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @PutMapping("/{approvalId}")
    @Operation(summary = "Met à jour un enregistrement de journal d'approbation existant par son ID")
    public ResponseEntity<ApprovalLogResponseDTO> updateApprovalLog(
            @PathVariable Integer approvalId,
            @Valid @RequestBody ApprovalLogUpdateDTO approvalLogUpdateDTO) {
        ApprovalLogResponseDTO updatedLog = approvalLogService.updateApprovalLog(approvalId, approvalLogUpdateDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @GetMapping("/{approvalId}")
    @Operation(summary = "Récupère un enregistrement de journal d'approbation par son ID")
    public ResponseEntity<ApprovalLogResponseDTO> getApprovalLogById(@PathVariable Integer approvalId) {
        ApprovalLogResponseDTO log = approvalLogService.getApprovalLogById(approvalId);
        return ResponseEntity.ok(log);
    }

    @GetMapping
    @Operation(summary = "Récupère tous les enregistrements de journal d'approbation avec pagination")
    public ResponseEntity<Page<ApprovalLogResponseDTO>> getAllApprovalLogs(Pageable pageable) {
        Page<ApprovalLogResponseDTO> logs = approvalLogService.getAllApprovalLogs(pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/by-table-record")
    @Operation(summary = "Récupère les journaux d'approbation par nom de table et ID d'enregistrement avec pagination")
    public ResponseEntity<Page<ApprovalLogResponseDTO>> getApprovalLogsByTableNameAndRecordId(
            @RequestParam String tableName,
            @RequestParam Long recordId,
            Pageable pageable) {
        Page<ApprovalLogResponseDTO> logs = approvalLogService.getApprovalLogsByTableNameAndRecordId(tableName, recordId, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/by-table-record-action")
    @Operation(summary = "Récupère les journaux d'approbation par nom de table, ID d'enregistrement et type d'action avec pagination")
    public ResponseEntity<Page<ApprovalLogResponseDTO>> getApprovalLogsByTableNameAndRecordIdAndActionType(
            @RequestParam String tableName,
            @RequestParam Long recordId,
            @RequestParam ActionType actionType,
            Pageable pageable) {
        Page<ApprovalLogResponseDTO> logs = approvalLogService.getApprovalLogsByTableNameAndRecordIdAndActionType(tableName, recordId, actionType, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Récupère les journaux d'approbation par statut avec pagination")
    public ResponseEntity<Page<ApprovalLogResponseDTO>> getApprovalLogsByStatus(
            @PathVariable ApprovalStatus status,
            Pageable pageable) {
        Page<ApprovalLogResponseDTO> logs = approvalLogService.getApprovalLogsByStatus(status, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/action-type/{actionType}")
    @Operation(summary = "Récupère les journaux d'approbation par type d'action avec pagination")
    public ResponseEntity<Page<ApprovalLogResponseDTO>> getApprovalLogsByActionType(
            @PathVariable ActionType actionType,
            Pageable pageable) {
        Page<ApprovalLogResponseDTO> logs = approvalLogService.getApprovalLogsByActionType(actionType, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/submitted-by/{userId}")
    @Operation(summary = "Récupère les journaux d'approbation soumis par un utilisateur avec pagination")
    public ResponseEntity<Page<ApprovalLogResponseDTO>> getApprovalLogsBySubmittedByUserId(
            @PathVariable Integer userId,
            Pageable pageable) {
        Page<ApprovalLogResponseDTO> logs = approvalLogService.getApprovalLogsBySubmittedByUserId(userId, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/approved-by/{userId}")
    @Operation(summary = "Récupère les journaux d'approbation approuvés par un utilisateur avec pagination")
    public ResponseEntity<Page<ApprovalLogResponseDTO>> getApprovalLogsByApprovedByUserId(
            @PathVariable Integer userId,
            Pageable pageable) {
        Page<ApprovalLogResponseDTO> logs = approvalLogService.getApprovalLogsByApprovedByUserId(userId, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/submission-date")
    @Operation(summary = "Récupère les journaux d'approbation par date de soumission exacte")
    public ResponseEntity<List<ApprovalLogResponseDTO>> getApprovalLogsBySubmissionDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime submissionDate) {
        List<ApprovalLogResponseDTO> logs = approvalLogService.getApprovalLogsBySubmissionDate(submissionDate);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/submission-date-between")
    @Operation(summary = "Récupère les journaux d'approbation par intervalle de date de soumission avec pagination")
    public ResponseEntity<Page<ApprovalLogResponseDTO>> getApprovalLogsBySubmissionDateBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            Pageable pageable) {
        Page<ApprovalLogResponseDTO> logs = approvalLogService.getApprovalLogsBySubmissionDateBetween(startDate, endDate, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/approval-date")
    @Operation(summary = "Récupère les journaux d'approbation par date d'approbation exacte")
    public ResponseEntity<List<ApprovalLogResponseDTO>> getApprovalLogsByApprovalDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime approvalDate) {
        List<ApprovalLogResponseDTO> logs = approvalLogService.getApprovalLogsByApprovalDate(approvalDate);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/approval-date-between")
    @Operation(summary = "Récupère les journaux d'approbation par intervalle de date d'approbation avec pagination")
    public ResponseEntity<Page<ApprovalLogResponseDTO>> getApprovalLogsByApprovalDateBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            Pageable pageable) {
        Page<ApprovalLogResponseDTO> logs = approvalLogService.getApprovalLogsByApprovalDateBetween(startDate, endDate, pageable);
        return ResponseEntity.ok(logs);
    }

    @DeleteMapping("/{approvalId}")
    @Operation(summary = "Supprime un enregistrement de journal d'approbation par son ID")
    public ResponseEntity<Void> deleteApprovalLog(@PathVariable Integer approvalId) {
        approvalLogService.deleteApprovalLog(approvalId);
        return ResponseEntity.noContent().build();
    }
}