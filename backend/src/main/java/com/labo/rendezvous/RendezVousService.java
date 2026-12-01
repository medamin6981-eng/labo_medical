package com.labo.rendezvous;

import com.labo.common.Dates;
import com.labo.common.ErreurMetier;
import com.labo.patient.Patient;
import com.labo.patient.PatientRepository;
import com.labo.patient.PatientService;
import com.labo.rendezvous.dto.*;
import com.labo.security.JournalService;
import com.labo.security.Role;
import com.labo.security.UtilisateurCourant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** M5 – Créneaux et rendez-vous (au laboratoire ou à domicile). */
@Service
public class RendezVousService {

    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CreneauRepository creneaux;
    private final RendezVousRepository rendezVous;
    private final PatientService patients;
    private final PatientRepository patientRepository;
    private final JournalService journal;
    private final UtilisateurCourant courant;

    public RendezVousService(CreneauRepository creneaux, RendezVousRepository rendezVous, PatientService patients,
                             PatientRepository patientRepository, JournalService journal, UtilisateurCourant courant) {
        this.creneaux = creneaux;
        this.rendezVous = rendezVous;
        this.patients = patients;
        this.patientRepository = patientRepository;
        this.journal = journal;
        this.courant = courant;
    }

    /* ------------------------------ Créneaux ----------------------------- */

    /** GET /creneaux?debut=&fin= : créneaux de la période avec leur nombre de réservations. */
    @Transactional(readOnly = true)
    public List<CreneauDto> creneaux(LocalDate debut, LocalDate fin) {
        if (fin.isBefore(debut)) {
            throw ErreurMetier.regle("La date de fin doit suivre la date de début.");
        }
        Map<Long, Long> nb = new HashMap<>();
        for (Object[] ligne : rendezVous.nbReservationsEntre(debut, fin)) {
            nb.put((Long) ligne[0], (Long) ligne[1]);
        }
        return creneaux.findByDateBetweenOrderByDateAscHeureDebutAsc(debut, fin).stream()
                .map(c -> CreneauDto.de(c, nb.getOrDefault(c.getId(), 0L)))
                .toList();
    }

    /** Génère les créneaux d'une période (administrateur). Les créneaux existants sont conservés. */
    @Transactional
    public List<CreneauDto> generer(GenerationCreneauxRequest req) {
        if (req.dateFin().isBefore(req.dateDebut())) {
            throw ErreurMetier.regle("La date de fin doit suivre la date de début.");
        }
        if (req.dateDebut().plusDays(92).isBefore(req.dateFin())) {
            throw ErreurMetier.regle("Générez au plus trois mois de créneaux à la fois.");
        }
        for (var p : req.plages()) {
            if (!p.heureFin().isAfter(p.heureDebut())) {
                throw ErreurMetier.regle("Plage " + p.heureDebut() + " – " + p.heureFin() + " : l'heure de fin doit suivre l'heure de début.");
            }
        }
        List<DayOfWeek> fermes = req.joursFermes() == null ? List.of(DayOfWeek.SUNDAY) : req.joursFermes();
        List<CreneauDto> crees = new ArrayList<>();
        for (LocalDate jour = req.dateDebut(); !jour.isAfter(req.dateFin()); jour = jour.plusDays(1)) {
            if (fermes.contains(jour.getDayOfWeek())) continue;
            for (var p : req.plages()) {
                if (creneaux.existsByDateAndHeureDebut(jour, p.heureDebut())) continue;
                Creneau c = new Creneau();
                c.setDate(jour);
                c.setHeureDebut(p.heureDebut());
                c.setHeureFin(p.heureFin());
                c.setCapacite(req.capacite());
                creneaux.save(c);
                crees.add(CreneauDto.de(c, 0));
            }
        }
        journal.tracer("GENERATION_CRENEAUX", "Creneau", null,
                crees.size() + " créneau(x) du " + req.dateDebut().format(JOUR) + " au " + req.dateFin().format(JOUR));
        return crees;
    }

    /* ----------------------------- Rendez-vous --------------------------- */

    @Transactional(readOnly = true)
    public List<RendezVousDto> lister() {
        return rendezVous.tous().stream().map(RendezVousDto::de).toList();
    }

    @Transactional(readOnly = true)
    public List<RendezVousDto> duPatient(Long patientId) {
        return rendezVous.duPatient(patientId).stream().map(RendezVousDto::de).toList();
    }

    /**
     * POST /rendez-vous.
     *  - RG9 : refus si le créneau est complet (ligne du créneau verrouillée) ;
     *  - adresse obligatoire pour un prélèvement à domicile ;
     *  - un patient connecté au portail ne réserve que pour lui-même.
     */
    @Transactional
    public RendezVousDto reserver(RendezVousRequest req) {
        Patient patient = patientQuiReserve(req.patientId());
        if (!patient.isActif()) {
            throw ErreurMetier.regle("Ce patient est désactivé.");
        }
        if (req.lieu() == LieuRdv.DOMICILE && (req.adresseDomicile() == null || req.adresseDomicile().isBlank())) {
            throw ErreurMetier.regle("L'adresse est obligatoire pour un prélèvement à domicile.");
        }
        Creneau c = creneauDisponible(req.creneauId());

        RendezVous r = new RendezVous();
        r.setCreneau(c);
        r.setPatient(patient);
        r.setDateReservation(Dates.maintenant());
        r.setStatut(StatutRdv.EN_ATTENTE);
        r.setLieu(req.lieu());
        r.setAdresseDomicile(req.lieu() == LieuRdv.DOMICILE ? req.adresseDomicile().trim() : null);
        r.setMotif(req.motif() == null ? null : req.motif().trim());
        rendezVous.save(r);
        journal.tracer("RESERVATION_RDV", "RendezVous", r.getId(), libelle(r));
        return RendezVousDto.de(r);
    }

    /** PATCH /rendez-vous/{id} : confirmer, annuler ou reporter (tracé dans le journal). */
    @Transactional
    public RendezVousDto modifier(Long id, ActionRendezVousRequest req) {
        RendezVous r = rendezVous.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Rendez-vous"));
        switch (req.action()) {
            case CONFIRMER -> r.confirmer();
            case ANNULER -> r.annuler();
            case REPORTER -> {
                if (req.creneauId() == null) {
                    throw ErreurMetier.regle("Choisissez le nouveau créneau.");
                }
                if (req.creneauId().equals(r.getCreneau().getId())) {
                    throw ErreurMetier.regle("Le nouveau créneau est identique à l'ancien.");
                }
                r.reporter(creneauDisponible(req.creneauId()));
            }
        }
        journal.tracer(req.action() + "_RDV", "RendezVous", id, libelle(r));
        return RendezVousDto.de(r);
    }

    /* ------------------------------- Outils ------------------------------ */

    private Patient patientQuiReserve(Long patientIdDemande) {
        if (courant.aLeRole(Role.PATIENT)) {
            Long compteId = courant.id().orElseThrow();
            return patientRepository.findByCompteId(compteId)
                    .orElseThrow(() -> ErreurMetier.introuvable("Dossier patient lié à ce compte"));
        }
        if (patientIdDemande == null) {
            throw ErreurMetier.regle("Le patient est obligatoire.");
        }
        return patients.charger(patientIdDemande);
    }

    /** RG9 : verrouille le créneau, vérifie la date et la capacité. */
    private Creneau creneauDisponible(Long creneauId) {
        Creneau c = creneaux.verrouiller(creneauId).orElseThrow(() -> ErreurMetier.introuvable("Créneau"));
        if (c.getDate().isBefore(LocalDate.now())) {
            throw ErreurMetier.regle("Ce créneau est déjà passé.");
        }
        if (c.estComplet(rendezVous.nbReservations(c.getId()))) {
            throw ErreurMetier.conflit("Ce créneau est complet (RG9).");
        }
        return c;
    }

    private static String libelle(RendezVous r) {
        return r.getPatient().nomAffichage() + " – " + r.getCreneau().getDate().format(JOUR) + " " + r.getCreneau().getHeureDebut();
    }
}
