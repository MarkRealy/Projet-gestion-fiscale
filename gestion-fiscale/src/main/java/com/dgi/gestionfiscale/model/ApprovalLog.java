package com.dgi.gestionfiscale.model;

import com.dgi.gestionfiscale.model.enums.ApprovalStatus;
import com.dgi.gestionfiscale.model.enums.ActionType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.LocalDateTime;

@Entity
@Table(name = "approval_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "approval_id")
    private Integer approvalId;

    @Column(name = "table_name", nullable = false, length = 50)
    private String tableName;

    @Column(name = "record_id", nullable = false)
    private Long recordId;

    @Lob
    @Column(name = "action_description", nullable = false, columnDefinition = "TEXT")
    private String actionDescription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitted_by_user_id", nullable = false)
    private User submittedByUser;

    @CreatedDate // Fixée lors de la création de l'objet ApprovalLog
    @Column(name = "submission_date", nullable = false, updatable = false)
    private LocalDateTime submissionDate; // Sert de date de création

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false, length = 25)
    private ApprovalStatus approvalStatus = ApprovalStatus.EN_ATTENTE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_user_id")
    private User approvedByUser;

    @Column(name = "approval_date")
    private LocalDateTime approvalDate; // Sera défini manuellement lors de l'approbation/rejet

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 25)
    private ActionType actionType = ActionType.APPROBATION;

    @Lob
    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    // Champ d'audit pour la modification uniquement
    @LastModifiedDate
    @Column(name = "date_modification", nullable = false)
    private LocalDateTime dateModification; // Date de modification technique de la ligne
}