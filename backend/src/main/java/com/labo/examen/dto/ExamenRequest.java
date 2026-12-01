package com.labo.examen.dto;

import com.labo.examen.TypeEchantillon;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

/** Corps de POST /api/examens. */
public record ExamenRequest(
        @NotBlank(message = "Le code est obligatoire.") String code,
        @NotBlank(message = "Le libellé est obligatoire.") String libelle,
        @NotNull(message = "Le prix est obligatoire.") @Positive(message = "Le prix doit être positif.") BigDecimal prix,
        @NotNull(message = "Le délai est obligatoire.") @Positive(message = "Le délai doit être positif.") Integer delaiHeures,
        @NotNull(message = "Le type d'échantillon est obligatoire.") TypeEchantillon typeEchantillon,
        String unite,
        @NotNull(message = "La famille est obligatoire.") Long familleId,
        List<@Valid ValeurReferenceDto> valeursReference) {
}
