package com.labo.demande;

import com.labo.common.Dates;
import com.labo.common.ErreurMetier;
import com.labo.common.Numerotation;
import com.labo.demande.dto.DemandeDto;
import com.labo.demande.dto.DemandeRequest;
import com.labo.examen.Examen;
import com.labo.examen.ExamenRepository;
import com.labo.patient.Patient;
import com.labo.patient.PatientService;
import com.labo.rendezvous.RendezVous;
import com.labo.rendezvous.RendezVousRepository;
import com.labo.security.JournalService;
import com.labo.security.Role;
import com.labo.security.UtilisateurCourant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

/** M4 – Demandes d'analyses. */
@Service
public class DemandeService {

    private final DemandeRepository demandes;
    private final ExamenRepository examens;
    private final RendezVousRepository rendezVous;
    private final PatientService patients;
    private final Numerotation numerotation;
    private final JournalService journal;
    private final UtilisateurCourant courant;

    public DemandeService(DemandeRepository demandes, ExamenRepository examens, RendezVousRepository rendezVous,
                          PatientService patients, Numerotation numerotation, JournalService journal,
                          UtilisateurCourant courant) {
        this.demandes = demandes;
        this.examens = examens;
        this.rendezVous = rendezVous;
        this.patients = patients;
        this.numerotation = numerotation;
        this.journal = journal;
        this.courant = courant;
    }

    /* ------------------------------ Lecture ------------------------------ */

    @Transactional(readOnly = true)
    public List<DemandeDto> lister() {
        return demandes.toutes().stream().map(DemandeDto::de).toList();
    }

    @Transactional(readOnly = true)
    public List<DemandeDto> duPatient(Long patientId) {
        return demandes.duPatient(patientId).stream().map(DemandeDto::de).toList();
    }

    @Transactional(readOnly = true)
    public DemandeDto obtenir(Long id) {
        return DemandeDto.de(chargerAvecControle(id));
    }

    /** Entité, sans contrôle (pour les autres modules). */
    public Demande charger(Long id) {
        return demandes.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Demande"));
    }

    /** Entité, avec le contrôle RG7 si l'utilisateur est un patient. */
    public Demande chargerAvecControle(Long id) {
        Demande d = charger(id);
        verifierAcces(d);
        return d;
    }

    /**
     * RG7 : un patient ne voit que SES demandes, et seulement validées ou
     * remises. Sinon on répond « introuvable » (on ne révèle pas qu'elle existe).
     */
    public void verifierAcces(Demande d) {
        if (!courant.aLeRole(Role.PATIENT)) {
            return;
        }
        var compte = d.getPatient().getCompte();
        boolean sienne = compte != null && courant.id().map(compte.getId()::equals).orElse(false);
        if (!sienne || !d.getStatut().estTerminee()) {
            throw ErreurMetier.introuvable("Demande");
        }
    }

    /* ------------------------------ Écriture ----------------------------- */

    /**
     * T0 : création par la réceptionniste.
     * RG2 (un patient, au moins un examen) et RG11 (parts assurance / patient).
     */
    @Transactional
    public DemandeDto creer(DemandeRequest req) {
        Patient patient = patients.charger(req.patientId());
        if (!patient.isActif()) {
            throw ErreurMetier.regle("Ce patient est désactivé (RG12) : réactivez-le avant de créer une demande.");
        }
        var ids = new LinkedHashSet<>(req.examenIds().stream().filter(Objects::nonNull).toList());
        if (ids.isEmpty()) {
            throw ErreurMetier.regle("Une demande doit contenir au moins un examen (RG2).");
        }

        Demande d = new Demande();
        d.setNumero(numerotation.numeroDemande());
        d.setPatient(patient);
        d.setDateCreation(Dates.maintenant());
        d.setMedecinPrescripteur(req.medecinPrescripteur() == null ? null : req.medecinPrescripteur().trim());
        d.setUrgence(req.urgence());
        d.setStatut(StatutDemande.CREEE);

        BigDecimal total = BigDecimal.ZERO;
        for (Long examenId : ids) {
            Examen e = examens.findById(examenId).orElseThrow(() -> ErreurMetier.introuvable("Examen"));
            if (!e.isActif()) {
                throw ErreurMetier.regle("L'examen " + e.getCode() + " n'est plus proposé (désactivé).");
            }
            LigneDemande l = new LigneDemande();
            l.setDemande(d);
            l.setExamen(e);
            l.setPrixApplique(e.getPrix());
            d.getLignes().add(l);
            total = total.add(e.getPrix());
        }
        final BigDecimal montant = total;
        d.setMontantTotal(montant);

        // RG11 : selon la convention de l'affiliation en cours
        d.appliquerParts(patients.affiliationEnCours(patient.getId())
                .map(a -> CalculParts.calculer(montant, a.getConvention().getTauxCouverture(), a.getConvention().getPlafond()))
                .orElseGet(() -> CalculParts.sansAssurance(montant)));

        if (req.rendezVousId() != null) {
            lierRendezVous(d, req.rendezVousId());
        }

        demandes.save(d);
        journal.tracer("CREATION_DEMANDE", "Demande", d.getId(), d.getNumero() + " – " + d.getLignes().size() + " examen(s)");
        return DemandeDto.de(d);
    }

    /** Un rendez-vous confirmé génère la demande ; il passe alors « honoré » (MCD : Générer). */
    private void lierRendezVous(Demande d, Long rendezVousId) {
        RendezVous r = rendezVous.findById(rendezVousId).orElseThrow(() -> ErreurMetier.introuvable("Rendez-vous"));
        if (!r.getPatient().getId().equals(d.getPatient().getId())) {
            throw ErreurMetier.regle("Ce rendez-vous concerne un autre patient.");
        }
        if (demandes.existsByRendezVousId(rendezVousId)) {
            throw ErreurMetier.conflit("Ce rendez-vous a déjà donné lieu à une demande.");
        }
        r.honorer();
        d.setRendezVous(r);
    }

    /**
     * PATCH /demandes/{id}/statut : changement manuel (administrateur).
     * Les changements normaux sont automatiques (prélèvement, contrôle,
     * saisie, validation, consultation sur le portail).
     */
    @Transactional
    public DemandeDto changerStatut(Long id, StatutDemande nouveau) {
        Demande d = charger(id);
        changerStatut(d, nouveau);
        return DemandeDto.de(d);
    }

    /** Point unique de changement de statut : contrôle RG4 + journal d'audit. */
    public void changerStatut(Demande d, StatutDemande nouveau) {
        StatutDemande ancien = d.getStatut();
        d.changerStatut(nouveau);
        journal.tracer("CHANGEMENT_STATUT", "Demande", d.getId(), d.getNumero() + " : " + ancien + " → " + nouveau);
    }
}
