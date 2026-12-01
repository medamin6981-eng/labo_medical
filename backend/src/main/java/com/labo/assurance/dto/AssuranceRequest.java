package com.labo.assurance.dto;

import jakarta.validation.constraints.NotBlank;

/** Corps de POST /api/assurances. */
public record AssuranceRequest(@NotBlank(message = "Le nom de l'assurance est obligatoire.") String nom, String contact) {
}
