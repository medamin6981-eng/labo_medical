package com.labo.security;

/**
 * Expressions @PreAuthorize réutilisées dans les contrôleurs.
 * Elles reprennent le tableau « Droits par rôle » du dossier de projet
 * (et les gardes de routes du front Angular).
 *
 * Principe : la LECTURE des données du laboratoire est ouverte à tout le
 * personnel ; chaque ÉCRITURE est réservée au rôle qui en a la charge.
 */
public final class Droits {

    private Droits() {}

    public static final String PERSONNEL =
            "hasAnyRole('ADMIN','RECEPTIONNISTE','PRELEVEUR','TECHNICIEN','BIOLOGISTE')";
    public static final String PERSONNEL_OU_PATIENT =
            "hasAnyRole('ADMIN','RECEPTIONNISTE','PRELEVEUR','TECHNICIEN','BIOLOGISTE','PATIENT')";
    public static final String ADMIN = "hasRole('ADMIN')";
    public static final String ACCUEIL = "hasAnyRole('ADMIN','RECEPTIONNISTE')";
    public static final String ACCUEIL_OU_PATIENT = "hasAnyRole('ADMIN','RECEPTIONNISTE','PATIENT')";
    public static final String PRELEVEUR = "hasRole('PRELEVEUR')";
    public static final String TECHNICIEN = "hasRole('TECHNICIEN')";
    public static final String BIOLOGISTE = "hasRole('BIOLOGISTE')";
    public static final String PATIENT = "hasRole('PATIENT')";
}
