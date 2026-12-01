package com.labo.demande.dto;

import com.labo.demande.Demande;
import com.labo.demande.StatutDemande;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** JSON « Demande » du front. */
public record DemandeDto(Long id, String numero, Long patientId, String patientNom, LocalDateTime dateCreation,
                         String medecinPrescripteur, boolean urgence, StatutDemande statut,
                         BigDecimal montantTotal, BigDecimal partAssurance, BigDecimal partPatient,
                         List<LigneDemandeDto> lignes, Long rendezVousId) {

    public static DemandeDto de(Demande d) {
        var p = d.getPatient();
        return new DemandeDto(d.getId(), d.getNumero(), p.getId(), p.nomAffichage(), d.getDateCreation(),
                d.getMedecinPrescripteur(), d.isUrgence(), d.getStatut(),
                d.getMontantTotal(), d.getPartAssurance(), d.getPartPatient(),
                d.getLignes().stream().map(LigneDemandeDto::de).toList(),
                d.getRendezVous() == null ? null : d.getRendezVous().getId());
    }
}
