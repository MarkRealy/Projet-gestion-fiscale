package com.dgi.gestionfiscale.dto.admintask;

import com.dgi.gestionfiscale.model.enums.StatusTask;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AdminTaskResponseDTO {
    private Integer taskId;
    private Integer userId;
    private String username; // For displaying the associated username
    private String taskDescription;
    private String targetTableName;
    private Long targetRecordId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private StatusTask status;
}