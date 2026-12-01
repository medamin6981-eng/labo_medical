package com.labo.demande.dto;

import com.labo.demande.StatutDemande;
import jakarta.validation.constraints.NotNull;

/** Corps de PATCH /api/demandes/{id}/statut. */
public record StatutRequest(@NotNull(message = "Le statut est obligatoire.") StatutDemande statut) {
}
