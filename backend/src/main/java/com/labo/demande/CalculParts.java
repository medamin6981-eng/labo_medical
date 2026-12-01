package com.labo.demande;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * RG11 – Demande.calculerParts() :
 *   part assurance = montant × taux, plafonnée au plafond de la convention ;
 *   part patient   = montant − part assurance.
 * Les montants sont en FCFA, arrondis au franc près.
 */
public final class CalculParts {

    private CalculParts() {}

    public record Parts(BigDecimal partAssurance, BigDecimal partPatient) {}

    /** Patient sans assurance : il paie tout. */
    public static Parts sansAssurance(BigDecimal montant) {
        return new Parts(BigDecimal.ZERO.setScale(2), montant.setScale(2, RoundingMode.HALF_UP));
    }

    public static Parts calculer(BigDecimal montant, BigDecimal taux, BigDecimal plafond) {
        BigDecimal assurance = montant.multiply(taux).setScale(0, RoundingMode.HALF_UP);
        if (plafond != null && assurance.compareTo(plafond) > 0) {
            assurance = plafond;
        }
        assurance = assurance.setScale(2, RoundingMode.HALF_UP);
        return new Parts(assurance, montant.setScale(2, RoundingMode.HALF_UP).subtract(assurance));
    }
}
