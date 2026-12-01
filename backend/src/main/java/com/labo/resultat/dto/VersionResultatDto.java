package com.labo.resultat.dto;

import com.labo.resultat.VersionResultat;

import java.time.LocalDateTime;

public record VersionResultatDto(Long id, String ancienneValeur, String auteurNom, LocalDateTime dateModif, String motif) {

    public static VersionResultatDto de(VersionResultat v) {
        return new VersionResultatDto(v.getId(), v.getAncienneValeur(), v.getAuteur().nomComplet(), v.getDateModif(), v.getMotif());
    }
}
