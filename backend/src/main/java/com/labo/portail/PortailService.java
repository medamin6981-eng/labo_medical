package com.labo.portail;

import com.labo.common.ErreurMetier;
import com.labo.demande.Demande;
import com.labo.demande.DemandeRepository;
import com.labo.demande.DemandeService;
import com.labo.demande.StatutDemande;
import com.labo.demande.dto.DemandeDto;
import com.labo.patient.Patient;
import com.labo.patient.PatientRepository;
import com.labo.patient.PatientService;
import com.labo.patient.dto.PatientDto;
import com.labo.rendezvous.RendezVousService;
import com.labo.rendezvous.dto.RendezVousDto;
import com.labo.security.JournalService;
import com.labo.security.UtilisateurCourant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * M9 – Portail patient. Aucune classe propre : il lit Patient, Demande,
 * Resultat, CompteRendu et RendezVous, toujours filtrés sur le patient
 * du jeton JWT (RG7).
 */
@Service
public class PortailService {

    private final PatientRepository patients;
    private final PatientService patientService;
    private final DemandeRepository demandes;
    private final DemandeService demandeService;
    private final RendezVousService rendezVous;
    private final JournalService journal;
    private final UtilisateurCourant courant;

    public PortailService(PatientRepository patients, PatientService patientService, DemandeRepository demandes,
                          DemandeService demandeService, RendezVousService rendezVous, JournalService journal,
                          UtilisateurCourant courant) {
        this.patients = patients;
        this.patientService = patientService;
        this.demandes = demandes;
        this.demandeService = demandeService;
        this.rendezVous = rendezVous;
        this.journal = journal;
        this.courant = courant;
    }

    /** Dossier lié au compte connecté. */
    private Patient moi() {
        Long compteId = courant.utilisateur().getId();
        return patients.findByCompteId(compteId).orElseThrow(() -> ErreurMetier.introuvable("Dossier patient lié à ce compte"));
    }

    @Transactional(readOnly = true)
    public PatientDto monDossier() {
        return patientService.versDto(moi());
    }

    /** RG7 : uniquement les demandes VALIDEE ou REMISE du patient connecté. */
    @Transactional(readOnly = true)
    public List<DemandeDto> mesResultats() {
        return demandes.duPatientDansLesStatuts(moi().getId(), List.of(StatutDemande.VALIDEE, StatutDemande.REMISE))
                .stream().map(DemandeDto::de).toList();
    }

    @Transactional(readOnly = true)
    public List<RendezVousDto> mesRendezVous() {
        return rendezVous.duPatient(moi().getId());
    }

    /** T5 : la première consultation du compte rendu fait passer la demande à « Remise ». */
    @Transactional
    public DemandeDto ouvrir(Long demandeId) {
        Demande d = demandeService.chargerAvecControle(demandeId); // RG7
        if (d.getStatut() == StatutDemande.VALIDEE) {
            demandeService.changerStatut(d, StatutDemande.REMISE);
            journal.tracer("REMISE", "Demande", d.getId(), d.getNumero() + " – consulté sur le portail");
        }
        return DemandeDto.de(d);
    }
}
