package com.labo.demande;

import com.labo.Fabrique;
import com.labo.assurance.Affiliation;
import com.labo.assurance.Assurance;
import com.labo.assurance.Convention;
import com.labo.common.ErreurMetier;
import com.labo.common.Numerotation;
import com.labo.demande.dto.DemandeDto;
import com.labo.demande.dto.DemandeRequest;
import com.labo.examen.Examen;
import com.labo.examen.ExamenRepository;
import com.labo.patient.Patient;
import com.labo.patient.PatientService;
import com.labo.patient.Sexe;
import com.labo.rendezvous.RendezVousRepository;
import com.labo.security.JournalService;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Création d'une demande – RG2, RG11, RG12")
class DemandeServiceTest {

    @Mock DemandeRepository demandes;
    @Mock ExamenRepository examens;
    @Mock RendezVousRepository rendezVous;
    @Mock PatientService patients;
    @Mock Numerotation numerotation;
    @Mock JournalService journal;
    @Mock UtilisateurCourant courant;
    @InjectMocks DemandeService service;

    private Patient patient;
    private Examen hb;
    private Examen gly;

    @BeforeEach
    void preparer() {
        patient = Fabrique.patient(Sexe.M, 45);
        hb = Fabrique.hemoglobine();                 // 3 000 FCFA
        gly = Fabrique.hemoglobine();
        gly.setId(3L);
        gly.setCode("GLY");
        gly.setPrix(new BigDecimal("4000"));         // 4 000 FCFA
        when(patients.charger(1L)).thenReturn(patient);
        when(examens.findById(1L)).thenReturn(Optional.of(hb));
        when(examens.findById(3L)).thenReturn(Optional.of(gly));
        when(numerotation.numeroDemande()).thenReturn("DEM-2026-00001");
        when(demandes.save(any(Demande.class))).thenAnswer(i -> i.getArgument(0));
    }

    private static DemandeRequest req(List<Long> examens) {
        return new DemandeRequest(1L, "Dr EBOGO", false, examens, null);
    }

    @Test
    void rg11SansAssuranceLePatientPaieTout() {
        when(patients.affiliationEnCours(1L)).thenReturn(Optional.empty());
        DemandeDto d = service.creer(req(List.of(1L, 3L)));
        assertThat(d.statut()).isEqualTo(StatutDemande.CREEE);
        assertThat(d.montantTotal()).isEqualByComparingTo("7000");
        assertThat(d.partAssurance()).isEqualByComparingTo("0");
        assertThat(d.partPatient()).isEqualByComparingTo("7000");
        assertThat(d.lignes()).hasSize(2);
        verify(journal).tracer(eq("CREATION_DEMANDE"), eq("Demande"), any(), any());
    }

    @Test
    void rg11AvecConvention80Pourcent() {
        Assurance a = new Assurance();
        a.setNom("SantéPlus");
        Convention c = new Convention();
        c.setAssurance(a);
        c.setTauxCouverture(new BigDecimal("0.80"));
        c.setPlafond(new BigDecimal("50000"));
        Affiliation af = new Affiliation();
        af.setConvention(c);
        when(patients.affiliationEnCours(1L)).thenReturn(Optional.of(af));

        DemandeDto d = service.creer(req(List.of(1L, 3L)));
        assertThat(d.partAssurance()).isEqualByComparingTo("5600");
        assertThat(d.partPatient()).isEqualByComparingTo("1400");
    }

    @Test
    void rg2UnExamenEnDoubleNEstCompteQuUneFois() {
        when(patients.affiliationEnCours(1L)).thenReturn(Optional.empty());
        DemandeDto d = service.creer(req(List.of(1L, 1L)));
        assertThat(d.lignes()).hasSize(1);
        assertThat(d.montantTotal()).isEqualByComparingTo("3000");
    }

    @Test
    void rg12PatientDesactiveRefuse() {
        patient.setActif(false);
        assertThatThrownBy(() -> service.creer(req(List.of(1L)))).isInstanceOf(ErreurMetier.class);
        verify(demandes, never()).save(any());
    }

    @Test
    void examenDesactiveRefuse() {
        hb.setActif(false);
        when(patients.affiliationEnCours(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.creer(req(List.of(1L)))).isInstanceOf(ErreurMetier.class)
                .hasMessageContaining("HB");
    }
}
