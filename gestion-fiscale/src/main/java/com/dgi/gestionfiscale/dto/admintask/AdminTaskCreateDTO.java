package com.dgi.gestionfiscale.dto.admintask;

import com.dgi.gestionfiscale.model.enums.StatusTask;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminTaskCreateDTO {
    @NotNull(message = "L'ID de l'utilisateur effectuant la tâche est obligatoire.")
    private Integer userId;

    @NotBlank(message = "La description de la tâche est obligatoire.")
    private String taskDescription;

    private String targetTableName;
    private Long targetRecordId; 

    // StatusTask will typically default to EN_COURS as per your entity,
    // but allowing it in create DTO for explicit initial setting if needed.
    // If it's strictly defaulted in entity and not meant to be set on create,
    // you can remove this field from CreateDTO.
    private StatusTask status = StatusTask.EN_COURS;
}