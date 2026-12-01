package com.labo.resultat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RG8 – indicateur normal / bas / élevé")
class IndicateurTest {

    @Test
    void compareAuxBornes() {
        assertThat(Indicateur.calculer("12.9", 13.0, 17.0)).isEqualTo(Indicateur.BAS);
        assertThat(Indicateur.calculer("13", 13.0, 17.0)).isEqualTo(Indicateur.NORMAL);   // borne incluse
        assertThat(Indicateur.calculer("17", 13.0, 17.0)).isEqualTo(Indicateur.NORMAL);
        assertThat(Indicateur.calculer("17.1", 13.0, 17.0)).isEqualTo(Indicateur.ELEVE);
    }

    @Test
    void accepteLaVirguleDecimale() {
        assertThat(Indicateur.calculer("1,32", 0.7, 1.1)).isEqualTo(Indicateur.ELEVE);
    }

    @Test
    void valeurTexteOuSansBornesDonneNull() {
        assertThat(Indicateur.calculer("Négatif", 0.0, 0.0)).isNull();
        assertThat(Indicateur.calculer("5", null, null)).isNull();
    }
}
