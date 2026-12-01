package com.labo.common;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.temporal.ChronoUnit;

/** Petits outils de dates partagés. */
public final class Dates {

    private Dates() {}

    /** Date-heure actuelle à la seconde près (lisible dans le JSON et le PDF). */
    public static LocalDateTime maintenant() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    /** Âge en années révolues (sert aux valeurs de référence, RG8). */
    public static int age(LocalDate dateNaissance, LocalDate aLaDate) {
        return Period.between(dateNaissance, aLaDate).getYears();
    }
}
