package com.dgi.gestionfiscale.dto.user;

import com.dgi.gestionfiscale.dto.role.RoleResponseDTO;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class UserResponseDTO {
    private Integer userId;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private RoleResponseDTO role;
    private boolean enabled;
    private boolean accountExpired;
    private boolean accountLocked;
    private boolean credentialsExpired;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
}