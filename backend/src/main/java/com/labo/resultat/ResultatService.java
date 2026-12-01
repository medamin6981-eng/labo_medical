package com.labo.resultat;

import com.labo.common.Dates;
import com.labo.common.ErreurMetier;
import com.labo.demande.Demande;
import com.labo.demande.DemandeService;
import com.labo.demande.LigneDemande;
import com.labo.demande.StatutDemande;
import com.labo.echantillon.Echantillon;
import com.labo.rapport.CompteRendu;
import com.labo.rapport.CompteRenduRepository;
import com.labo.resultat.dto.ResultatDto;
import com.labo.security.JournalService;
import com.labo.security.Role;
import com.labo.security.Utilisateur;
import com.labo.security.UtilisateurCourant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * M7 – Résultats et validation.
 *  RG5 : saisie par le technicien, validation par le biologiste ;
 *  RG6 : un résultat validé est verrouillé, toute correction est historisée ;
 *  RG8 : indicateur NORMAL / BAS / ELEVE selon le sexe et l'âge.
 */
@Service
public class ResultatService {

    private final ResultatRepository resultats;
    private final CompteRenduRepository comptesRendus;
    private final DemandeService demandes;
    private final JournalService journal;
    private final UtilisateurCourant courant;

    public ResultatService(ResultatRepository resultats, CompteRenduRepository comptesRendus,
                           DemandeService demandes, JournalService journal, UtilisateurCourant courant) {
        this.resultats = resultats;
        this.comptesRendus = comptesRendus;
        this.demandes = demandes;
        this.journal = journal;
        this.courant = courant;
    }

    /* ------------------------------ Lecture ------------------------------ */

    @Transactional(readOnly = true)
    public List<ResultatDto> lister() {
        return resultats.tous().stream().map(ResultatDto::de).toList();
    }

    /** RG7 : un patient ne voit que les résultats validés de SES demandes validées. */
    @Transactional(readOnly = true)
    public List<ResultatDto> deLaDemande(Long demandeId) {
        Demande d = demandes.chargerAvecControle(demandeId);
        boolean patient = courant.aLeRole(Role.PATIENT);
        return resultats.deLaDemande(d.getId()).stream()
                .filter(r -> !patient || r.isVerrouille())
                .map(ResultatDto::de)
                .toList();
    }

    /* --------------------- Création (contrôle conforme) ------------------ */

    /**
     * Appelé quand un échantillon est déclaré conforme (T2) : chaque examen de
     * la demande reçoit un résultat « à saisir » rattaché à ce tube. Après un
     * rejet (RG10), les résultats non validés repartent de zéro sur le nouveau tube.
     */
    public void preparerResultats(Demande d, Echantillon echantillon) {
        for (LigneDemande l : d.getLignes()) {
            resultats.findByLigneDemandeId(l.getId()).ifPresentOrElse(
                    r -> r.reprendreSur(echantillon),
                    () -> {
                        Resultat r = new Resultat();
                        r.setLigneDemande(l);
                        r.setEchantillon(echantillon);
                        r.setVerrouille(false);
                        resultats.save(r);
                    });
        }
    }

    /** RG10 / T6 : l'échantillon est rejeté, les mesures non validées faites dessus sont annulées. */
    public void annulerMesures(Demande d) {
        for (Resultat r : resultats.deLaDemande(d.getId())) {
            r.reprendreSur(r.getEchantillon());
        }
    }

    /* ------------------------------ Écriture ----------------------------- */

    /** PUT /resultats/{id} : saisie par le technicien (T3 quand tout est saisi). */
    @Transactional
    public ResultatDto saisir(Long id, String valeur) {
        Resultat r = charger(id);
        Demande d = r.getLigneDemande().getDemande();
        if (d.getStatut() != StatutDemande.EN_ANALYSE && d.getStatut() != StatutDemande.RESULTATS_SAISIS) {
            throw ErreurMetier.conflit("La demande " + d.getNumero() + " n'est pas en cours d'analyse.");
        }
        r.saisir(valeur.trim(), courant.utilisateur());
        journal.tracer("SAISIE_RESULTAT", "Resultat", id, r.getLigneDemande().getExamen().getCode() + " = " + r.getValeur());

        // T3 : tous les examens de la demande ont une valeur
        if (d.getStatut() == StatutDemande.EN_ANALYSE
                && resultats.deLaDemande(d.getId()).stream().allMatch(x -> x.getValeur() != null)) {
            demandes.changerStatut(d, StatutDemande.RESULTATS_SAISIS);
        }
        return ResultatDto.de(r);
    }

    /** POST /resultats/{id}/validation : biologiste (T4 + compte rendu quand tout est validé). */
    @Transactional
    public ResultatDto valider(Long id) {
        Resultat r = charger(id);
        Demande d = r.getLigneDemande().getDemande();
        if (d.getStatut().estTerminee()) {
            throw ErreurMetier.conflit("La demande " + d.getNumero() + " est déjà validée.");
        }
        if (d.getStatut() != StatutDemande.EN_ANALYSE && d.getStatut() != StatutDemande.RESULTATS_SAISIS) {
            throw ErreurMetier.conflit("La demande " + d.getNumero() + " attend un nouveau prélèvement.");
        }
        Utilisateur biologiste = courant.utilisateur();
        r.valider(biologiste);
        journal.tracer("VALIDATION_RESULTAT", "Resultat", id, r.getLigneDemande().getExamen().getCode());

        // T4 : tous les résultats sont verrouillés
        if (d.getStatut() == StatutDemande.RESULTATS_SAISIS
                && resultats.deLaDemande(d.getId()).stream().allMatch(Resultat::isVerrouille)) {
            demandes.changerStatut(d, StatutDemande.VALIDEE);
            creerCompteRendu(d, biologiste);
        }
        return ResultatDto.de(r);
    }

    /** POST /resultats/{id}/corrections : RG6, une VersionResultat garde l'ancienne valeur. */
    @Transactional
    public ResultatDto corriger(Long id, String valeur, String motif) {
        Resultat r = charger(id);
        String ancienne = r.getValeur();
        r.corriger(valeur.trim(), motif, courant.utilisateur());
        journal.tracer("CORRECTION_RESULTAT", "Resultat", id,
                r.getLigneDemande().getExamen().getCode() + " : " + ancienne + " → " + r.getValeur() + " – motif : " + motif.trim());
        return ResultatDto.de(r);
    }

    /* ------------------------------- Outils ------------------------------ */

    private Resultat charger(Long id) {
        return resultats.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Résultat"));
    }

    /** M8 : le compte rendu est créé une fois, signé par le biologiste qui termine la validation. */
    private void creerCompteRendu(Demande d, Utilisateur signataire) {
        if (comptesRendus.existsByDemandeId(d.getId())) return;
        CompteRendu cr = new CompteRendu();
        cr.setDemande(d);
        cr.setSignataire(signataire);
        cr.setDateGeneration(Dates.maintenant());
        cr.setCheminPdf("/api/demandes/" + d.getId() + "/rapport");
        comptesRendus.save(cr);
        journal.tracer("GENERATION_COMPTE_RENDU", "CompteRendu", cr.getId(), d.getNumero());
    }
}
