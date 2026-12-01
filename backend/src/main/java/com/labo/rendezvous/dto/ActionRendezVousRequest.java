package com.labo.rendezvous.dto;

import jakarta.validation.constraints.NotNull;

/** Corps de PATCH /api/rendez-vous/{id} : { "action": "REPORTER", "creneauId": 42 }. */
public record ActionRendezVousRequest(
        @NotNull(message = "L'action est obligatoire.") Action action,
        Long creneauId) {

    public enum Action { CONFIRMER, ANNULER, REPORTER }
}
