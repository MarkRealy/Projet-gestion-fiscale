package com.dgi.gestionfiscale.dto.admintask;

import com.dgi.gestionfiscale.model.enums.StatusTask;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminTaskUpdateDTO {
    // taskId is usually part of the path variable for update, not in the DTO body.
    // However, if you need it in the DTO for some reason, keep it.
    // Assuming it's not strictly necessary in the DTO body for a standard PUT/PATCH.

    // taskDescription can be updated
    private String taskDescription;

    private String targetTableName;
    private Long targetRecordId;

    // endTime can be set/updated during task completion
    private LocalDateTime endTime;

    // Status can be updated (e.g., from EN_COURS to TERMINE, or ANNULE)
    private StatusTask status;
}