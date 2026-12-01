package com.labo;

import com.labo.demande.Demande;
import com.labo.demande.LigneDemande;
import com.labo.demande.StatutDemande;
import com.labo.echantillon.Echantillon;
import com.labo.echantillon.StatutEchantillon;
import com.labo.examen.Examen;
import com.labo.examen.FamilleExamen;
import com.labo.examen.TypeEchantillon;
import com.labo.examen.ValeurReference;
import com.labo.patient.Patient;
import com.labo.patient.Sexe;
import com.labo.resultat.Resultat;
import com.labo.security.Role;
import com.labo.security.Utilisateur;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Petits objets de test construits en mémoire (sans base de données). */
public final class Fabrique {

    private Fabrique() {}

    public static Utilisateur utilisateur(long id, Role role) {
        Utilisateur u = new Utilisateur();
        u.setId(id);
        u.setNom("NOM" + id);
        u.setPrenom("Prénom" + id);
        u.setEmail("u" + id + "@labo.cm");
        u.setRole(role);
        u.setActif(true);
        return u;
    }

    public static Patient patient(Sexe sexe, int age) {
        Patient p = new Patient();
        p.setId(1L);
        p.setNom("ATANGANA");
        p.setPrenom("Joseph");
        p.setSexe(sexe);
        p.setDateNaissance(LocalDate.now().minusYears(age).minusDays(10));
        p.setActif(true);
        return p;
    }

    /** Hémoglobine : homme 13–17, femme 12–16 (adultes). */
    public static Examen hemoglobine() {
        Examen e = new Examen();
        e.setId(1L);
        e.setCode("HB");
        e.setLibelle("Hémoglobine");
        e.setPrix(new BigDecimal("3000"));
        e.setDelaiHeures(4);
        e.setTypeEchantillon(TypeEchantillon.SANG);
        e.setUnite("g/dL");
        e.setActif(true);
        FamilleExamen f = new FamilleExamen();
        f.setId(1L);
        f.setLibelle("Hématologie");
        e.setFamille(f);
        e.getValeursReference().add(ref(e, Sexe.M, 18, 120, 13, 17));
        e.getValeursReference().add(ref(e, Sexe.F, 18, 120, 12, 16));
        e.getValeursReference().add(ref(e, Sexe.M, 0, 17, 11, 15));
        return e;
    }

    public static ValeurReference ref(Examen e, Sexe s, int ageMin, int ageMax, double min, double max) {
        ValeurReference v = new ValeurReference();
        v.setExamen(e);
        v.setSexe(s);
        v.setAgeMin(ageMin);
        v.setAgeMax(ageMax);
        v.setValeurMin(min);
        v.setValeurMax(max);
        return v;
    }

    public static Demande demande(Patient p, StatutDemande statut, Examen... examens) {
        Demande d = new Demande();
        d.setId(10L);
        d.setNumero("DEM-2026-00010");
        d.setPatient(p);
        d.setDateCreation(LocalDateTime.now());
        d.setStatut(statut);
        long idLigne = 100;
        for (Examen e : examens) {
            LigneDemande l = new LigneDemande();
            l.setId(idLigne++);
            l.setDemande(d);
            l.setExamen(e);
            l.setPrixApplique(e.getPrix());
            d.getLignes().add(l);
        }
        return d;
    }

    public static Echantillon echantillon(Demande d, StatutEchantillon statut) {
        Echantillon e = new Echantillon();
        e.setId(50L);
        e.setIdentifiant("ECH-2026-000050");
        e.genererCodeBarres();
        e.setDemande(d);
        e.setStatut(statut);
        return e;
    }

    public static Resultat resultat(Demande d, int ligne) {
        Resultat r = new Resultat();
        r.setId(200L + ligne);
        r.setLigneDemande(d.getLignes().get(ligne));
        r.setEchantillon(echantillon(d, StatutEchantillon.CONFORME));
        return r;
    }
}
