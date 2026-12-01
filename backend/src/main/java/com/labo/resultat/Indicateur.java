package com.labo.resultat;

/** M7 – Indicateur calculé à partir des valeurs de référence (RG8). */
public enum Indicateur {
    NORMAL, BAS, ELEVE;

    /**
     * RG8 – Resultat.calculerIndicateur() : compare la valeur aux bornes
     * applicables au patient. Renvoie null si la valeur n'est pas un nombre
     * (ex. « Négatif ») ou si l'examen n'a pas de bornes.
     */
    public static Indicateur calculer(String valeur, Double min, Double max) {
        if (valeur == null || min == null || max == null) {
            return null;
        }
        double v;
        try {
            v = Double.parseDouble(valeur.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
        if (v < min) return BAS;
        if (v > max) return ELEVE;
        return NORMAL;
    }
}
