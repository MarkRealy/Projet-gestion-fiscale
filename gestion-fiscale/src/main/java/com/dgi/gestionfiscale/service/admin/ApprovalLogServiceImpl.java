package com.dgi.gestionfiscale.service.admin;

import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogCreateDTO;
import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogUpdateDTO;
import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogResponseDTO;
import com.dgi.gestionfiscale.exception.alreadyexist.ApprovalLogAlreadyExistsException;
import com.dgi.gestionfiscale.exception.notfound.ApprovalLogNotFoundException;
import com.dgi.gestionfiscale.mapper.ApprovalLogMapper;
import com.dgi.gestionfiscale.model.ApprovalLog;
import com.dgi.gestionfiscale.model.User;
import com.dgi.gestionfiscale.model.enums.ActionType;
import com.dgi.gestionfiscale.model.enums.ApprovalStatus;
import com.dgi.gestionfiscale.repository.ApprovalLogRepository;
import com.dgi.gestionfiscale.service.security.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApprovalLogServiceImpl implements ApprovalLogService {

    private final ApprovalLogRepository approvalLogRepository;
    private final UserService userService;
    private final ApprovalLogMapper approvalLogMapper;

    @Override
    @Transactional
    public ApprovalLogResponseDTO createApprovalLog(ApprovalLogCreateDTO approvalLogCreateDTO) {
        Assert.notNull(approvalLogCreateDTO, "ApprovalLogCreateDTO ne peut pas être null.");
        Assert.notNull(approvalLogCreateDTO.getSubmittedByUserId(), "Submitted By User ID ne peut pas être null.");
        Assert.notNull(approvalLogCreateDTO.getTableName(), "Table Name ne peut pas être null.");
        Assert.notNull(approvalLogCreateDTO.getRecordId(), "Record ID ne peut pas être null.");
        Assert.notNull(approvalLogCreateDTO.getActionDescription(), "Action Description ne peut pas être null.");
        Assert.notNull(approvalLogCreateDTO.getActionType(), "Action Type ne peut pas être null.");
        Assert.notNull(approvalLogCreateDTO.getApprovalStatus(), "Approval Status ne peut pas être null.");

        log.debug("Tentative de création d'ApprovalLog pour Table: {}, Record ID: {}",
                approvalLogCreateDTO.getTableName(), approvalLogCreateDTO.getRecordId());

        User submittedByUser = userService.getUserEntityById(approvalLogCreateDTO.getSubmittedByUserId());

        // Logique de vérification d'unicité basée sur tableName, recordId, actionType, submittedByUser
        // ou sur un seul log "EN_ATTENTE" par record (que vous avez déjà)
        if (approvalLogRepository.existsByTableNameAndRecordIdAndActionTypeAndSubmittedByUser_UserId(
                approvalLogCreateDTO.getTableName(),
                approvalLogCreateDTO.getRecordId(),
                approvalLogCreateDTO.getActionType(),
                submittedByUser.getUserId())) {
            String errorMessage = String.format("Un ApprovalLog avec la table '%s', record ID '%d', action '%s' et soumis par l'utilisateur ID '%d' existe déjà.",
                    approvalLogCreateDTO.getTableName(),
                    approvalLogCreateDTO.getRecordId(),
                    approvalLogCreateDTO.getActionType(),
                    submittedByUser.getUserId());
            log.warn(errorMessage);
            throw new ApprovalLogAlreadyExistsException(errorMessage);
        }

        // Si l'objectif est d'avoir un seul log "EN_ATTENTE" par enregistrement, on peut ajouter:
        if (approvalLogCreateDTO.getApprovalStatus() == ApprovalStatus.EN_ATTENTE &&
            approvalLogRepository.findByTableNameAndRecordIdAndApprovalStatus(
                approvalLogCreateDTO.getTableName(),
                approvalLogCreateDTO.getRecordId(),
                ApprovalStatus.EN_ATTENTE).isPresent()) {
            String errorMessage = String.format("Un ApprovalLog 'EN_ATTENTE' existe déjà pour la table '%s' et l'enregistrement ID %d.",
                    approvalLogCreateDTO.getTableName(), approvalLogCreateDTO.getRecordId());
            log.warn(errorMessage);
            throw new ApprovalLogAlreadyExistsException(errorMessage);
        }

        // Mapper l'ApprovalLogCreateDTO à l'entité
        ApprovalLog approvalLog = approvalLogMapper.toApprovalLog(approvalLogCreateDTO, submittedByUser);
        ApprovalLog savedLog = approvalLogRepository.save(approvalLog);
        log.info("ApprovalLog créé avec succès: ID={}", savedLog.getApprovalId());
        return approvalLogMapper.toApprovalLogResponseDTO(savedLog);
    }

    @Override
    @Transactional
    public ApprovalLogResponseDTO updateApprovalLog(Integer approvalId, ApprovalLogUpdateDTO approvalLogUpdateDTO) {
        Assert.notNull(approvalId, "Approval ID ne peut pas être null pour la mise à jour.");
        Assert.notNull(approvalLogUpdateDTO, "ApprovalLogUpdateDTO ne peut pas être null.");
        log.debug("Tentative de mise à jour d'ApprovalLog ID: {}", approvalId);

        ApprovalLog approvalLog = getApprovalLogEntityById(approvalId);
        User currentSubmittedByUser = approvalLog.getSubmittedByUser(); // Utilisateur qui a soumis le log initialement

        User approvedByUser = null;
        if (approvalLogUpdateDTO.getApprovedByUserId() != null) {
            // Utilisation de UserService pour récupérer l'utilisateur qui approuve
            approvedByUser = userService.getUserEntityById(approvalLogUpdateDTO.getApprovedByUserId());
        }

        // Récupérer les valeurs potentiellement mises à jour pour la vérification d'unicité
        String newTableName = approvalLogUpdateDTO.getTableName() != null ? approvalLogUpdateDTO.getTableName() : approvalLog.getTableName();
        Long newRecordId = approvalLogUpdateDTO.getRecordId() != null ? approvalLogUpdateDTO.getRecordId() : approvalLog.getRecordId();
        ActionType newActionType = approvalLogUpdateDTO.getActionType() != null ? approvalLogUpdateDTO.getActionType() : approvalLog.getActionType();
        Integer newSubmittedByUserId = approvalLogUpdateDTO.getSubmittedByUserId() != null ? approvalLogUpdateDTO.getSubmittedByUserId() : currentSubmittedByUser.getUserId();


        // Vérification d'unicité à la mise à jour :
        // Chercher si une autre entrée avec les mêmes critères (sauf l'ID actuel) existe.
        Optional<ApprovalLog> existingLogWithSameCriteria = approvalLogRepository.findByTableNameAndRecordIdAndActionTypeAndSubmittedByUser_UserId(
                newTableName,
                newRecordId,
                newActionType,
                newSubmittedByUserId
        );

        if (existingLogWithSameCriteria.isPresent() && !existingLogWithSameCriteria.get().getApprovalId().equals(approvalId)) {
            String errorMessage = String.format("Une autre ApprovalLog avec la table '%s', record ID '%d', action '%s' et soumis par l'utilisateur ID '%d' existe déjà. Impossible de mettre à jour.",
                    newTableName, newRecordId, newActionType, newSubmittedByUserId);
            log.warn(errorMessage);
            throw new ApprovalLogAlreadyExistsException(errorMessage);
        }

        approvalLogMapper.updateApprovalLogFromDto(approvalLogUpdateDTO, approvalLog, approvedByUser);

        // Mettre à jour approvalDate si le statut change vers APPROUVE ou REJETE et que la date n'est pas déjà définie
        if ((approvalLogUpdateDTO.getApprovalStatus() == ApprovalStatus.APPROUVE || approvalLogUpdateDTO.getApprovalStatus() == ApprovalStatus.REJETE)
                && approvalLog.getApprovalDate() == null) {
            approvalLog.setApprovalDate(LocalDateTime.now());
        }

        ApprovalLog updatedLog = approvalLogRepository.save(approvalLog);
        log.info("ApprovalLog mis à jour avec succès: ID={}", updatedLog.getApprovalId());
        return approvalLogMapper.toApprovalLogResponseDTO(updatedLog);
    }

    @Override
    @Transactional(readOnly = true)
    public ApprovalLogResponseDTO getApprovalLogById(Integer approvalId) {
        Assert.notNull(approvalId, "Approval ID ne peut pas être null.");
        log.debug("Recherche d'ApprovalLog par ID: {}", approvalId);
        return approvalLogMapper.toApprovalLogResponseDTO(getApprovalLogEntityById(approvalId));
    }

    @Override
    @Transactional(readOnly = true)
    public ApprovalLog getApprovalLogEntityById(Integer approvalId) {
        Assert.notNull(approvalId, "Approval ID ne peut pas être null.");
        return approvalLogRepository.findById(approvalId)
                .orElseThrow(() -> new ApprovalLogNotFoundException("Aucun ApprovalLog trouvé avec l'approvalId: {}" + approvalId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApprovalLogResponseDTO> getAllApprovalLogs(Pageable pageable) {
        Assert.notNull(pageable, "Pageable ne peut pas être null.");
        log.debug("Récupération de tous les ApprovalLogs avec pagination.");
        return approvalLogRepository.findAll(pageable)
                .map(approvalLogMapper::toApprovalLogResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApprovalLogResponseDTO> getApprovalLogsByTableNameAndRecordId(String tableName, Long recordId, Pageable pageable) {
        Assert.notNull(tableName, "Table Name ne peut pas être null.");
        Assert.notNull(recordId, "Record ID ne peut pas être null.");
        Assert.notNull(pageable, "Pageable ne peut pas être null.");
        log.debug("Récupération des ApprovalLogs pour Table: {}, Record ID: {} avec pagination.", tableName, recordId);
        return approvalLogRepository.findByTableNameAndRecordId(tableName, recordId, pageable)
                .map(approvalLogMapper::toApprovalLogResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApprovalLogResponseDTO> getApprovalLogsByTableNameAndRecordIdAndActionType(String tableName, Long recordId, ActionType actionType, Pageable pageable) {
        Assert.notNull(tableName, "Table Name ne peut pas être null.");
        Assert.notNull(recordId, "Record ID ne peut pas être null.");
        Assert.notNull(actionType, "Action Type ne peut pas être null.");
        Assert.notNull(pageable, "Pageable ne peut pas être null.");
        log.debug("Récupération des ApprovalLogs pour Table: {}, Record ID: {}, Action Type: {} avec pagination.", tableName, recordId, actionType);
        return approvalLogRepository.findByTableNameAndRecordIdAndActionType(tableName, recordId, actionType, pageable)
                .map(approvalLogMapper::toApprovalLogResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApprovalLogResponseDTO> getApprovalLogsByStatus(ApprovalStatus status, Pageable pageable) {
        Assert.notNull(status, "Status ne peut pas être null.");
        Assert.notNull(pageable, "Pageable ne peut pas être null.");
        log.debug("Récupération des ApprovalLogs par Status: {} avec pagination.", status);
        return approvalLogRepository.findByApprovalStatus(status, pageable)
                .map(approvalLogMapper::toApprovalLogResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApprovalLogResponseDTO> getApprovalLogsByActionType(ActionType actionType, Pageable pageable) {
        Assert.notNull(actionType, "Action Type ne peut pas être null.");
        Assert.notNull(pageable, "Pageable ne peut pas être null.");
        log.debug("Récupération des ApprovalLogs par Action Type: {} avec pagination.", actionType);
        return approvalLogRepository.findByActionType(actionType, pageable)
                .map(approvalLogMapper::toApprovalLogResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApprovalLogResponseDTO> getApprovalLogsBySubmittedByUserId(Integer userId, Pageable pageable) {
        Assert.notNull(userId, "User ID ne peut pas être null.");
        Assert.notNull(pageable, "Pageable ne peut pas être null.");
        log.debug("Récupération des ApprovalLogs soumis par User ID: {} avec pagination.", userId);

        User submittedByUser = userService.getUserEntityById(userId); // Assure l'existence de l'utilisateur

        return approvalLogRepository.findBySubmittedByUser_UserId(submittedByUser.getUserId(), pageable)
                .map(approvalLogMapper::toApprovalLogResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApprovalLogResponseDTO> getApprovalLogsByApprovedByUserId(Integer userId, Pageable pageable) {
        Assert.notNull(userId, "User ID ne peut pas être null.");
        Assert.notNull(pageable, "Pageable ne peut pas être null.");
        log.debug("Récupération des ApprovalLogs approuvés par User ID: {} avec pagination.", userId);

        User approvedByUser = userService.getUserEntityById(userId); // Assure l'existence de l'utilisateur

        return approvalLogRepository.findByApprovedByUser_UserId(approvedByUser.getUserId(), pageable)
                .map(approvalLogMapper::toApprovalLogResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApprovalLogResponseDTO> getApprovalLogsBySubmissionDate(LocalDateTime submissionDate) {
        Assert.notNull(submissionDate, "Submission Date ne peut pas être null.");
        log.debug("Récupération des ApprovalLogs par Submission Date exact: {}.", submissionDate);
        List<ApprovalLog> approvalLogs = approvalLogRepository.findBySubmissionDate(submissionDate);
        return approvalLogMapper.toApprovalLogResponseDTOList(approvalLogs);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApprovalLogResponseDTO> getApprovalLogsBySubmissionDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        Assert.notNull(startDate, "Start Date ne peut pas être null.");
        Assert.notNull(endDate, "End Date ne peut pas être null.");
        Assert.notNull(pageable, "Pageable ne peut pas être null.");
        log.debug("Récupération des ApprovalLogs par Submission Date entre {} et {} avec pagination.", startDate, endDate);
        return approvalLogRepository.findBySubmissionDateBetween(startDate, endDate, pageable)
                .map(approvalLogMapper::toApprovalLogResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApprovalLogResponseDTO> getApprovalLogsByApprovalDate(LocalDateTime approvalDate) {
        Assert.notNull(approvalDate, "Approval Date ne peut pas être null.");
        log.debug("Récupération des ApprovalLogs par Approval Date exact: {}.", approvalDate);
        List<ApprovalLog> approvalLogs = approvalLogRepository.findByApprovalDate(approvalDate);
        return approvalLogMapper.toApprovalLogResponseDTOList(approvalLogs);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApprovalLogResponseDTO> getApprovalLogsByApprovalDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        Assert.notNull(startDate, "Start Date ne peut pas être null.");
        Assert.notNull(endDate, "End Date ne peut pas être null.");
        Assert.notNull(pageable, "Pageable ne peut pas être null.");
        log.debug("Récupération des ApprovalLogs par Approval Date entre {} et {} avec pagination.", startDate, endDate);
        return approvalLogRepository.findByApprovalDateBetween(startDate, endDate, pageable)
                .map(approvalLogMapper::toApprovalLogResponseDTO);
    }

    @Override
    @Transactional
    public void deleteApprovalLog(Integer approvalId) {
        Assert.notNull(approvalId, "Approval ID ne peut pas être null pour la suppression.");
        log.debug("Tentative de suppression d'ApprovalLog ID: {}", approvalId);

        if (!approvalLogRepository.existsById(approvalId)) {
            log.warn("ApprovalLog non trouvé lors de la tentative de suppression par ID: {}", approvalId);
            throw new ApprovalLogNotFoundException("Aucun ApprovalLog trouvé avec l'approvalId: {}" + approvalId);
        }
        approvalLogRepository.deleteById(approvalId);
        log.info("ApprovalLog ID: {} supprimé avec succès.", approvalId);
    }
}