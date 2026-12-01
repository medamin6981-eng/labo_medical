package com.labo.patient.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corps de POST /api/patients/{id}/compte : ouverture du compte portail (M9). */
public record CompteRequest(
        @NotBlank(message = "L'email est obligatoire.") @Email(message = "Email invalide.") String email,
        @NotBlank(message = "Le mot de passe est obligatoire.")
        @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères.") String motDePasse) {
}
