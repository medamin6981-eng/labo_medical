package com.labo.resultat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corps de POST /api/resultats/{id}/corrections (RG6). */
public record CorrectionRequest(
        @NotBlank(message = "La nouvelle valeur est obligatoire.") @Size(max = 50, message = "Valeur trop longue.") String valeur,
        @NotBlank(message = "Le motif de correction est obligatoire (RG6).") String motif) {
}
