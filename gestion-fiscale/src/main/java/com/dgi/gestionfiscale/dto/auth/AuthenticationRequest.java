package com.dgi.gestionfiscale.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationRequest {
    private String username; // Ce champ recevra soit le username, soit l'email de l'utilisateur
    private String password;
}