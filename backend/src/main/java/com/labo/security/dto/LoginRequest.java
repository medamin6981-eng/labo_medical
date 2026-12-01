package com.labo.security.dto;

import jakarta.validation.constraints.NotBlank;

/** Corps de POST /api/auth/login. */
public record LoginRequest(
        @NotBlank(message = "L'email est obligatoire.") String email,
        @NotBlank(message = "Le mot de passe est obligatoire.") String motDePasse) {
}
