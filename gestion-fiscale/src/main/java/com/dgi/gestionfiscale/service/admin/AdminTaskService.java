package com.dgi.gestionfiscale.service.admin;

import com.dgi.gestionfiscale.dto.admintask.AdminTaskCreateDTO;
import com.dgi.gestionfiscale.dto.admintask.AdminTaskUpdateDTO;
import com.dgi.gestionfiscale.dto.admintask.AdminTaskResponseDTO;
import com.dgi.gestionfiscale.model.AdminTask;
import com.dgi.gestionfiscale.model.enums.StatusTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDateTime;
import java.util.List;

public interface AdminTaskService {
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    AdminTaskResponseDTO createTask(AdminTaskCreateDTO adminTaskCreateDTO);

    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ADMIN') and @adminTaskServiceImpl.isOwner(#taskId, authentication.principal.username))")
    AdminTaskResponseDTO updateTask(Integer taskId, AdminTaskUpdateDTO adminTaskUpdateDTO);

    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ADMIN') and @adminTaskServiceImpl.isOwner(#taskId, authentication.principal.username))")
    AdminTaskResponseDTO completeTask(Integer taskId);

    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ADMIN') and @adminTaskServiceImpl.isOwner(#taskId, authentication.principal.username))")
    AdminTaskResponseDTO cancelTask(Integer taskId);

    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ADMIN') and @adminTaskServiceImpl.isOwner(#taskId, authentication.principal.username))")
    AdminTaskResponseDTO getTaskById(Integer taskId);

    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ADMIN') and @adminTaskServiceImpl.isOwner(#taskId, authentication.principal.username))")
    // Méthode interne pour récupérer l'entité, utile pour les updates ou autres logiques de service
    AdminTask getTaskEntityById(Integer taskId);

    // Toutes les méthodes qui peuvent retourner de grands ensembles de données utilisent Page et Pageable
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    Page<AdminTaskResponseDTO> getAllTasks(Pageable pageable);

    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ADMIN') and @userService.isCurrentUser(#userId))")
    Page<AdminTaskResponseDTO> getTasksByUserId(Integer userId, Pageable pageable);

    // SUPER_ADMIN peut filtrer par statut. ADMIN ne devrait pas avoir ce droit globalement.
    // Ou alors, l'ADMIN ne peut filtrer que ses propres tâches par statut.
    // Si l'ADMIN doit seulement voir ses propres tâches, cette méthode pourrait être problématique si elle n'est pas combinée avec un filtre par utilisateur.
    // Option 1 (plus simple, seulement SUPER_ADMIN peut filtrer par statut globalement):
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    // Option 2 (si ADMIN peut filtrer ses PROPRES tâches par statut, nécessite une méthode dans le service pour obtenir l'ID de l'utilisateur authentifié):
    // @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ADMIN') and @adminTaskServiceImpl.isUserTasksByStatusOwner(authentication.principal.username, #status))")
    Page<AdminTaskResponseDTO> getTasksByStatus(StatusTask status, Pageable pageable);

    // List pour des requêtes très spécifiques dont le résultat est intrinsèquement limité
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    List<AdminTaskResponseDTO> getTasksByStartTime(LocalDateTime startTime);

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    Page<AdminTaskResponseDTO> getTasksByStartTimeBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    List<AdminTaskResponseDTO> getTasksByEndTime(LocalDateTime endTime);

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    Page<AdminTaskResponseDTO> getTasksByEndTimeBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    void deleteTask(Integer taskId);
}