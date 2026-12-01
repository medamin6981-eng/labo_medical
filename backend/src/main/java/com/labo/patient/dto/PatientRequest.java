package com.labo.patient.dto;

import com.labo.patient.Sexe;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

/** Corps de POST /api/patients et PUT /api/patients/{id}. */
public record PatientRequest(
        @NotBlank(message = "Le nom est obligatoire.") String nom,
        @NotBlank(message = "Le prénom est obligatoire.") String prenom,
        @NotNull(message = "Le sexe est obligatoire.") Sexe sexe,
        @NotNull(message = "La date de naissance est obligatoire.")
        @Past(message = "La date de naissance doit être dans le passé.") LocalDate dateNaissance,
        String telephone,
        String adresse,
        /* Affiliation facultative (M10) */
        Long conventionId,
        String numeroAdherent) {
}
