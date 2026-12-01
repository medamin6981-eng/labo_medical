package com.labo.demande;

import com.labo.common.ErreurMetier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static com.labo.demande.StatutDemande.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("RG4 – ordre des statuts d'une demande")
class StatutDemandeTest {

    @Test
    void chaqueStatutPasseAuSuivant() {
        assertThat(CREEE.peutPasserA(PRELEVEE)).isTrue();          // T1
        assertThat(PRELEVEE.peutPasserA(EN_ANALYSE)).isTrue();     // T2
        assertThat(EN_ANALYSE.peutPasserA(RESULTATS_SAISIS)).isTrue(); // T3
        assertThat(RESULTATS_SAISIS.peutPasserA(VALIDEE)).isTrue(); // T4
        assertThat(VALIDEE.peutPasserA(REMISE)).isTrue();          // T5
        assertThat(REMISE.suivant()).isNull();
    }

    @Test
    void aucuneEtapeNePeutEtreSautee() {
        assertThat(CREEE.peutPasserA(EN_ANALYSE)).isFalse();
        assertThat(EN_ANALYSE.peutPasserA(VALIDEE)).isFalse();
        assertThat(CREEE.peutPasserA(REMISE)).isFalse();
    }

    @Test
    void pasDeRetourArriereSaufT6() {
        assertThat(EN_ANALYSE.peutPasserA(PRELEVEE)).isTrue();     // T6 : échantillon rejeté
        assertThat(VALIDEE.peutPasserA(RESULTATS_SAISIS)).isFalse();
        assertThat(RESULTATS_SAISIS.peutPasserA(PRELEVEE)).isFalse();
    }

    @Test
    void demandeRefuseUneTransitionInterdite() {
        Demande d = new Demande();
        d.setStatut(CREEE);
        assertThatThrownBy(() -> d.changerStatut(VALIDEE))
                .isInstanceOf(ErreurMetier.class)
                .hasMessageContaining("RG4")
                .extracting(e -> ((ErreurMetier) e).getStatut()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(d.getStatut()).isEqualTo(CREEE);

        d.changerStatut(PRELEVEE);
        assertThat(d.getStatut()).isEqualTo(PRELEVEE);
    }
}
