package com.dgi.gestionfiscale.dto.approvallog;

import com.dgi.gestionfiscale.model.enums.ActionType;
import com.dgi.gestionfiscale.model.enums.ApprovalStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalLogUpdateDTO {
    // approvalId is typically part of the path variable for update.

    // Fields that are likely to be updated for an ApprovalLog
    // (e.g., status, approvedBy, approvalDate, comments when an approval happens)
    private ApprovalStatus approvalStatus;

    private ActionType actionType;

    private String tableName;

    private Long recordId;

    private Integer submittedByUserId;

    private Integer approvedByUserId; // Set when approved/rejected

    private LocalDateTime approvalDate; // Set when approved/rejected

    private String comments; // Can be updated/added upon approval/rejection
}