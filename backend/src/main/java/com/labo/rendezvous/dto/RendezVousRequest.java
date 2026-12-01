package com.labo.rendezvous.dto;

import com.labo.rendezvous.LieuRdv;
import jakarta.validation.constraints.NotNull;

/**
 * Corps de POST /api/rendez-vous.
 * patientId est ignoré quand c'est un patient qui réserve depuis le portail :
 * on prend alors son propre dossier.
 */
public record RendezVousRequest(
        @NotNull(message = "Le créneau est obligatoire.") Long creneauId,
        Long patientId,
        @NotNull(message = "Le lieu est obligatoire.") LieuRdv lieu,
        String adresseDomicile,
        String motif) {
}
