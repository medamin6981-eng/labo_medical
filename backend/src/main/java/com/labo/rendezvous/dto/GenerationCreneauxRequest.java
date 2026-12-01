package com.labo.rendezvous.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Corps de POST /api/creneaux/generation (administrateur).
 * Exemple : du lundi au samedi suivant, plages 07:30-08:30 … 14:00-15:00,
 * capacité 3, fermé le dimanche. Les créneaux qui existent déjà sont ignorés.
 */
public record GenerationCreneauxRequest(
        @NotNull(message = "La date de début est obligatoire.") LocalDate dateDebut,
        @NotNull(message = "La date de fin est obligatoire.") LocalDate dateFin,
        @NotEmpty(message = "Indiquez au moins une plage horaire.") List<@Valid Plage> plages,
        @NotNull @Positive(message = "La capacité doit être positive.") Integer capacite,
        List<DayOfWeek> joursFermes) {

    public record Plage(@NotNull LocalTime heureDebut, @NotNull LocalTime heureFin) {}
}
