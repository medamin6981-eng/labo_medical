package com.labo.assurance.dto;

import com.labo.assurance.Convention;

import java.math.BigDecimal;

/** JSON « Convention » du front. tauxCouverture : 0.8 = 80 %. */
public record ConventionDto(Long id, Long assuranceId, String libelle, BigDecimal tauxCouverture, BigDecimal plafond) {

    public static ConventionDto de(Convention c) {
        return new ConventionDto(c.getId(), c.getAssurance().getId(), c.getLibelle(), c.getTauxCouverture(), c.getPlafond());
    }
}
