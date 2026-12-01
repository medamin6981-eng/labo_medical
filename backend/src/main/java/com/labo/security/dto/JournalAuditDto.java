package com.labo.security.dto;

import com.labo.security.JournalAudit;

import java.time.LocalDateTime;

/** JSON « JournalAudit » du front. utilisateurId = 0 pour une action système. */
public record JournalAuditDto(Long id, Long utilisateurId, String utilisateurNom, String action,
                              String entite, Long idEntite, LocalDateTime dateAction, String details) {

    public static JournalAuditDto de(JournalAudit j) {
        var u = j.getUtilisateur();
        return new JournalAuditDto(j.getId(), u == null ? 0L : u.getId(), u == null ? "Système" : u.nomComplet(),
                j.getAction(), j.getEntite(), j.getIdEntite(), j.getDateAction(), j.getDetails());
    }
}
