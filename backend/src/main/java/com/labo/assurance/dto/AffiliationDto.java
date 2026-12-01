package com.labo.assurance.dto;

import com.labo.assurance.Affiliation;

import java.math.BigDecimal;
import java.time.LocalDate;

/** JSON « Affiliation » du front (affiliation en cours d'un patient). */
public record AffiliationDto(Long id, Long conventionId, String assuranceNom, String conventionLibelle,
                             BigDecimal tauxCouverture, String numeroAdherent, LocalDate dateDebut, LocalDate dateFin) {

    public static AffiliationDto de(Affiliation a) {
        var c = a.getConvention();
        return new AffiliationDto(a.getId(), c.getId(), c.getAssurance().getNom(), c.getLibelle(),
                c.getTauxCouverture(), a.getNumeroAdherent(), a.getDateDebut(), a.getDateFin());
    }
}
