package com.dgi.gestionfiscale.model;

import com.dgi.gestionfiscale.model.enums.StatusTask;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "admin_task")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Integer taskId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // L'admin qui a effectué la tâche

    @Lob
    @Column(name = "task_description", nullable = false, columnDefinition = "TEXT")
    private String taskDescription;

    @Column(name = "target_table_name", length = 50)
    private String targetTableName; // Le nom de la table affectée par la tâche (ex: "TaxRuleChange")

    @Column(name = "target_record_id")
    private Long targetRecordId; // L'ID de l'enregistrement affecté dans cette table (ex: l'ID de la TaxRuleChange)

    @CreatedDate
    @Column(name = "start_time", nullable = false, updatable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time") // Nullable jusqu'à la fin
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING) // Mapper l'Enum en String dans la BDD
    @Column(name = "status", nullable = false, length = 20)
    private StatusTask status = StatusTask.EN_COURS; // Utiliser l'Enum pour le défaut Java

    @LastModifiedDate
    @Column(name = "date_modification", nullable = false) // Généralement pas updatable = false car il change
    private LocalDateTime dateModification;

}