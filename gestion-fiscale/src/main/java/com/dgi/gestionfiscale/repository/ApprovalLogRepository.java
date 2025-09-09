package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.ApprovalLog;
import com.dgi.gestionfiscale.model.User;
import com.dgi.gestionfiscale.model.enums.ActionType;
import com.dgi.gestionfiscale.model.enums.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalLogRepository extends JpaRepository<ApprovalLog, Integer> {
    Page<ApprovalLog> findByTableNameAndRecordId(String tableName, Long recordId, Pageable pageable);
    Page<ApprovalLog> findByTableNameAndRecordIdAndActionType(String tableName, Long recordId, ActionType actionType, Pageable pageable);
    Page<ApprovalLog> findByApprovalStatus(ApprovalStatus approvalStatus, Pageable pageable);
    Page<ApprovalLog> findByActionType(ActionType actionType, Pageable pageable);
    Page<ApprovalLog> findBySubmittedByUser_UserId(Integer userId, Pageable pageable);
    Page<ApprovalLog> findByApprovedByUser_UserId(Integer userId, Pageable pageable);
    Page<ApprovalLog> findBySubmissionDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    Page<ApprovalLog> findByApprovalDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    List<ApprovalLog> findBySubmissionDate(LocalDateTime submissionDate);
    List<ApprovalLog> findByApprovalDate(LocalDateTime approvalDate);

    boolean existsByTableNameAndRecordIdAndActionTypeAndSubmittedByUser_UserId(String tableName, Long recordId, ActionType actionType, Integer submittedByUserId);

    Optional<ApprovalLog> findByTableNameAndRecordIdAndActionTypeAndSubmittedByUser_UserId(String tableName, Long recordId, ActionType actionType, Integer submittedByUserId);

    Optional<ApprovalLog> findByTableNameAndRecordIdAndApprovalStatus(String tableName,Long recordId, ApprovalStatus approvalStatus);
    
    boolean existsBySubmittedByUser_UserId(Integer userId);
    boolean existsByApprovedByUser_UserId(Integer userId);
}