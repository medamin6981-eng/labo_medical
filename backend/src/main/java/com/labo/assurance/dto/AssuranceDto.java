package com.labo.assurance.dto;

import com.labo.assurance.Assurance;

import java.util.List;

/** JSON « Assurance » du front, avec ses conventions. */
public record AssuranceDto(Long id, String nom, String contact, List<ConventionDto> conventions) {

    public static AssuranceDto de(Assurance a) {
        return new AssuranceDto(a.getId(), a.getNom(), a.getContact(),
                a.getConventions().stream().map(ConventionDto::de).toList());
    }
}
