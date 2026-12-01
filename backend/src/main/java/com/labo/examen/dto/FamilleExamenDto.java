package com.labo.examen.dto;

import com.labo.examen.FamilleExamen;

public record FamilleExamenDto(Long id, String libelle) {

    public static FamilleExamenDto de(FamilleExamen f) {
        return new FamilleExamenDto(f.getId(), f.getLibelle());
    }
}
