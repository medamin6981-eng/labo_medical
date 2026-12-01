package com.labo.resultat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corps de PUT /api/resultats/{id}. */
public record SaisieRequest(
        @NotBlank(message = "La valeur est obligatoire.") @Size(max = 50, message = "Valeur trop longue.") String valeur) {
}
