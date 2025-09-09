package com.dgi.gestionfiscale.service.admin;

import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogCreateDTO;
import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogUpdateDTO;
import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogResponseDTO;
import com.dgi.gestionfiscale.model.ApprovalLog;
import com.dgi.gestionfiscale.model.enums.ActionType;
import com.dgi.gestionfiscale.model.enums.ApprovalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface ApprovalLogService {

    ApprovalLogResponseDTO createApprovalLog(ApprovalLogCreateDTO approvalLogCreateDTO);

    ApprovalLogResponseDTO updateApprovalLog(Integer approvalId, ApprovalLogUpdateDTO approvalLogUpdateDTO);

    ApprovalLogResponseDTO getApprovalLogById(Integer approvalId);

    // Méthode interne pour récupérer l'entité
    ApprovalLog getApprovalLogEntityById(Integer approvalId);

    // Toutes les méthodes qui peuvent retourner de grands ensembles de données utilisent Page et Pageable
    Page<ApprovalLogResponseDTO> getAllApprovalLogs(Pageable pageable);

    Page<ApprovalLogResponseDTO> getApprovalLogsByTableNameAndRecordId(String tableName, Long recordId, Pageable pageable);

    Page<ApprovalLogResponseDTO> getApprovalLogsByTableNameAndRecordIdAndActionType(String tableName, Long recordId, ActionType actionType, Pageable pageable);

    Page<ApprovalLogResponseDTO> getApprovalLogsByStatus(ApprovalStatus status, Pageable pageable);

    Page<ApprovalLogResponseDTO> getApprovalLogsByActionType(ActionType actionType, Pageable pageable);

    Page<ApprovalLogResponseDTO> getApprovalLogsBySubmittedByUserId(Integer userId, Pageable pageable);

    Page<ApprovalLogResponseDTO> getApprovalLogsByApprovedByUserId(Integer userId, Pageable pageable);

    // List pour des requêtes très spécifiques dont le résultat est intrinsèquement limité
    List<ApprovalLogResponseDTO> getApprovalLogsBySubmissionDate(LocalDateTime submissionDate);

    Page<ApprovalLogResponseDTO> getApprovalLogsBySubmissionDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    List<ApprovalLogResponseDTO> getApprovalLogsByApprovalDate(LocalDateTime approvalDate);

    Page<ApprovalLogResponseDTO> getApprovalLogsByApprovalDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    void deleteApprovalLog(Integer approvalId);
}