package com.labo.rapport.dto;

import java.math.BigDecimal;

/** Réponse de GET /api/tableau-de-bord (chiffres du jour). */
public record StatistiquesJour(long patientsDuJour, long demandesEnCours, long echantillonsATraiter,
                               long resultatsAValider, long rendezVousDuJour, BigDecimal recetteDuJour) {
}
