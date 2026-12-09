package com.eventPro.eventPro.dto.auth;

import com.eventPro.eventPro.model.enums.RoleUser;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Inscription publique : seuls CLIENT et ORGANISATEUR sont acceptes (verifie dans AuthService)
public record RegisterRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caracteres") String password,
        @NotNull RoleUser role,
        String phone,            // obligatoire si role = CLIENT
        String nomOrganisation   // obligatoire si role = ORGANISATEUR

) {
}
