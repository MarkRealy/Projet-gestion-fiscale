package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.AdminTask;
import com.dgi.gestionfiscale.model.User;
import com.dgi.gestionfiscale.model.enums.StatusTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AdminTaskRepository extends JpaRepository<AdminTask, Integer> {
    Page<AdminTask> findByUser_UserId(Integer userId, Pageable pageable);
    Page<AdminTask> findByStatus(StatusTask status, Pageable pageable);
    Page<AdminTask> findByStartTimeBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);
    Page<AdminTask> findByEndTimeBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

    List<AdminTask> findByStartTime(LocalDateTime startTime);
    List<AdminTask> findByEndTime(LocalDateTime endTime);
    List<AdminTask> findByEndTimeBetween(LocalDateTime start, LocalDateTime end);

    boolean existsByTaskDescriptionAndStatusAndUser_UserId(String taskDescription, StatusTask status, Integer userId);

    Optional<AdminTask> findByTaskDescriptionAndStatusAndUser_UserId(String taskDescription, StatusTask status, Integer userId);

    boolean existsByUser_UserId(Integer userId);
}