package com.labo.echantillon.dto;

import jakarta.validation.constraints.NotBlank;

/** Corps de PATCH /api/echantillons/{id}/rejet. */
public record RejetRequest(@NotBlank(message = "Le motif de rejet est obligatoire (RG10).") String motif) {
}
