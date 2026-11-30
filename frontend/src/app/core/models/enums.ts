/**
 * ÉNUMÉRATIONS du modèle de données.
 *
 * Elles reprennent EXACTEMENT les « enumeration » des diagrammes de classes
 * (document « Modèles de données et diagrammes de classes »).
 * Côté Spring Boot, elles sont stockées en texte (EnumType.STRING) :
 * le JSON échangé contient donc ces chaînes telles quelles, ex. "EN_ANALYSE".
 */

/** M1 – Rôle d'un utilisateur. */
export type Role =
  | 'ADMIN'
  | 'RECEPTIONNISTE'
  | 'PRELEVEUR'
  | 'TECHNICIEN'
  | 'BIOLOGISTE'
  | 'PATIENT';

/** M2 – Sexe du patient (sert aussi aux valeurs de référence, RG8). */
export type Sexe = 'M' | 'F';

/** M3 – Type d'échantillon nécessaire pour un examen. */
export type TypeEchantillon = 'SANG' | 'URINE' | 'SELLES' | 'AUTRE';

/** M4 – Statut d'une demande. L'ordre est imposé (RG4). */
export type StatutDemande =
  | 'CREEE'
  | 'PRELEVEE'
  | 'EN_ANALYSE'
  | 'RESULTATS_SAISIS'
  | 'VALIDEE'
  | 'REMISE';

/** M5 – Statut d'un rendez-vous. */
export type StatutRdv = 'EN_ATTENTE' | 'CONFIRME' | 'REPORTE' | 'ANNULE' | 'HONORE';

/** M5 – Lieu du rendez-vous (adresse obligatoire si DOMICILE). */
export type LieuRdv = 'LABORATOIRE' | 'DOMICILE';

/** M6 – Statut d'un échantillon (RG10). */
export type StatutEchantillon = 'PRELEVE' | 'RECEPTIONNE' | 'CONFORME' | 'REJETE';

/** M7 – Indicateur calculé à partir des valeurs de référence (RG8). */
export type Indicateur = 'NORMAL' | 'BAS' | 'ELEVE';

/** Ordre officiel des statuts d'une demande (RG4) : utilisé pour la frise. */
export const ORDRE_STATUTS_DEMANDE: StatutDemande[] = [
  'CREEE',
  'PRELEVEE',
  'EN_ANALYSE',
  'RESULTATS_SAISIS',
  'VALIDEE',
  'REMISE',
];
