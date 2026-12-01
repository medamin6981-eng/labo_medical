package com.labo.common;

import org.springframework.http.HttpStatus;

/**
 * Erreur « métier » : une règle de gestion n'est pas respectée.
 * Le GestionnaireErreurs la transforme en réponse { "message": "…" }
 * que le front affiche telle quelle.
 */
public class ErreurMetier extends RuntimeException {

    private final HttpStatus statut;

    public ErreurMetier(HttpStatus statut, String message) {
        super(message);
        this.statut = statut;
    }

    public HttpStatus getStatut() {
        return statut;
    }

    /** 404 – ressource absente. Ex. : ErreurMetier.introuvable("Patient") */
    public static ErreurMetier introuvable(String quoi) {
        return new ErreurMetier(HttpStatus.NOT_FOUND, quoi + " introuvable.");
    }

    /** 400 – donnée invalide ou règle de gestion violée. */
    public static ErreurMetier regle(String message) {
        return new ErreurMetier(HttpStatus.BAD_REQUEST, message);
    }

    /** 409 – conflit avec l'état actuel (doublon, créneau complet, transition interdite…). */
    public static ErreurMetier conflit(String message) {
        return new ErreurMetier(HttpStatus.CONFLICT, message);
    }

    /** 403 – l'utilisateur n'a pas le droit d'accéder à cette donnée (RG7…). */
    public static ErreurMetier interdit(String message) {
        return new ErreurMetier(HttpStatus.FORBIDDEN, message);
    }
}
