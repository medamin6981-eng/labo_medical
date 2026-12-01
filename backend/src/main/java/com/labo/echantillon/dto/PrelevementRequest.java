package com.labo.echantillon.dto;

import jakarta.validation.constraints.NotNull;

/** Corps de POST /api/echantillons. */
public record PrelevementRequest(@NotNull(message = "La demande est obligatoire.") Long demandeId) {
}
