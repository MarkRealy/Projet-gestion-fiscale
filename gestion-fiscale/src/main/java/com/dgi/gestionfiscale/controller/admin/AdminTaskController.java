package com.dgi.gestionfiscale.controller.admin;

import com.dgi.gestionfiscale.dto.admintask.AdminTaskCreateDTO;
import com.dgi.gestionfiscale.dto.admintask.AdminTaskUpdateDTO;
import com.dgi.gestionfiscale.dto.admintask.AdminTaskResponseDTO;
import com.dgi.gestionfiscale.model.enums.StatusTask;
import com.dgi.gestionfiscale.service.admin.AdminTaskService;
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
@RequestMapping("/api/admin/admin-tasks")
@RequiredArgsConstructor
@Tag(name = "AdminTask Management", description = "API pour la gestion des tâches administratives.")
public class AdminTaskController {

    private final AdminTaskService adminTaskService;

    @PostMapping
    @Operation(summary = "Crée une nouvelle tâche administrative")
    public ResponseEntity<AdminTaskResponseDTO> createTask(@Valid @RequestBody AdminTaskCreateDTO adminTaskCreateDTO) {
        AdminTaskResponseDTO createdTask = adminTaskService.createTask(adminTaskCreateDTO);
        return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
    }

    @PutMapping("/{taskId}")
    @Operation(summary = "Met à jour une tâche administrative existante par son ID")
    public ResponseEntity<AdminTaskResponseDTO> updateTask(
            @PathVariable Integer taskId,
            @Valid @RequestBody AdminTaskUpdateDTO adminTaskUpdateDTO) {
        AdminTaskResponseDTO updatedTask = adminTaskService.updateTask(taskId, adminTaskUpdateDTO);
        return ResponseEntity.ok(updatedTask);
    }

    @PatchMapping("/{taskId}/complete")
    @Operation(summary = "Marque une tâche administrative comme 'TERMINEE' par son ID")
    public ResponseEntity<AdminTaskResponseDTO> completeTask(@PathVariable Integer taskId) {
        AdminTaskResponseDTO completedTask = adminTaskService.completeTask(taskId);
        return ResponseEntity.ok(completedTask);
    }

    @PatchMapping("/{taskId}/cancel")
    @Operation(summary = "Marque une tâche administrative comme 'ANNULEE' par son ID")
    public ResponseEntity<AdminTaskResponseDTO> cancelTask(@PathVariable Integer taskId) {
        AdminTaskResponseDTO cancelledTask = adminTaskService.cancelTask(taskId);
        return ResponseEntity.ok(cancelledTask);
    }

    @GetMapping("/{taskId}")
    @Operation(summary = "Récupère une tâche administrative par son ID")
    public ResponseEntity<AdminTaskResponseDTO> getTaskById(@PathVariable Integer taskId) {
        AdminTaskResponseDTO task = adminTaskService.getTaskById(taskId);
        return ResponseEntity.ok(task);
    }

    @GetMapping
    @Operation(summary = "Récupère toutes les tâches administratives avec pagination")
    public ResponseEntity<Page<AdminTaskResponseDTO>> getAllTasks(Pageable pageable) {
        Page<AdminTaskResponseDTO> tasks = adminTaskService.getAllTasks(pageable);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Récupère les tâches administratives par l'ID de l'utilisateur assigné avec pagination")
    public ResponseEntity<Page<AdminTaskResponseDTO>> getTasksByUserId(
            @PathVariable Integer userId,
            Pageable pageable) {
        Page<AdminTaskResponseDTO> tasks = adminTaskService.getTasksByUserId(userId, pageable);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Récupère les tâches administratives par statut avec pagination")
    public ResponseEntity<Page<AdminTaskResponseDTO>> getTasksByStatus(
            @PathVariable StatusTask status,
            Pageable pageable) {
        Page<AdminTaskResponseDTO> tasks = adminTaskService.getTasksByStatus(status, pageable);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/start-time")
    @Operation(summary = "Récupère les tâches administratives par heure de début exacte")
    public ResponseEntity<List<AdminTaskResponseDTO>> getTasksByStartTime(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime) {
        List<AdminTaskResponseDTO> tasks = adminTaskService.getTasksByStartTime(startTime);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/start-time-between")
    @Operation(summary = "Récupère les tâches administratives par intervalle d'heure de début avec pagination")
    public ResponseEntity<Page<AdminTaskResponseDTO>> getTasksByStartTimeBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            Pageable pageable) {
        Page<AdminTaskResponseDTO> tasks = adminTaskService.getTasksByStartTimeBetween(start, end, pageable);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/end-time")
    @Operation(summary = "Récupère les tâches administratives par heure de fin exacte")
    public ResponseEntity<List<AdminTaskResponseDTO>> getTasksByEndTime(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<AdminTaskResponseDTO> tasks = adminTaskService.getTasksByEndTime(endTime);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/end-time-between")
    @Operation(summary = "Récupère les tâches administratives par intervalle d'heure de fin avec pagination")
    public ResponseEntity<Page<AdminTaskResponseDTO>> getTasksByEndTimeBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            Pageable pageable) {
        Page<AdminTaskResponseDTO> tasks = adminTaskService.getTasksByEndTimeBetween(start, end, pageable);
        return ResponseEntity.ok(tasks);
    }

    @DeleteMapping("/{taskId}")
    @Operation(summary = "Supprime une tâche administrative par son ID")
    public ResponseEntity<Void> deleteTask(@PathVariable Integer taskId) {
        adminTaskService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }
}