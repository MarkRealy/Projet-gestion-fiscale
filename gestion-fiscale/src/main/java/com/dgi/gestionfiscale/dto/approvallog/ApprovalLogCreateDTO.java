package com.dgi.gestionfiscale.dto.approvallog;

import com.dgi.gestionfiscale.model.enums.ActionType;
import com.dgi.gestionfiscale.model.enums.ApprovalStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalLogCreateDTO {
    @NotBlank(message = "Le nom de la table est obligatoire.")
    private String tableName;

    @NotNull(message = "L'ID de l'enregistrement est obligatoire.")
    private Long recordId;

    @NotBlank(message = "La description de l'action est obligatoire.")
    private String actionDescription;

    @NotNull(message = "L'ID de l'utilisateur soumettant est obligatoire.")
    private Integer submittedByUserId;

    // approvalStatus will typically default to EN_ATTENTE as per your entity
    // but can be explicitly set if the creation itself is an approval/rejection.
    private ApprovalStatus approvalStatus = ApprovalStatus.EN_ATTENTE;

    @NotNull(message = "Le type d'action est obligatoire.")
    private ActionType actionType;

    private String comments; // Nullable
}