package com.labo.demo;

import com.labo.demande.Demande;
import com.labo.demande.DemandeRepository;
import com.labo.demande.DemandeService;
import com.labo.demande.StatutDemande;
import com.labo.demande.dto.DemandeRequest;
import com.labo.echantillon.Echantillon;
import com.labo.echantillon.EchantillonRepository;
import com.labo.echantillon.EchantillonService;
import com.labo.patient.PatientRepository;
import com.labo.rapport.CompteRenduRepository;
import com.labo.rendezvous.*;
import com.labo.rendezvous.dto.GenerationCreneauxRequest;
import com.labo.resultat.Resultat;
import com.labo.resultat.ResultatRepository;
import com.labo.resultat.ResultatService;
import com.labo.security.Utilisateur;
import com.labo.security.UtilisateurCourant;
import com.labo.security.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * JEU DE DÉMONSTRATION (labo.demo.reinitialiser = true).
 *
 * Au démarrage :
 *  1. la base est vidée puis rechargée avec les données de référence (script V2) ;
 *  2. le scénario du front (mock-db.ts) est rejoué EN PASSANT PAR LES SERVICES,
 *     donc avec toutes les règles de gestion : une demande à chaque étape du
 *     cycle de vie, un échantillon rejeté (RG10), des créneaux et des rendez-vous.
 * Les dates sont calculées autour du jour même : la démo est toujours « fraîche ».
 *
 * ⚠ Pour conserver ses données entre deux démarrages : DEMO_REINITIALISER=false.
 */
@Component
@ConditionalOnProperty(prefix = "labo.demo", name = "reinitialiser", havingValue = "true")
public class JeuDeDemo implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(JeuDeDemo.class);

    private final JdbcTemplate jdbc;
    private final DataSource dataSource;
    private final TransactionTemplate transaction;
    private final UtilisateurCourant courant;
    private final UtilisateurRepository utilisateurs;
    private final PatientRepository patients;
    private final DemandeService demandeService;
    private final DemandeRepository demandes;
    private final EchantillonService echantillonService;
    private final EchantillonRepository echantillons;
    private final ResultatService resultatService;
    private final ResultatRepository resultats;
    private final CompteRenduRepository comptesRendus;
    private final RendezVousService rendezVousService;
    private final CreneauRepository creneaux;
    private final RendezVousRepository rendezVous;

    public JeuDeDemo(JdbcTemplate jdbc, DataSource dataSource, TransactionTemplate transaction,
                     UtilisateurCourant courant, UtilisateurRepository utilisateurs, PatientRepository patients,
                     DemandeService demandeService, DemandeRepository demandes,
                     EchantillonService echantillonService, EchantillonRepository echantillons,
                     ResultatService resultatService, ResultatRepository resultats,
                     CompteRenduRepository comptesRendus, RendezVousService rendezVousService,
                     CreneauRepository creneaux, RendezVousRepository rendezVous) {
        this.jdbc = jdbc;
        this.dataSource = dataSource;
        this.transaction = transaction;
        this.courant = courant;
        this.utilisateurs = utilisateurs;
        this.patients = patients;
        this.demandeService = demandeService;
        this.demandes = demandes;
        this.echantillonService = echantillonService;
        this.echantillons = echantillons;
        this.resultatService = resultatService;
        this.resultats = resultats;
        this.comptesRendus = comptesRendus;
        this.rendezVousService = rendezVousService;
        this.creneaux = creneaux;
        this.rendezVous = rendezVous;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.warn("Jeu de démonstration : réinitialisation de la base (labo.demo.reinitialiser=true)");
        viderEtRecharger();
        transaction.executeWithoutResult(s -> {
            scenarioDemandes();
            creneauxEtRendezVous();
        });
        log.info("Jeu de démonstration prêt : comptes *@labo.cm, mot de passe demo1234");
    }

    /* --------------------- 1. Base remise à l'état initial ----------------- */

    private void viderEtRecharger() {
        jdbc.execute("""
                TRUNCATE compte_rendu, version_resultat, resultat, echantillon, ligne_demande, demande,
                         rendez_vous, creneau, affiliation, bilan_examen, bilan, valeur_reference, examen,
                         famille_examen, patient, convention, assurance, journal_audit, utilisateur
                RESTART IDENTITY CASCADE""");
        jdbc.execute("ALTER SEQUENCE seq_numero_dossier RESTART WITH 1");
        jdbc.execute("ALTER SEQUENCE seq_numero_demande RESTART WITH 1");
        jdbc.execute("ALTER SEQUENCE seq_identifiant_echantillon RESTART WITH 1");
        ResourceDatabasePopulator script = new ResourceDatabasePopulator(
                new ClassPathResource("db/migration/V2__donnees_reference.sql"));
        script.setSqlScriptEncoding("UTF-8");
        script.execute(dataSource);
    }

    /* ------------- 2. Une demande à chaque étape du cycle de vie ----------- */

    private record Etape(long patientId, String medecin, boolean urgence, List<Long> examens,
                         int jour, String heure, StatutDemande jusqua, List<String> valeurs, boolean avecRejet) {}

    private void scenarioDemandes() {
        Utilisateur reception = utilisateur(2), preleveur = utilisateur(3),
                technicien = utilisateur(4), biologiste = utilisateur(5);

        List<Etape> scenario = List.of(
                new Etape(5, "Dr NANA (Hôpital Laquintinie)", false, List.of(3L, 5L), -6, "08:10", StatutDemande.REMISE, List.of("1.32", "2.4"), false),
                new Etape(1, "Dr EBOGO", false, List.of(1L, 2L, 7L), -3, "09:00", StatutDemande.VALIDEE, List.of("14.2", "11.8", "0"), false),
                new Etape(3, "Dr NANA (Hôpital Laquintinie)", true, List.of(4L, 6L), -1, "10:20", StatutDemande.RESULTATS_SAISIS, List.of("15.6", "28"), false),
                new Etape(2, "Dr MOUKOKO", false, List.of(1L, 8L), 0, "07:45", StatutDemande.EN_ANALYSE, List.of("10.9"), false),
                new Etape(6, "Dr EBOGO", false, List.of(9L), 0, "08:30", StatutDemande.PRELEVEE, List.of(), true),
                new Etape(4, "Dr ABENA", true, List.of(3L, 7L, 8L), 0, "09:05", StatutDemande.CREEE, List.of(), false),
                new Etape(7, "Dr MOUKOKO", false, List.of(5L, 3L, 4L), 0, "09:40", StatutDemande.CREEE, List.of(), false));

        for (Etape e : scenario) {
            int cible = e.jusqua().ordinal();

            // T0 – création (réceptionniste) : RG2 + RG11
            Long id = courant.enTantQue(reception, () ->
                    demandeService.creer(new DemandeRequest(e.patientId(), e.medecin(), e.urgence(), e.examens(), null))).id();
            Demande d = demandes.findById(id).orElseThrow();
            d.setDateCreation(moment(e.jour(), e.heure()));
            if (cible < StatutDemande.PRELEVEE.ordinal()) continue;

            // T1 – prélèvement (préleveur) : RG3
            Long echId = prelever(preleveur, d, e, 20);
            if (e.avecRejet()) {
                // RG10 : tube rejeté par le technicien, puis nouveau prélèvement
                courant.enTantQue(technicien, () -> echantillonService.receptionner(echId));
                courant.enTantQue(technicien, () -> echantillonService.rejeter(echId, "Flacon non stérile"));
                prelever(preleveur, d, e, 35);
            }
            if (cible < StatutDemande.EN_ANALYSE.ordinal()) continue;

            // T2 – réception et contrôle conforme (technicien)
            courant.enTantQue(technicien, () -> echantillonService.receptionner(echId));
            courant.enTantQue(technicien, () -> echantillonService.declarerConforme(echId));

            // T3 – saisie (technicien) : RG8
            List<Resultat> liste = resultats.deLaDemande(d.getId());
            for (int i = 0; i < liste.size() && i < e.valeurs().size(); i++) {
                Resultat r = liste.get(i);
                String v = e.valeurs().get(i);
                courant.enTantQue(technicien, () -> resultatService.saisir(r.getId(), v));
                r.setDateSaisie(moment(e.jour(), "13:00"));
            }
            if (cible < StatutDemande.VALIDEE.ordinal()) continue;

            // T4 – validation (biologiste) : RG5, RG6, compte rendu
            for (Resultat r : liste) {
                courant.enTantQue(biologiste, () -> resultatService.valider(r.getId()));
                r.setDateValidation(moment(e.jour(), "16:00"));
            }
            comptesRendus.findByDemandeId(d.getId()).ifPresent(cr -> cr.setDateGeneration(moment(e.jour(), "16:05")));

            // T5 – remise (consultation par le patient)
            if (e.jusqua() == StatutDemande.REMISE) {
                demandeService.changerStatut(d, StatutDemande.REMISE);
            }
        }
    }

    private Long prelever(Utilisateur preleveur, Demande d, Etape e, int minutesApres) {
        Long echId = courant.enTantQue(preleveur, () -> echantillonService.prelever(d.getId())).id();
        Echantillon ech = echantillons.findById(echId).orElseThrow();
        ech.setDatePrelevement(moment(e.jour(), e.heure()).plusMinutes(minutesApres));
        return echId;
    }

    /* ----------------------- 3. Créneaux et rendez-vous -------------------- */

    private void creneauxEtRendezVous() {
        LocalDate lundi = LocalDate.now().with(DayOfWeek.MONDAY);
        List<GenerationCreneauxRequest.Plage> plages = List.of(
                plage("07:30", "08:30"), plage("08:30", "09:30"), plage("09:30", "10:30"),
                plage("10:30", "11:30"), plage("14:00", "15:00"));
        courant.enTantQue(utilisateur(1), () -> rendezVousService.generer(
                new GenerationCreneauxRequest(lundi, lundi.plusDays(11), plages, 3, List.of(DayOfWeek.SUNDAY))));

        List<Creneau> tous = creneaux.findByDateBetweenOrderByDateAscHeureDebutAsc(lundi, lundi.plusDays(11));
        // [n° de créneau (1 = premier), patient, lieu, motif, adresse]
        Object[][] exemples = {
                {1, 1L, LieuRdv.LABORATOIRE, "Bilan de contrôle", null},
                {2, 7L, LieuRdv.LABORATOIRE, "Glycémie à jeun", null},
                {3, 4L, LieuRdv.DOMICILE, "Prélèvement à domicile", "Logbessou, Douala"},
                {8, 2L, LieuRdv.LABORATOIRE, "Bilan de fièvre", null},
                {12, 5L, LieuRdv.LABORATOIRE, "Bilan lipidique", null},
                {13, 6L, LieuRdv.DOMICILE, "Prélèvement à domicile", "Ndokoti, Douala"},
                {17, 3L, LieuRdv.LABORATOIRE, "Contrôle créatinine", null},
                {22, 1L, LieuRdv.LABORATOIRE, "Résultats + nouveau bilan", null}};
        int n = 0;
        for (Object[] x : exemples) {
            n++;
            // Inscrits directement : certains créneaux de la semaine sont déjà passés
            RendezVous r = new RendezVous();
            r.setCreneau(tous.get((Integer) x[0] - 1));
            r.setPatient(patients.findById((Long) x[1]).orElseThrow());
            r.setDateReservation(LocalDateTime.of(lundi.minusDays(7), LocalTime.of(10, 0)));
            r.setStatut(n % 3 == 0 ? StatutRdv.EN_ATTENTE : StatutRdv.CONFIRME);
            r.setLieu((LieuRdv) x[2]);
            r.setMotif((String) x[3]);
            r.setAdresseDomicile((String) x[4]);
            rendezVous.save(r);
        }
    }

    /* ------------------------------- Outils ------------------------------ */

    private Utilisateur utilisateur(long id) {
        return utilisateurs.findById(id).orElseThrow();
    }

    private static LocalDateTime moment(int decalageJours, String heure) {
        return LocalDate.now().plusDays(decalageJours).atTime(LocalTime.parse(heure));
    }

    private static GenerationCreneauxRequest.Plage plage(String debut, String fin) {
        return new GenerationCreneauxRequest.Plage(LocalTime.parse(debut), LocalTime.parse(fin));
    }
}
