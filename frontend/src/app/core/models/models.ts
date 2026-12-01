/**
 * MODÈLES (interfaces TypeScript) = forme du JSON échangé avec l'API Spring Boot.
 *
 * ➜ Pour le back-end : chaque interface correspond à une classe du diagramme
 *   de classes, avec les MÊMES noms d'attributs (camelCase). Les DTO Java
 *   doivent produire exactement ces champs pour que le front fonctionne
 *   sans modification.
 *
 * Conventions :
 *  - les dates sont des chaînes ISO 8601 : "2026-11-30" (LocalDate)
 *    ou "2026-11-30T08:15:00" (LocalDateTime) ;
 *  - les montants (BigDecimal) sont des nombres en FCFA ;
 *  - un lien vers une autre entité est donné par son id (ex. patientId),
 *    plus, quand c'est utile à l'affichage, un petit résumé (ex. patientNom).
 */
import {
  Indicateur,
  LieuRdv,
  Role,
  Sexe,
  StatutDemande,
  StatutEchantillon,
  StatutRdv,
  TypeEchantillon,
} from './enums';

/* ============================== M1 – Sécurité ============================== */

/** Table « utilisateur ». Le mot de passe n'est JAMAIS renvoyé au front. */
export interface Utilisateur {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  role: Role;
  actif: boolean;
}

/** Corps de POST /api/auth/login */
export interface LoginRequest {
  email: string;
  motDePasse: string;
}

/** Réponse de POST /api/auth/login : le jeton JWT + l'utilisateur connecté. */
export interface LoginResponse {
  token: string;
  utilisateur: Utilisateur;
}

/** Table « journal_audit » (traçabilité des actions critiques). */
export interface JournalAudit {
  id: number;
  utilisateurId: number;
  utilisateurNom: string;
  action: string; // ex. "VALIDATION_RESULTAT"
  entite: string; // ex. "Resultat"
  idEntite: number;
  dateAction: string;
  details: string;
}

/* ============================== M2 – Patients ============================== */

/** Table « patient ». numeroDossier est généré par le back-end (RG1). */
export interface Patient {
  id: number;
  numeroDossier: string; // ex. "PAT-2026-00012"
  nom: string;
  prenom: string;
  sexe: Sexe;
  dateNaissance: string;
  telephone: string;
  adresse: string;
  actif: boolean; // RG12 : désactivation logique, jamais de suppression
  /** Affiliation en cours (M10), facultative. */
  affiliation?: Affiliation | null;
  /** Email du compte du portail patient (M9), null si le patient n'en a pas. */
  emailPortail?: string | null;
}

/** Corps de POST /api/patients et PUT /api/patients/{id} */
export type PatientRequest = Omit<Patient, 'id' | 'numeroDossier' | 'actif' | 'affiliation' | 'emailPortail'> & {
  conventionId?: number;
  numeroAdherent?: string;
};

/* ======================= M3 – Catalogue des examens ======================== */

export interface FamilleExamen {
  id: number;
  libelle: string;
}

/** Table « valeur_reference » : bornes normales selon sexe et âge (RG8). */
export interface ValeurReference {
  id: number;
  sexe: Sexe;
  ageMin: number;
  ageMax: number;
  valeurMin: number;
  valeurMax: number;
}

/** Table « examen ». */
export interface Examen {
  id: number;
  code: string; // ex. "GLY"
  libelle: string;
  prix: number;
  delaiHeures: number;
  typeEchantillon: TypeEchantillon;
  unite: string; // ex. "g/L"
  actif: boolean;
  familleId: number;
  familleLibelle: string;
  valeursReference: ValeurReference[];
}

/** Table « bilan » + table associative « bilan_examen ». */
export interface Bilan {
  id: number;
  libelle: string;
  prix: number;
  examenIds: number[];
}

/* ========================= M4 – Demandes d'analyses ======================== */

/** Table « ligne_demande » : un examen demandé et le prix appliqué. */
export interface LigneDemande {
  id: number;
  examenId: number;
  examenCode: string;
  examenLibelle: string;
  prixApplique: number;
}

/** Table « demande ». */
export interface Demande {
  id: number;
  numero: string; // ex. "DEM-2026-00031" (affichage)
  patientId: number;
  patientNom: string; // "NOM Prénom" pour l'affichage
  dateCreation: string;
  medecinPrescripteur: string;
  urgence: boolean;
  statut: StatutDemande;
  montantTotal: number;
  partAssurance: number; // calculée par le back-end (RG11)
  partPatient: number;
  lignes: LigneDemande[];
}

/** Corps de POST /api/demandes */
export interface DemandeRequest {
  patientId: number;
  medecinPrescripteur: string;
  urgence: boolean;
  examenIds: number[]; // au moins un examen (RG2)
  /** Rendez-vous à l'origine de la demande : il passe alors « Honoré ». */
  rendezVousId?: number;
}

/* ============================ M5 – Rendez-vous ============================= */

/** Table « creneau ». */
export interface Creneau {
  id: number;
  date: string;
  heureDebut: string; // "08:00"
  heureFin: string;
  capacite: number;
  nbReservations: number; // calculé par le back-end : sert à estComplet() (RG9)
}

/** Table « rendez_vous ». */
export interface RendezVous {
  id: number;
  creneauId: number;
  date: string;
  heureDebut: string;
  heureFin: string;
  patientId: number;
  patientNom: string;
  dateReservation: string;
  statut: StatutRdv;
  lieu: LieuRdv;
  adresseDomicile?: string; // obligatoire si lieu = DOMICILE
  motif: string;
}

/** Corps de POST /api/creneaux/generation (administrateur). */
export interface GenerationCreneauxRequest {
  dateDebut: string;
  dateFin: string;
  plages: { heureDebut: string; heureFin: string }[];
  capacite: number;
  joursFermes?: string[]; // ex. ["SUNDAY"]
}

/** Corps de POST /api/rendez-vous */
export interface RendezVousRequest {
  creneauId: number;
  patientId: number;
  lieu: LieuRdv;
  adresseDomicile?: string;
  motif: string;
}

/* ============================ M6 – Échantillons ============================ */

/** Table « echantillon ». identifiant est unique et non modifiable (RG3). */
export interface Echantillon {
  id: number;
  identifiant: string; // ex. "ECH-2026-000123"
  codeBarres: string; // valeur encodée en Code 128
  demandeId: number;
  demandeNumero: string;
  patientNom: string;
  typeEchantillon: TypeEchantillon;
  datePrelevement: string;
  preleveurNom: string;
  conforme: boolean | null; // null tant que non contrôlé
  motifRejet?: string;
  statut: StatutEchantillon;
}

/* ======================= M7 – Résultats et validation ====================== */

/** Table « version_resultat » : historique des corrections (RG6). */
export interface VersionResultat {
  id: number;
  ancienneValeur: string;
  auteurNom: string;
  dateModif: string;
  motif: string;
}

/** Table « resultat ». */
export interface Resultat {
  id: number;
  ligneDemandeId: number;
  demandeId: number;
  demandeNumero: string;
  patientNom: string;
  examenCode: string;
  examenLibelle: string;
  unite: string;
  valeurMin: number | null; // borne de référence applicable au patient (RG8)
  valeurMax: number | null;
  valeur: string | null; // null tant que non saisi
  indicateur: Indicateur | null; // calculé par le back-end
  verrouille: boolean; // true après validation (RG6)
  technicienNom?: string;
  biologisteNom?: string;
  dateSaisie?: string;
  dateValidation?: string;
  versions: VersionResultat[];
}

/* =========================== M8 – Compte rendu ============================= */

/** Table « compte_rendu ». Le PDF est généré par le back-end (OpenPDF). */
export interface CompteRendu {
  id: number;
  demandeId: number;
  dateGeneration: string;
  signataireNom: string;
  cheminPDF: string;
}

/* ===================== M10 – Assurances et conventions ===================== */

export interface Assurance {
  id: number;
  nom: string;
  contact: string;
  conventions: Convention[];
}

/** tauxCouverture est un pourcentage : 0.8 = 80 % (RG11). */
export interface Convention {
  id: number;
  assuranceId: number;
  libelle: string;
  tauxCouverture: number;
  plafond: number;
}

/** Table « affiliation » : lien patient ↔ convention. */
export interface Affiliation {
  id: number;
  conventionId: number;
  assuranceNom: string;
  conventionLibelle: string;
  tauxCouverture: number;
  numeroAdherent: string;
  dateDebut: string;
  dateFin: string;
}

/* ============================ Tableau de bord ============================== */

/** Réponse de GET /api/tableau-de-bord (chiffres du jour). */
export interface StatistiquesJour {
  patientsDuJour: number;
  demandesEnCours: number;
  echantillonsATraiter: number;
  resultatsAValider: number;
  rendezVousDuJour: number;
  recetteDuJour: number;
}
