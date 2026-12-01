package com.labo.demande;

/**
 * M4 – Statut d'une demande. L'ordre de déclaration EST l'ordre imposé (RG4) :
 * CREEE → PRELEVEE → EN_ANALYSE → RESULTATS_SAISIS → VALIDEE → REMISE.
 */
public enum StatutDemande {
    CREEE, PRELEVEE, EN_ANALYSE, RESULTATS_SAISIS, VALIDEE, REMISE;

    /** Étape suivante (null après REMISE). */
    public StatutDemande suivant() {
        StatutDemande[] tous = values();
        return ordinal() + 1 < tous.length ? tous[ordinal() + 1] : null;
    }

    /**
     * Transitions autorisées (diagramme d'états, page 7 du dossier) :
     *  T1 à T5 : passage à l'étape suivante uniquement ;
     *  T6      : EN_ANALYSE → PRELEVEE quand l'échantillon est rejeté (RG10).
     */
    public boolean peutPasserA(StatutDemande nouveau) {
        return nouveau == suivant() || (this == EN_ANALYSE && nouveau == PRELEVEE);
    }

    public boolean estTerminee() {
        return this == VALIDEE || this == REMISE;
    }
}
