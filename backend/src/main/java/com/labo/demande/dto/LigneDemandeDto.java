package com.labo.demande.dto;

import com.labo.demande.LigneDemande;

import java.math.BigDecimal;

public record LigneDemandeDto(Long id, Long examenId, String examenCode, String examenLibelle, BigDecimal prixApplique) {

    public static LigneDemandeDto de(LigneDemande l) {
        var e = l.getExamen();
        return new LigneDemandeDto(l.getId(), e.getId(), e.getCode(), e.getLibelle(), l.getPrixApplique());
    }
}
