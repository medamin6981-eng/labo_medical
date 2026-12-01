package com.labo.rendezvous;

import com.labo.common.ErreurMetier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("RG9 et cycle de vie d'un rendez-vous")
class RendezVousTest {

    @Test
    void rg9UnCreneauEstCompletASaCapacite() {
        Creneau c = new Creneau();
        c.setCapacite(3);
        assertThat(c.estComplet(2)).isFalse();
        assertThat(c.estComplet(3)).isTrue();
    }

    @Test
    void confirmerPuisReporterPuisAnnuler() {
        RendezVous r = new RendezVous();
        r.setStatut(StatutRdv.EN_ATTENTE);
        r.confirmer();
        assertThat(r.getStatut()).isEqualTo(StatutRdv.CONFIRME);

        Creneau autre = new Creneau();
        r.reporter(autre);
        assertThat(r.getStatut()).isEqualTo(StatutRdv.REPORTE);
        assertThat(r.getCreneau()).isSameAs(autre);

        r.annuler();
        assertThat(r.getStatut()).isEqualTo(StatutRdv.ANNULE);
        assertThatThrownBy(r::confirmer).isInstanceOf(ErreurMetier.class);
        assertThatThrownBy(() -> r.reporter(new Creneau())).isInstanceOf(ErreurMetier.class);
    }

    @Test
    void unRendezVousHonoreNeBougePlus() {
        RendezVous r = new RendezVous();
        r.setStatut(StatutRdv.CONFIRME);
        r.honorer();
        assertThat(r.getStatut()).isEqualTo(StatutRdv.HONORE);
        assertThatThrownBy(r::annuler).isInstanceOf(ErreurMetier.class);
        assertThatThrownBy(r::honorer).isInstanceOf(ErreurMetier.class);
    }
}
