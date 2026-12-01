package com.labo.demande.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Corps de POST /api/demandes.
 * rendezVousId (facultatif) : rendez-vous confirmé à l'origine de la demande ;
 * il passe alors au statut HONORE.
 */
public record DemandeRequest(
        @NotNull(message = "Le patient est obligatoire (RG2).") Long patientId,
        String medecinPrescripteur,
        boolean urgence,
        @NotEmpty(message = "Une demande doit contenir au moins un examen (RG2).") List<Long> examenIds,
        Long rendezVousId) {
}
