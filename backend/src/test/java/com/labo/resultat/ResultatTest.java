package com.labo.resultat;

import com.labo.Fabrique;
import com.labo.common.ErreurMetier;
import com.labo.demande.Demande;
import com.labo.demande.StatutDemande;
import com.labo.patient.Sexe;
import com.labo.security.Role;
import com.labo.security.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("RG5, RG6, RG8 – saisie, validation et correction d'un résultat")
class ResultatTest {

    private final Utilisateur technicien = Fabrique.utilisateur(4, Role.TECHNICIEN);
    private final Utilisateur biologiste = Fabrique.utilisateur(5, Role.BIOLOGISTE);
    private Resultat femme;
    private Resultat homme;

    @BeforeEach
    void preparer() {
        Demande dF = Fabrique.demande(Fabrique.patient(Sexe.F, 30), StatutDemande.EN_ANALYSE, Fabrique.hemoglobine());
        Demande dH = Fabrique.demande(Fabrique.patient(Sexe.M, 30), StatutDemande.EN_ANALYSE, Fabrique.hemoglobine());
        femme = Fabrique.resultat(dF, 0);
        homme = Fabrique.resultat(dH, 0);
    }

    @Test
    void rg8LesBornesDependentDuSexe() {
        femme.saisir("12.5", technicien);   // femme : 12–16 → normal
        homme.saisir("12.5", technicien);   // homme : 13–17 → bas
        assertThat(femme.getIndicateur()).isEqualTo(Indicateur.NORMAL);
        assertThat(homme.getIndicateur()).isEqualTo(Indicateur.BAS);
        assertThat(homme.getTechnicien()).isEqualTo(technicien);
        assertThat(homme.getDateSaisie()).isNotNull();
    }

    @Test
    void rg8LesBornesDependentDeLAge() {
        Demande enfant = Fabrique.demande(Fabrique.patient(Sexe.M, 10), StatutDemande.EN_ANALYSE, Fabrique.hemoglobine());
        Resultat r = Fabrique.resultat(enfant, 0);
        r.saisir("12", technicien);          // garçon 0–17 ans : 11–15 → normal
        assertThat(r.getIndicateur()).isEqualTo(Indicateur.NORMAL);
        assertThat(r.reference()).get().extracting(v -> v.getValeurMin()).isEqualTo(11.0);
    }

    @Test
    void rg5OnNeValidePasUnResultatNonSaisi() {
        assertThatThrownBy(() -> homme.valider(biologiste)).isInstanceOf(ErreurMetier.class);
    }

    @Test
    void rg5LaMemePersonneNePeutPasSaisirEtValider() {
        homme.saisir("14", technicien);
        assertThatThrownBy(() -> homme.valider(technicien))
                .isInstanceOf(ErreurMetier.class).hasMessageContaining("RG5");
        assertThat(homme.isVerrouille()).isFalse();
    }

    @Test
    void rg6UnResultatValideEstVerrouille() {
        homme.saisir("14", technicien);
        homme.valider(biologiste);
        assertThat(homme.isVerrouille()).isTrue();
        assertThat(homme.getBiologiste()).isEqualTo(biologiste);
        assertThatThrownBy(() -> homme.saisir("15", technicien))
                .isInstanceOf(ErreurMetier.class).hasMessageContaining("RG6");
        assertThat(homme.getValeur()).isEqualTo("14");
    }

    @Test
    void rg6LaCorrectionExigeUnMotifEtGardeLAncienneValeur() {
        homme.saisir("14", technicien);
        homme.valider(biologiste);

        assertThatThrownBy(() -> homme.corriger("18", " ", biologiste))
                .isInstanceOf(ErreurMetier.class).hasMessageContaining("motif");

        VersionResultat v = homme.corriger("18", "Erreur de transcription", biologiste);
        assertThat(v.getAncienneValeur()).isEqualTo("14");
        assertThat(v.getAuteur()).isEqualTo(biologiste);
        assertThat(homme.getValeur()).isEqualTo("18");
        assertThat(homme.getIndicateur()).isEqualTo(Indicateur.ELEVE);   // recalculé
        assertThat(homme.isVerrouille()).isTrue();                        // reste verrouillé
        assertThat(homme.getVersions()).hasSize(1);
    }

    @Test
    void rg6OnNeCorrigePasUnResultatNonValide() {
        homme.saisir("14", technicien);
        assertThatThrownBy(() -> homme.corriger("15", "motif", biologiste)).isInstanceOf(ErreurMetier.class);
    }
}
