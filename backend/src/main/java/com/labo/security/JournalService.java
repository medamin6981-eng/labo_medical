package com.labo.security;

import com.labo.common.Dates;
import com.labo.security.dto.JournalAuditDto;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Journal d'audit : chaque action critique (création, validation, rejet,
 * correction, changement de statut…) y est écrite avec son auteur.
 */
@Service
public class JournalService {

    private final JournalAuditRepository journal;
    private final UtilisateurCourant courant;

    public JournalService(JournalAuditRepository journal, UtilisateurCourant courant) {
        this.journal = journal;
        this.courant = courant;
    }

    /** Trace une action faite par l'utilisateur connecté. */
    @Transactional
    public void tracer(String action, String entite, Long idEntite, String details) {
        tracerPar(courant.optionnel().orElse(null), action, entite, idEntite, details);
    }

    /** Trace une action en précisant l'auteur (ex. à la connexion). */
    @Transactional
    public void tracerPar(Utilisateur auteur, String action, String entite, Long idEntite, String details) {
        JournalAudit j = new JournalAudit();
        j.setUtilisateur(auteur);
        j.setAction(action);
        j.setEntite(entite);
        j.setIdEntite(idEntite);
        j.setDateAction(Dates.maintenant());
        j.setDetails(details != null && details.length() > 500 ? details.substring(0, 500) : details);
        journal.save(j);
    }

    @Transactional(readOnly = true)
    public List<JournalAuditDto> dernieres(int nombre) {
        return journal.dernieres(PageRequest.of(0, nombre)).stream().map(JournalAuditDto::de).toList();
    }
}
