package com.labo.echantillon;

import com.labo.common.Dates;
import com.labo.common.ErreurMetier;
import com.labo.common.Numerotation;
import com.labo.demande.Demande;
import com.labo.demande.DemandeService;
import com.labo.demande.StatutDemande;
import com.labo.echantillon.dto.EchantillonDto;
import com.labo.resultat.ResultatService;
import com.labo.security.JournalService;
import com.labo.security.UtilisateurCourant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** M6 – Échantillons : prélèvement, réception, contrôle de conformité (RG3, RG10). */
@Service
public class EchantillonService {

    private final EchantillonRepository echantillons;
    private final DemandeService demandes;
    private final ResultatService resultats;
    private final Numerotation numerotation;
    private final JournalService journal;
    private final UtilisateurCourant courant;

    public EchantillonService(EchantillonRepository echantillons, DemandeService demandes, ResultatService resultats,
                              Numerotation numerotation, JournalService journal, UtilisateurCourant courant) {
        this.echantillons = echantillons;
        this.demandes = demandes;
        this.resultats = resultats;
        this.numerotation = numerotation;
        this.journal = journal;
        this.courant = courant;
    }

    @Transactional(readOnly = true)
    public List<EchantillonDto> lister() {
        return echantillons.tous().stream().map(EchantillonDto::de).toList();
    }

    @Transactional(readOnly = true)
    public List<EchantillonDto> deLaDemande(Long demandeId) {
        demandes.charger(demandeId);
        return echantillons.deLaDemande(demandeId).stream().map(EchantillonDto::de).toList();
    }

    /**
     * T1 – POST /echantillons : le préleveur enregistre le prélèvement.
     * RG3 : identifiant unique ECH-aaaa-nnnnnn + code-barres.
     * Autorisé si la demande est « Créée », ou « Prélevée » sans tube valable
     * (après un rejet, RG10).
     */
    @Transactional
    public EchantillonDto prelever(Long demandeId) {
        Demande d = demandes.charger(demandeId);
        boolean apresRejet = d.getStatut() == StatutDemande.PRELEVEE
                && !echantillons.existsByDemandeIdAndStatutNot(d.getId(), StatutEchantillon.REJETE);
        if (d.getStatut() != StatutDemande.CREEE && !apresRejet) {
            throw ErreurMetier.conflit("La demande " + d.getNumero() + " n'attend pas de prélèvement.");
        }
        Echantillon e = new Echantillon();
        e.setIdentifiant(numerotation.identifiantEchantillon());
        e.genererCodeBarres();
        e.setDemande(d);
        e.setPreleveur(courant.utilisateur());
        e.setDatePrelevement(Dates.maintenant());
        e.setStatut(StatutEchantillon.PRELEVE);
        echantillons.save(e);
        journal.tracer("PRELEVEMENT", "Echantillon", e.getId(), e.getIdentifiant() + " – " + d.getNumero());

        if (d.getStatut() == StatutDemande.CREEE) {
            demandes.changerStatut(d, StatutDemande.PRELEVEE);
        }
        return EchantillonDto.de(e);
    }

    @Transactional
    public EchantillonDto receptionner(Long id) {
        Echantillon e = charger(id);
        e.receptionner();
        journal.tracer("RECEPTION_ECHANTILLON", "Echantillon", id, e.getIdentifiant());
        return EchantillonDto.de(e);
    }

    /** T2 – contrôle conforme : la demande passe « En analyse », les résultats sont préparés. */
    @Transactional
    public EchantillonDto declarerConforme(Long id) {
        Echantillon e = charger(id);
        e.declarerConforme();
        Demande d = e.getDemande();
        if (d.getStatut() == StatutDemande.PRELEVEE) {
            demandes.changerStatut(d, StatutDemande.EN_ANALYSE);
        }
        resultats.preparerResultats(d, e);
        journal.tracer("CONTROLE_CONFORME", "Echantillon", id, e.getIdentifiant());
        return EchantillonDto.de(e);
    }

    /** RG10 / T6 – rejet avec motif : un nouveau prélèvement devient nécessaire. */
    @Transactional
    public EchantillonDto rejeter(Long id, String motif) {
        Echantillon e = charger(id);
        Demande d = e.getDemande();
        if (e.getStatut() == StatutEchantillon.CONFORME && d.getStatut() != StatutDemande.EN_ANALYSE) {
            throw ErreurMetier.conflit("Les résultats de cette demande sont déjà saisis : l'échantillon ne peut plus être rejeté.");
        }
        e.rejeter(motif);
        journal.tracer("REJET_ECHANTILLON", "Echantillon", id, e.getIdentifiant() + " – motif : " + e.getMotifRejet());
        if (d.getStatut() == StatutDemande.EN_ANALYSE) {
            resultats.annulerMesures(d);
            demandes.changerStatut(d, StatutDemande.PRELEVEE); // T6
        }
        return EchantillonDto.de(e);
    }

    private Echantillon charger(Long id) {
        return echantillons.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Échantillon"));
    }
}
