package com.labo.assurance.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/** Corps de POST /api/conventions. */
public record ConventionRequest(
        @NotNull(message = "L'assurance est obligatoire.") Long assuranceId,
        @NotBlank(message = "Le libellé est obligatoire.") String libelle,
        @NotNull(message = "Le taux est obligatoire.")
        @DecimalMin(value = "0", message = "Le taux doit être compris entre 0 et 100 %.")
        @DecimalMax(value = "1", message = "Le taux doit être compris entre 0 et 100 %.") BigDecimal tauxCouverture,
        @NotNull(message = "Le plafond est obligatoire.")
        @PositiveOrZero(message = "Le plafond ne peut pas être négatif.") BigDecimal plafond) {
}
