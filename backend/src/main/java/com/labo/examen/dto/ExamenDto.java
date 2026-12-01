package com.labo.examen.dto;

import com.labo.examen.Examen;
import com.labo.examen.TypeEchantillon;

import java.math.BigDecimal;
import java.util.List;

/** JSON « Examen » du front, avec ses valeurs de référence. */
public record ExamenDto(Long id, String code, String libelle, BigDecimal prix, Integer delaiHeures,
                        TypeEchantillon typeEchantillon, String unite, boolean actif,
                        Long familleId, String familleLibelle, List<ValeurReferenceDto> valeursReference) {

    public static ExamenDto de(Examen e) {
        return new ExamenDto(e.getId(), e.getCode(), e.getLibelle(), e.getPrix(), e.getDelaiHeures(),
                e.getTypeEchantillon(), e.getUnite(), e.isActif(), e.getFamille().getId(), e.getFamille().getLibelle(),
                e.getValeursReference().stream().map(ValeurReferenceDto::de).toList());
    }
}
