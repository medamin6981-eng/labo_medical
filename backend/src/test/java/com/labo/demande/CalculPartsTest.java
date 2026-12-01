package com.labo.demande;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RG11 – part assurance / part patient")
class CalculPartsTest {

    private static BigDecimal n(String s) {
        return new BigDecimal(s);
    }

    @Test
    void sansAssuranceLePatientPaieTout() {
        var p = CalculParts.sansAssurance(n("12500"));
        assertThat(p.partAssurance()).isEqualByComparingTo("0");
        assertThat(p.partPatient()).isEqualByComparingTo("12500");
    }

    @Test
    void partAssuranceEgaleMontantFoisTaux() {
        var p = CalculParts.calculer(n("7000"), n("0.80"), n("50000"));
        assertThat(p.partAssurance()).isEqualByComparingTo("5600");
        assertThat(p.partPatient()).isEqualByComparingTo("1400");
    }

    @Test
    void partAssuranceEstPlafonnee() {
        var p = CalculParts.calculer(n("40000"), n("0.70"), n("25000"));
        assertThat(p.partAssurance()).isEqualByComparingTo("25000");   // 28 000 plafonné à 25 000
        assertThat(p.partPatient()).isEqualByComparingTo("15000");
    }

    @Test
    void arrondiAuFrancEtSommeExacte() {
        var p = CalculParts.calculer(n("2500"), n("0.33"), n("100000"));
        assertThat(p.partAssurance()).isEqualByComparingTo("825");
        assertThat(p.partAssurance().add(p.partPatient())).isEqualByComparingTo("2500");
    }
}
