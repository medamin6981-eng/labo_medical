package com.labo.examen.dto;

import com.labo.examen.Bilan;
import com.labo.examen.Examen;

import java.math.BigDecimal;
import java.util.List;

/** JSON « Bilan » du front : un groupe d'examens à prix forfaitaire. */
public record BilanDto(Long id, String libelle, BigDecimal prix, List<Long> examenIds) {

    public static BilanDto de(Bilan b) {
        return new BilanDto(b.getId(), b.getLibelle(), b.getPrix(),
                b.getExamens().stream().map(Examen::getId).sorted().toList());
    }
}
