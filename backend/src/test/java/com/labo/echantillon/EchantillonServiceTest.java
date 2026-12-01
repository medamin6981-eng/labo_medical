package com.labo.echantillon;

import com.labo.Fabrique;
import com.labo.common.ErreurMetier;
import com.labo.common.Numerotation;
import com.labo.demande.Demande;
import com.labo.demande.DemandeService;
import com.labo.demande.StatutDemande;
import com.labo.patient.Sexe;
import com.labo.resultat.ResultatService;
import com.labo.security.JournalService;
import com.labo.security.Role;
import com.labo.security.UtilisateurCourant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Prélèvement et rejet – RG3, RG10, T1, T6")
class EchantillonServiceTest {

    @Mock EchantillonRepository echantillons;
    @Mock DemandeService demandes;
    @Mock ResultatService resultats;
    @Mock Numerotation numerotation;
    @Mock JournalService journal;
    @Mock UtilisateurCourant courant;
    @InjectMocks EchantillonService service;

    private Demande demande;

    @BeforeEach
    void preparer() {
        demande = Fabrique.demande(Fabrique.patient(Sexe.F, 33), StatutDemande.CREEE, Fabrique.hemoglobine());
        when(demandes.charger(10L)).thenReturn(demande);
        when(courant.utilisateur()).thenReturn(Fabrique.utilisateur(3, Role.PRELEVEUR));
        when(numerotation.identifiantEchantillon()).thenReturn("ECH-2026-000001");
        when(echantillons.save(any(Echantillon.class))).thenAnswer(i -> i.getArgument(0));
        // changerStatut délègue à l'entité (contrôle RG4 réel)
        doAnswer(i -> { ((Demande) i.getArgument(0)).changerStatut(i.getArgument(1)); return null; })
                .when(demandes).changerStatut(any(Demande.class), any(StatutDemande.class));
    }

    @Test
    void t1LePrelevementGenereIdentifiantEtCodeBarres() {
        var dto = service.prelever(10L);
        assertThat(dto.identifiant()).isEqualTo("ECH-2026-000001");
        assertThat(dto.codeBarres()).isEqualTo("ECH-2026-000001");
        assertThat(dto.statut()).isEqualTo(StatutEchantillon.PRELEVE);
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.PRELEVEE);
    }

    @Test
    void unSecondPrelevementEstRefuseTantQueLeTubeEstValable() {
        demande.setStatut(StatutDemande.PRELEVEE);
        when(echantillons.existsByDemandeIdAndStatutNot(10L, StatutEchantillon.REJETE)).thenReturn(true);
        assertThatThrownBy(() -> service.prelever(10L)).isInstanceOf(ErreurMetier.class);
    }

    @Test
    void rg10ApresUnRejetUnNouveauPrelevementEstPossible() {
        demande.setStatut(StatutDemande.PRELEVEE);
        when(echantillons.existsByDemandeIdAndStatutNot(10L, StatutEchantillon.REJETE)).thenReturn(false);
        assertThat(service.prelever(10L).statut()).isEqualTo(StatutEchantillon.PRELEVE);
    }

    @Test
    void t6LeRejetEnCoursDAnalyseRameneLaDemandeAPrelevee() {
        demande.setStatut(StatutDemande.EN_ANALYSE);
        Echantillon tube = Fabrique.echantillon(demande, StatutEchantillon.CONFORME);
        tube.setPreleveur(Fabrique.utilisateur(3, Role.PRELEVEUR));
        when(echantillons.findById(50L)).thenReturn(Optional.of(tube));

        var dto = service.rejeter(50L, "Échantillon hémolysé");

        assertThat(dto.statut()).isEqualTo(StatutEchantillon.REJETE);
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.PRELEVEE);
        verify(resultats).annulerMesures(demande);
    }
}
