package com.labo.patient;

import com.labo.assurance.Affiliation;
import com.labo.assurance.AffiliationRepository;
import com.labo.assurance.Convention;
import com.labo.assurance.ConventionRepository;
import com.labo.assurance.dto.AffiliationDto;
import com.labo.common.ErreurMetier;
import com.labo.common.Numerotation;
import com.labo.patient.dto.CompteRequest;
import com.labo.patient.dto.PatientDto;
import com.labo.patient.dto.PatientRequest;
import com.labo.security.JournalService;
import com.labo.security.Role;
import com.labo.security.Utilisateur;
import com.labo.security.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** M2 – Patients (+ affiliation M10 et compte du portail M9). */
@Service
public class PatientService {

    private final PatientRepository patients;
    private final AffiliationRepository affiliations;
    private final ConventionRepository conventions;
    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder encodeur;
    private final Numerotation numerotation;
    private final JournalService journal;

    public PatientService(PatientRepository patients, AffiliationRepository affiliations,
                          ConventionRepository conventions, UtilisateurRepository utilisateurs,
                          PasswordEncoder encodeur, Numerotation numerotation, JournalService journal) {
        this.patients = patients;
        this.affiliations = affiliations;
        this.conventions = conventions;
        this.utilisateurs = utilisateurs;
        this.encodeur = encodeur;
        this.numerotation = numerotation;
        this.journal = journal;
    }

    /* ------------------------------ Lecture ------------------------------ */

    @Transactional(readOnly = true)
    public List<PatientDto> lister(String recherche) {
        String q = recherche == null ? "" : recherche.trim().toLowerCase();
        List<Patient> liste = patients.rechercher(q);
        // Affiliations en cours de tous les patients en une seule requête
        Map<Long, AffiliationDto> parPatient = new HashMap<>();
        if (!liste.isEmpty()) {
            for (Affiliation a : affiliations.enCoursPour(liste.stream().map(Patient::getId).toList(), LocalDate.now())) {
                parPatient.putIfAbsent(a.getPatient().getId(), AffiliationDto.de(a));
            }
        }
        return liste.stream().map(p -> PatientDto.de(p, parPatient.get(p.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public PatientDto obtenir(Long id) {
        return versDto(charger(id));
    }

    /** Entité (pour les autres modules). */
    public Patient charger(Long id) {
        return patients.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Patient"));
    }

    /** Affiliation valable aujourd'hui (sert au calcul RG11). */
    public Optional<Affiliation> affiliationEnCours(Long patientId) {
        return affiliations.enCours(patientId, LocalDate.now()).stream().findFirst();
    }

    public PatientDto versDto(Patient p) {
        return PatientDto.de(p, affiliationEnCours(p.getId()).map(AffiliationDto::de).orElse(null));
    }

    /* ------------------------------ Écriture ----------------------------- */

    /** RG1 : le numéro de dossier est généré ici, jamais saisi. */
    @Transactional
    public PatientDto creer(PatientRequest req) {
        Patient p = new Patient();
        p.setNumeroDossier(numerotation.numeroDossier());
        remplir(p, req);
        p.setActif(true);
        patients.save(p);
        mettreAJourAffiliation(p, req);
        journal.tracer("CREATION_PATIENT", "Patient", p.getId(), p.getNumeroDossier() + " – " + p.nomAffichage());
        return versDto(p);
    }

    @Transactional
    public PatientDto modifier(Long id, PatientRequest req) {
        Patient p = charger(id);
        remplir(p, req);
        mettreAJourAffiliation(p, req);
        journal.tracer("MODIFICATION_PATIENT", "Patient", id, p.getNumeroDossier());
        return versDto(p);
    }

    /** RG12 : désactivation / réactivation, jamais de suppression. */
    @Transactional
    public PatientDto basculerActif(Long id) {
        Patient p = charger(id);
        p.setActif(!p.isActif());
        if (p.getCompte() != null) {
            p.getCompte().setActif(p.isActif()); // le compte portail suit le dossier
        }
        journal.tracer(p.isActif() ? "REACTIVATION_PATIENT" : "DESACTIVATION_PATIENT", "Patient", id, p.getNumeroDossier());
        return versDto(p);
    }

    /** M9 : ouvre le compte du portail patient et le lie au dossier (patient.utilisateur_id). */
    @Transactional
    public PatientDto creerCompte(Long id, CompteRequest req) {
        Patient p = charger(id);
        if (!p.isActif()) {
            throw ErreurMetier.regle("Ce patient est désactivé.");
        }
        if (p.getCompte() != null) {
            throw ErreurMetier.conflit("Ce patient a déjà un compte portail (" + p.getCompte().getEmail() + ").");
        }
        String email = req.email().trim().toLowerCase();
        if (utilisateurs.existsByEmailIgnoreCase(email)) {
            throw ErreurMetier.conflit("Cet email est déjà utilisé.");
        }
        Utilisateur u = new Utilisateur();
        u.setNom(p.getNom());
        u.setPrenom(p.getPrenom());
        u.setEmail(email);
        u.setRole(Role.PATIENT);
        u.setMotDePasseHash(encodeur.encode(req.motDePasse()));
        u.setActif(true);
        utilisateurs.save(u);
        p.setCompte(u);
        journal.tracer("CREATION_COMPTE_PORTAIL", "Patient", id, p.getNumeroDossier() + " → " + email);
        return versDto(p);
    }

    /* ------------------------------- Outils ------------------------------ */

    private void remplir(Patient p, PatientRequest req) {
        p.setNom(req.nom().trim().toUpperCase());
        p.setPrenom(req.prenom().trim());
        p.setSexe(req.sexe());
        p.setDateNaissance(req.dateNaissance());
        p.setTelephone(vide(req.telephone()));
        p.setAdresse(vide(req.adresse()));
    }

    /**
     * Met à jour l'affiliation en cours sans effacer l'historique :
     *  - même convention et même n° d'adhérent → rien ne change ;
     *  - sinon l'affiliation en cours est clôturée hier et une nouvelle
     *    commence aujourd'hui pour un an.
     */
    private void mettreAJourAffiliation(Patient p, PatientRequest req) {
        LocalDate aujourdhui = LocalDate.now();
        Optional<Affiliation> actuelle = affiliationEnCours(p.getId());
        Long conventionId = req.conventionId();
        String numero = vide(req.numeroAdherent());

        if (conventionId != null && numero == null) {
            throw ErreurMetier.regle("Le numéro d'adhérent est obligatoire pour une affiliation.");
        }
        if (actuelle.isPresent() && conventionId != null
                && actuelle.get().getConvention().getId().equals(conventionId)
                && actuelle.get().getNumeroAdherent().equals(numero)) {
            return; // inchangée
        }
        actuelle.ifPresent(a -> {
            if (a.getDateDebut().isBefore(aujourdhui)) {
                a.setDateFin(aujourdhui.minusDays(1));
            } else {
                affiliations.delete(a); // commencée aujourd'hui même : simple erreur de saisie
            }
        });
        if (conventionId != null) {
            Convention c = conventions.findById(conventionId).orElseThrow(() -> ErreurMetier.introuvable("Convention"));
            Affiliation a = new Affiliation();
            a.setPatient(p);
            a.setConvention(c);
            a.setNumeroAdherent(numero);
            a.setDateDebut(aujourdhui);
            a.setDateFin(aujourdhui.plusYears(1).minusDays(1));
            affiliations.save(a);
        }
        affiliations.flush();
    }

    private static String vide(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
