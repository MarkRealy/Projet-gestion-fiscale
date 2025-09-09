package com.dgi.gestionfiscale.service.admin;

import com.dgi.gestionfiscale.dto.admintask.AdminTaskCreateDTO;
import com.dgi.gestionfiscale.dto.admintask.AdminTaskUpdateDTO;
import com.dgi.gestionfiscale.dto.admintask.AdminTaskResponseDTO;
//import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogResponseDTO;
import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogCreateDTO;
//import com.dgi.gestionfiscale.dto.approvallog.ApprovalLogUpdateDTO;
import com.dgi.gestionfiscale.exception.alreadyexist.AdminTaskAlreadyExistsException;
import com.dgi.gestionfiscale.exception.notfound.AdminTaskNotFoundException;
import com.dgi.gestionfiscale.mapper.AdminTaskMapper;
import com.dgi.gestionfiscale.model.AdminTask;
import com.dgi.gestionfiscale.model.User;
import com.dgi.gestionfiscale.model.enums.StatusTask;
import com.dgi.gestionfiscale.model.enums.ActionType;
import com.dgi.gestionfiscale.model.enums.ApprovalStatus;
import com.dgi.gestionfiscale.repository.AdminTaskRepository;
import com.dgi.gestionfiscale.service.security.UserService;
import com.dgi.gestionfiscale.service.admin.ApprovalLogService;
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
public class AdminTaskServiceImpl implements AdminTaskService {

    private final AdminTaskRepository adminTaskRepository;
    private final UserService userService;
    private final AdminTaskMapper adminTaskMapper;
    private final ApprovalLogService approvalLogService;

    @Override
    public AdminTaskResponseDTO createTask(AdminTaskCreateDTO adminTaskCreateDTO) {
        Assert.notNull(adminTaskCreateDTO, "AdminTaskCreateDTO ne peut pas être null.");
        Assert.notNull(adminTaskCreateDTO.getUserId(), "User ID ne peut pas être null.");
        Assert.notNull(adminTaskCreateDTO.getTaskDescription(), "Task Description ne peut pas être null.");

        log.debug("Tentative de création d'AdminTask pour User ID: {}", adminTaskCreateDTO.getUserId());

        User user = userService.getUserEntityById(adminTaskCreateDTO.getUserId());

        // La vérification d'unicité de AdminTask reste la même
        if (adminTaskRepository.existsByTaskDescriptionAndStatusAndUser_UserId(
                adminTaskCreateDTO.getTaskDescription(),
                adminTaskCreateDTO.getStatus() != null ? adminTaskCreateDTO.getStatus() : StatusTask.EN_ATTENTE,
                user.getUserId())) {
            String errorMessage = String.format("Une tâche avec la description '%s', le statut '%s' existe déjà pour l'utilisateur ID %d.",
                    adminTaskCreateDTO.getTaskDescription(),
                    adminTaskCreateDTO.getStatus() != null ? adminTaskCreateDTO.getStatus() : StatusTask.EN_ATTENTE,
                    user.getUserId());
            log.warn(errorMessage);
            throw new AdminTaskAlreadyExistsException(errorMessage);
        }

        AdminTask adminTask = adminTaskMapper.toAdminTask(adminTaskCreateDTO, user);
        if (adminTask.getStatus() == null) {
            adminTask.setStatus(StatusTask.EN_ATTENTE);
        }
        AdminTask savedTask = adminTaskRepository.save(adminTask);
        log.info("AdminTask créé avec succès: ID={}", savedTask.getTaskId());

        // ************** LOGIQUE DE CRÉATION D'APPROVALLOG MISE À JOUR **************
        // Créez l'ApprovalLog SEULEMENT si la tâche est censée déclencher une approbation
        // (par exemple, si targetTableName et targetRecordId sont renseignés)
        if (savedTask.getTargetTableName() != null && savedTask.getTargetRecordId() != null) {
            ApprovalLogCreateDTO approvalLogDTO = new ApprovalLogCreateDTO();
            approvalLogDTO.setSubmittedByUserId(savedTask.getUser().getUserId()); // L'admin de la tâche
            approvalLogDTO.setTableName(savedTask.getTargetTableName()); // La table affectée par la tâche
            approvalLogDTO.setRecordId(savedTask.getTargetRecordId()); // L'ID de l'enregistrement affecté
            approvalLogDTO.setActionDescription(savedTask.getTaskDescription()); // Description de l'action de l'admin
            approvalLogDTO.setActionType(ActionType.MODIFICATION); // Ou CREATION, SUPPRESSION selon l'AdminTask
            approvalLogDTO.setApprovalStatus(ApprovalStatus.EN_ATTENTE);
            // approvalLogDTO.setComments("Demande d'approbation initiée par AdminTask ID: " + savedTask.getTaskId());

            approvalLogService.createApprovalLog(approvalLogDTO);
            log.info("ApprovalLog créé pour la table '{}' et l'enregistrement ID '{}' via AdminTask ID: {}",
                    savedTask.getTargetTableName(), savedTask.getTargetRecordId(), savedTask.getTaskId());
        } else {
            log.info("AdminTask ID: {} créée sans déclencher d'ApprovalLog (pas de cible définie).", savedTask.getTaskId());
        }

        return adminTaskMapper.toAdminTaskResponseDTO(savedTask);
    }

    @Override
    @Transactional
    public AdminTaskResponseDTO updateTask(Integer taskId, AdminTaskUpdateDTO adminTaskUpdateDTO) {
        Assert.notNull(taskId, "Task ID ne peut pas être null pour la mise à jour.");
        Assert.notNull(adminTaskUpdateDTO, "AdminTaskUpdateDTO ne peut pas être null.");
        log.debug("Tentative de mise à jour d'AdminTask ID: {}", taskId);

        AdminTask adminTask = getTaskEntityById(taskId);
        User currentUser = adminTask.getUser(); // Récupère l'utilisateur existant de la tâche

        // Vérification d'unicité à la mise à jour
        // Nous devons vérifier si les nouveaux critères (description, statut) correspondent à une autre tâche *pour le même utilisateur*
        // et qui N'EST PAS la tâche que nous sommes en train de modifier.
        String newTaskDescription = adminTaskUpdateDTO.getTaskDescription() != null ? adminTaskUpdateDTO.getTaskDescription() : adminTask.getTaskDescription();
        StatusTask newStatus = adminTaskUpdateDTO.getStatus() != null ? adminTaskUpdateDTO.getStatus() : adminTask.getStatus();

        Optional<AdminTask> existingTaskWithSameCriteria = adminTaskRepository.findByTaskDescriptionAndStatusAndUser_UserId(
                newTaskDescription,
                newStatus,
                currentUser.getUserId());

        if (existingTaskWithSameCriteria.isPresent() && !existingTaskWithSameCriteria.get().getTaskId().equals(taskId)) {
            String errorMessage = String.format("Une autre tâche avec la description '%s', le statut '%s' existe déjà pour l'utilisateur ID %d. Impossible de mettre à jour.",
                    newTaskDescription, newStatus, currentUser.getUserId());
            log.warn(errorMessage);
            throw new AdminTaskAlreadyExistsException(errorMessage);
        }

        adminTaskMapper.updateAdminTaskFromDto(adminTaskUpdateDTO, adminTask);
        AdminTask updatedTask = adminTaskRepository.save(adminTask);
        log.info("AdminTask mis à jour avec succès: ID={}", updatedTask.getTaskId());
        return adminTaskMapper.toAdminTaskResponseDTO(updatedTask);
    }

    @Override
    @Transactional
    public AdminTaskResponseDTO completeTask(Integer taskId) {
        Assert.notNull(taskId, "Task ID ne peut pas être null.");
        log.debug("Tentative de finalisation d'AdminTask ID: {}", taskId);

        AdminTask adminTask = getTaskEntityById(taskId);

        if (adminTask.getStatus() != StatusTask.TERMINE) {
            adminTask.setStatus(StatusTask.TERMINE);
            adminTask.setEndTime(LocalDateTime.now());
            AdminTask completedTask = adminTaskRepository.save(adminTask);
            log.info("AdminTask ID {} terminé avec succès.", taskId);
            return adminTaskMapper.toAdminTaskResponseDTO(completedTask);
        }
        log.warn("AdminTask ID {} est déjà terminé.", taskId);
        return adminTaskMapper.toAdminTaskResponseDTO(adminTask);
    }

    @Override
    @Transactional
    public AdminTaskResponseDTO cancelTask(Integer taskId) {
        Assert.notNull(taskId, "Task ID ne peut pas être null.");
        log.debug("Tentative d'annulation d'AdminTask ID: {}", taskId);

        AdminTask adminTask = getTaskEntityById(taskId);

        if (adminTask.getStatus() != StatusTask.ANNULE) {
            adminTask.setStatus(StatusTask.ANNULE);
            adminTask.setEndTime(LocalDateTime.now());
            AdminTask cancelledTask = adminTaskRepository.save(adminTask);
            log.info("AdminTask ID {} annulé avec succès.", taskId);
            return adminTaskMapper.toAdminTaskResponseDTO(cancelledTask);
        }
        log.warn("AdminTask ID {} est déjà annulé.", taskId);
        return adminTaskMapper.toAdminTaskResponseDTO(adminTask);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminTaskResponseDTO getTaskById(Integer taskId) {
        Assert.notNull(taskId, "Task ID ne peut pas être null.");
        log.debug("Recherche d'AdminTask par ID: {}", taskId);
        return adminTaskMapper.toAdminTaskResponseDTO(getTaskEntityById(taskId));
    }

    @Override
    @Transactional(readOnly = true)
    public AdminTask getTaskEntityById(Integer taskId) {
        Assert.notNull(taskId, "Task ID ne peut pas être null.");
        return adminTaskRepository.findById(taskId)
                .orElseThrow(() -> new AdminTaskNotFoundException("AdminTask non trouvé par ID: {}" + taskId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdminTaskResponseDTO> getAllTasks(Pageable pageable) {
        Assert.notNull(pageable, "Pageable ne peut pas être null.");
        log.debug("Récupération de toutes les AdminTasks avec pagination.");
        return adminTaskRepository.findAll(pageable)
                .map(adminTaskMapper::toAdminTaskResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdminTaskResponseDTO> getTasksByUserId(Integer userId, Pageable pageable) {
        Assert.notNull(userId, "User ID ne peut pas être null.");
        Assert.notNull(pageable, "Pageable ne peut pas être null.");
        log.debug("Récupération des AdminTasks par User ID: {} avec pagination.", userId);

        User user = userService.getUserEntityById(userId);

        return adminTaskRepository.findByUser_UserId(user.getUserId(), pageable)
                .map(adminTaskMapper::toAdminTaskResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdminTaskResponseDTO> getTasksByStatus(StatusTask status, Pageable pageable) {
        Assert.notNull(status, "Status ne peut pas être null.");
        Assert.notNull(pageable, "Pageable ne peut pas être null.");
        log.debug("Récupération des AdminTasks par Status: {} avec pagination.", status);
        return adminTaskRepository.findByStatus(status, pageable)
                .map(adminTaskMapper::toAdminTaskResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminTaskResponseDTO> getTasksByStartTime(LocalDateTime startTime) {
        Assert.notNull(startTime, "Start Time ne peut pas être null.");
        log.debug("Récupération des AdminTasks par Start Time exact: {}.", startTime);
        List<AdminTask> tasks = adminTaskRepository.findByStartTime(startTime);
        return adminTaskMapper.toAdminTaskResponseDTOList(tasks);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdminTaskResponseDTO> getTasksByStartTimeBetween(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        Assert.notNull(start, "Start Date ne peut pas être null.");
        Assert.notNull(end, "End Date ne peut pas être null.");
        Assert.notNull(pageable, "Pageable ne peut pas être null.");
        log.debug("Récupération des AdminTasks par Start Time entre {} et {} avec pagination.", start, end);
        return adminTaskRepository.findByStartTimeBetween(start, end, pageable)
                .map(adminTaskMapper::toAdminTaskResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminTaskResponseDTO> getTasksByEndTime(LocalDateTime endTime) {
        Assert.notNull(endTime, "End Time ne peut pas être null.");
        log.debug("Récupération des AdminTasks par End Time exact: {}.", endTime);
        List<AdminTask> tasks = adminTaskRepository.findByEndTime(endTime);
        return adminTaskMapper.toAdminTaskResponseDTOList(tasks);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdminTaskResponseDTO> getTasksByEndTimeBetween(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        Assert.notNull(start, "Start Date ne peut pas être null.");
        Assert.notNull(end, "End Date ne peut pas être null.");
        Assert.notNull(pageable, "Pageable ne peut pas être null.");
        log.debug("Récupération des AdminTasks par End Time entre {} et {} avec pagination.", start, end);
        return adminTaskRepository.findByEndTimeBetween(start, end, pageable)
                .map(adminTaskMapper::toAdminTaskResponseDTO);
    }

    @Override
    @Transactional
    public void deleteTask(Integer taskId) {
        Assert.notNull(taskId, "Task ID ne peut pas être null pour la suppression.");
        log.debug("Tentative de suppression d'AdminTask ID: {}", taskId);

        AdminTask taskToDelete = getTaskEntityById(taskId);

        adminTaskRepository.deleteById(taskId);
        log.info("AdminTask ID: {} supprimé avec succès.", taskId);
    }

    /**
     * Vérifie si l'utilisateur courant est l'assigné de la tâche.
     * Cette méthode est publique pour être appelée par SpEL dans @PreAuthorize.
     * Elle est Transactional(readOnly = true) pour s'assurer que la récupération de l'entité
     * se fait dans un contexte transactionnel et n'entraîne pas de LazyInitializationException
     * si l'entité User n'est pas déjà chargée.
     *
     * @param taskId L'ID de la tâche Admin.
     * @param currentUsername Le nom d'utilisateur de l'utilisateur actuellement authentifié.
     * @return true si l'utilisateur est l'assigné de la tâche, false sinon.
     */
    @Transactional(readOnly = true)
    public boolean isOwner(Integer taskId, String currentUsername) {
        if (taskId == null || currentUsername == null) {
            log.warn("isOwner called with null taskId or currentUsername.");
            return false;
        }

        return adminTaskRepository.findById(taskId)
                .map(AdminTask::getUser) // Obtient l'entité User associée à la tâche
                .map(User::getUsername)  // Obtient le nom d'utilisateur de cette entité User
                .map(username -> username.equalsIgnoreCase(currentUsername)) // Compare de manière insensible à la casse
                .orElse(false); // Si la tâche n'existe pas ou si l'utilisateur n'est pas trouvé/associé, retourne false
    }
}