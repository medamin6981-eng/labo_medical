package com.labo.rapport.dto;

import com.labo.rapport.CompteRendu;

import java.time.LocalDateTime;

/** JSON « CompteRendu » du front (attention : le front attend « cheminPDF »). */
public record CompteRenduDto(Long id, Long demandeId, LocalDateTime dateGeneration, String signataireNom, String cheminPDF) {

    public static CompteRenduDto de(CompteRendu c) {
        return new CompteRenduDto(c.getId(), c.getDemande().getId(), c.getDateGeneration(),
                "Dr " + c.getSignataire().nomComplet(), c.getCheminPdf());
    }
}
