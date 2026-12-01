package com.labo.examen.dto;

import com.labo.examen.ValeurReference;
import com.labo.patient.Sexe;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** JSON « ValeurReference » du front (aussi utilisé en entrée, id ignoré). */
public record ValeurReferenceDto(
        Long id,
        @NotNull(message = "Le sexe de la valeur de référence est obligatoire.") Sexe sexe,
        @NotNull @Min(value = 0, message = "L'âge minimum ne peut pas être négatif.") Integer ageMin,
        @NotNull Integer ageMax,
        @NotNull Double valeurMin,
        @NotNull Double valeurMax) {

    public static ValeurReferenceDto de(ValeurReference v) {
        return new ValeurReferenceDto(v.getId(), v.getSexe(), v.getAgeMin(), v.getAgeMax(), v.getValeurMin(), v.getValeurMax());
    }
}
