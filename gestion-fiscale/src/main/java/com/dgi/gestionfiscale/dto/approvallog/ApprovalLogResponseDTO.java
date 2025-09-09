package com.dgi.gestionfiscale.dto.approvallog;

import com.dgi.gestionfiscale.model.enums.ActionType;
import com.dgi.gestionfiscale.model.enums.ApprovalStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApprovalLogResponseDTO {
    private Integer approvalId;
    private String tableName;
    private Long recordId;
    private String actionDescription;
    private Integer submittedByUserId;
    private String submittedByUsername; // For displaying the associated username
    private LocalDateTime submissionDate;
    private ApprovalStatus approvalStatus;
    private Integer approvedByUserId;
    private String approvedByUsername; // For displaying the associated username
    private LocalDateTime approvalDate;
    private ActionType actionType;
    private String comments;
    private LocalDateTime dateModification;
}