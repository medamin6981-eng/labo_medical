package com.labo.echantillon;

import com.labo.Fabrique;
import com.labo.common.ErreurMetier;
import com.labo.demande.StatutDemande;
import com.labo.patient.Sexe;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("RG3, RG10 – cycle de vie d'un échantillon")
class EchantillonTest {

    private Echantillon nouveau() {
        var d = Fabrique.demande(Fabrique.patient(Sexe.F, 40), StatutDemande.PRELEVEE, Fabrique.hemoglobine());
        return Fabrique.echantillon(d, StatutEchantillon.PRELEVE);
    }

    @Test
    void rg3LeCodeBarresEncodeLIdentifiant() {
        assertThat(nouveau().getCodeBarres()).isEqualTo("ECH-2026-000050");
    }

    @Test
    void parcoursNormal() {
        Echantillon e = nouveau();
        e.receptionner();
        e.declarerConforme();
        assertThat(e.getStatut()).isEqualTo(StatutEchantillon.CONFORME);
        assertThat(e.getConforme()).isTrue();
    }

    @Test
    void onNeControlePasUnTubeNonReceptionne() {
        Echantillon e = nouveau();
        assertThatThrownBy(e::declarerConforme).isInstanceOf(ErreurMetier.class);
        assertThatThrownBy(() -> e.rejeter("Hémolysé")).isInstanceOf(ErreurMetier.class);
    }

    @Test
    void rg10LeRejetExigeUnMotif() {
        Echantillon e = nouveau();
        e.receptionner();
        assertThatThrownBy(() -> e.rejeter("  ")).isInstanceOf(ErreurMetier.class).hasMessageContaining("RG10");
        e.rejeter("Flacon non stérile");
        assertThat(e.getStatut()).isEqualTo(StatutEchantillon.REJETE);
        assertThat(e.getConforme()).isFalse();
        assertThat(e.getMotifRejet()).isEqualTo("Flacon non stérile");
        assertThatThrownBy(() -> e.rejeter("encore")).isInstanceOf(ErreurMetier.class);
    }
}
