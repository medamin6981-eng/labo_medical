package com.labo.security.dto;

import com.labo.security.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Corps de POST /api/utilisateurs. */
public record UtilisateurRequest(
        @NotBlank(message = "Le nom est obligatoire.") String nom,
        @NotBlank(message = "Le prénom est obligatoire.") String prenom,
        @NotBlank(message = "L'email est obligatoire.") @Email(message = "Email invalide.") String email,
        @NotNull(message = "Le rôle est obligatoire.") Role role,
        @NotBlank(message = "Le mot de passe est obligatoire.") @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères.") String motDePasse) {
}
