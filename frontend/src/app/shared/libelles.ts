/**
 * Libellés français et couleurs des badges pour chaque valeur d'énumération.
 * La couleur correspond à une classe CSS globale : badge--bleu, badge--vert…
 * (voir src/styles.scss).
 */
import { Role } from '../core/models/enums';

export type Couleur = 'bleu' | 'vert' | 'orange' | 'rouge' | 'violet' | 'gris' | 'teal';

export const LIBELLES: Record<string, { libelle: string; couleur: Couleur }> = {
  // StatutDemande (RG4)
  CREEE: { libelle: 'Créée', couleur: 'gris' },
  PRELEVEE: { libelle: 'Prélevée', couleur: 'orange' },
  EN_ANALYSE: { libelle: 'En analyse', couleur: 'bleu' },
  RESULTATS_SAISIS: { libelle: 'Résultats saisis', couleur: 'violet' },
  VALIDEE: { libelle: 'Validée', couleur: 'vert' },
  REMISE: { libelle: 'Remise', couleur: 'teal' },
  // StatutEchantillon (RG10)
  PRELEVE: { libelle: 'Prélevé', couleur: 'orange' },
  RECEPTIONNE: { libelle: 'Réceptionné', couleur: 'bleu' },
  CONFORME: { libelle: 'Conforme', couleur: 'vert' },
  REJETE: { libelle: 'Rejeté', couleur: 'rouge' },
  // StatutRdv
  EN_ATTENTE: { libelle: 'En attente', couleur: 'orange' },
  CONFIRME: { libelle: 'Confirmé', couleur: 'vert' },
  REPORTE: { libelle: 'Reporté', couleur: 'violet' },
  ANNULE: { libelle: 'Annulé', couleur: 'rouge' },
  HONORE: { libelle: 'Honoré', couleur: 'teal' },
  // Indicateur (RG8)
  NORMAL: { libelle: 'Normal', couleur: 'vert' },
  BAS: { libelle: 'Bas', couleur: 'bleu' },
  ELEVE: { libelle: 'Élevé', couleur: 'rouge' },
  // LieuRdv
  LABORATOIRE: { libelle: 'Au laboratoire', couleur: 'bleu' },
  DOMICILE: { libelle: 'À domicile', couleur: 'violet' },
  // TypeEchantillon
  SANG: { libelle: 'Sang', couleur: 'rouge' },
  URINE: { libelle: 'Urine', couleur: 'orange' },
  SELLES: { libelle: 'Selles', couleur: 'gris' },
  AUTRE: { libelle: 'Autre', couleur: 'gris' },
  // Actif / inactif (RG12)
  ACTIF: { libelle: 'Actif', couleur: 'vert' },
  INACTIF: { libelle: 'Désactivé', couleur: 'gris' },
};

export const LIBELLES_ROLES: Record<Role, string> = {
  ADMIN: 'Administrateur',
  RECEPTIONNISTE: 'Réceptionniste',
  PRELEVEUR: 'Préleveur',
  TECHNICIEN: 'Technicien',
  BIOLOGISTE: 'Biologiste',
  PATIENT: 'Patient',
};

/** Âge en années à partir d'une date de naissance "aaaa-mm-jj". */
export function calculerAge(dateNaissance: string): number {
  const n = new Date(dateNaissance);
  const a = new Date();
  let ans = a.getFullYear() - n.getFullYear();
  if (a < new Date(a.getFullYear(), n.getMonth(), n.getDate())) ans--;
  return ans;
}

/** Initiales pour les avatars : "ATANGANA Joseph" → "AJ". */
export function initiales(nomComplet: string): string {
  return nomComplet
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((m) => m[0])
    .join('')
    .toUpperCase();
}

/** Date du jour au format "aaaa-mm-jj" (heure locale, pas UTC). */
export function aujourdhui(): string {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}
