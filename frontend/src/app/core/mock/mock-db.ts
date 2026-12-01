/**
 * BASE DE DONNÉES FICTIVE (en mémoire)
 *
 * Sert UNIQUEMENT tant que l'API Spring Boot n'est pas prête
 * (API_CONFIG.utiliserDonneesFictives = true).
 *
 * ➜ Pour le back-end : les fonctions ci-dessous imitent ce que l'API doit
 *   faire, règles de gestion comprises (RG1 à RG12). Elles peuvent servir de
 *   « cahier des charges » lisible pour les services Java.
 *
 * Comptes de démonstration (mot de passe : demo1234) :
 *   admin@labo.cm, reception@labo.cm, preleveur@labo.cm,
 *   technicien@labo.cm, biologiste@labo.cm, patient@labo.cm
 */
import {
  Indicateur,
  LieuRdv,
  Role,
  StatutDemande,
  ORDRE_STATUTS_DEMANDE,
} from '../models/enums';
import {
  Assurance,
  CompteRendu,
  Creneau,
  Demande,
  DemandeRequest,
  Echantillon,
  Examen,
  FamilleExamen,
  Bilan,
  JournalAudit,
  LoginResponse,
  Patient,
  PatientRequest,
  RendezVous,
  RendezVousRequest,
  Resultat,
  StatistiquesJour,
  Utilisateur,
  Convention,
  GenerationCreneauxRequest,
} from '../models/models';

/* ------------------------------------------------------------------------- */
/* Outils de dates : les données sont générées autour de la date du jour.    */
/* ------------------------------------------------------------------------- */
const pad = (n: number) => String(n).padStart(2, '0');
function isoDate(d: Date): string {
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}
/** Date (aaaa-mm-jj) décalée de « decalage » jours par rapport à aujourd'hui. */
function jour(decalage = 0): string {
  const d = new Date();
  d.setDate(d.getDate() + decalage);
  return isoDate(d);
}
/** Date-heure ISO décalée de « decalage » jours, à l'heure donnée. */
function moment(decalage = 0, heure = '08:00'): string {
  return `${jour(decalage)}T${heure}:00`;
}
function maintenant(): string {
  const d = new Date();
  return `${isoDate(d)}T${pad(d.getHours())}:${pad(d.getMinutes())}:00`;
}
function age(dateNaissance: string): number {
  const n = new Date(dateNaissance);
  const a = new Date();
  let ans = a.getFullYear() - n.getFullYear();
  if (a < new Date(a.getFullYear(), n.getMonth(), n.getDate())) ans--;
  return ans;
}
/** Erreur « métier » : même forme que les erreurs renvoyées par l'API. */
function erreur(message: string): never {
  throw { error: { message } };
}

/* ------------------------------------------------------------------------- */
/* Données de départ                                                         */
/* ------------------------------------------------------------------------- */
const MOT_DE_PASSE_DEMO = 'demo1234';

const utilisateurs: Utilisateur[] = [
  { id: 1, nom: 'MBARGA', prenom: 'Paul', email: 'admin@labo.cm', role: 'ADMIN', actif: true },
  { id: 2, nom: 'NGO BATA', prenom: 'Esther', email: 'reception@labo.cm', role: 'RECEPTIONNISTE', actif: true },
  { id: 3, nom: 'FOTSO', prenom: 'Didier', email: 'preleveur@labo.cm', role: 'PRELEVEUR', actif: true },
  { id: 4, nom: 'EKANI', prenom: 'Sandrine', email: 'technicien@labo.cm', role: 'TECHNICIEN', actif: true },
  { id: 5, nom: 'TCHOUA', prenom: 'Martin', email: 'biologiste@labo.cm', role: 'BIOLOGISTE', actif: true },
  { id: 6, nom: 'ATANGANA', prenom: 'Joseph', email: 'patient@labo.cm', role: 'PATIENT', actif: true },
];
/** Compte portail ↔ dossier patient (patient.utilisateur_id dans le MLD). */
const compteVersPatient: Record<number, number> = { 6: 1 };
/** Mots de passe des comptes créés pendant la session (sinon : demo1234). */
const motsDePasse: Record<string, string> = {};

const assurances: Assurance[] = [
  {
    id: 1, nom: 'SantéPlus Assurances', contact: '+237 233 42 10 10',
    conventions: [
      { id: 1, assuranceId: 1, libelle: 'Formule Standard', tauxCouverture: 0.8, plafond: 50000 },
      { id: 2, assuranceId: 1, libelle: 'Formule Essentiel', tauxCouverture: 0.6, plafond: 25000 },
    ],
  },
  {
    id: 2, nom: 'Mutuelle des Enseignants', contact: '+237 699 12 34 56',
    conventions: [{ id: 3, assuranceId: 2, libelle: 'Convention MESC', tauxCouverture: 0.7, plafond: 30000 }],
  },
  {
    id: 3, nom: 'Prévoyance Littoral', contact: '+237 677 88 99 00',
    conventions: [{ id: 4, assuranceId: 3, libelle: 'Contrat Entreprise', tauxCouverture: 0.9, plafond: 100000 }],
  },
];

function trouverConvention(id: number): { assurance: Assurance; convention: Convention } {
  for (const a of assurances) {
    const c = a.conventions.find((x) => x.id === id);
    if (c) return { assurance: a, convention: c };
  }
  return erreur('Convention introuvable.');
}

let idAffiliation = 10;
function affiliation(conventionId: number, numeroAdherent: string) {
  const { assurance, convention } = trouverConvention(conventionId);
  return {
    id: ++idAffiliation,
    conventionId,
    assuranceNom: assurance.nom,
    conventionLibelle: convention.libelle,
    tauxCouverture: convention.tauxCouverture,
    numeroAdherent,
    dateDebut: '2026-01-01',
    dateFin: '2026-12-31',
  };
}

const patients: Patient[] = [
  { id: 1, numeroDossier: 'PAT-2026-00001', nom: 'ATANGANA', prenom: 'Joseph', sexe: 'M', dateNaissance: '1981-04-12', telephone: '+237 690 11 22 33', adresse: 'Bonamoussadi, Douala', actif: true, affiliation: affiliation(1, 'SP-458712'), emailPortail: 'patient@labo.cm' },
  { id: 2, numeroDossier: 'PAT-2026-00002', nom: 'NJOYA', prenom: 'Aïcha', sexe: 'F', dateNaissance: '1994-09-03', telephone: '+237 677 45 12 90', adresse: 'Akwa, Douala', actif: true },
  { id: 3, numeroDossier: 'PAT-2026-00003', nom: 'KAMGA', prenom: 'Bertrand', sexe: 'M', dateNaissance: '1968-01-25', telephone: '+237 699 87 65 43', adresse: 'Logbessou, Douala', actif: true, affiliation: affiliation(4, 'PL-00981') },
  { id: 4, numeroDossier: 'PAT-2026-00004', nom: 'MANGA', prenom: 'Christelle', sexe: 'F', dateNaissance: '2001-06-18', telephone: '+237 655 32 14 78', adresse: 'Makepe, Douala', actif: true, affiliation: affiliation(3, 'MESC-2231') },
  { id: 5, numeroDossier: 'PAT-2026-00005', nom: 'ESSOMBA', prenom: 'Luc', sexe: 'M', dateNaissance: '1956-11-30', telephone: '+237 670 00 45 12', adresse: 'Bonapriso, Douala', actif: true },
  { id: 6, numeroDossier: 'PAT-2026-00006', nom: 'TCHAMBA', prenom: 'Mireille', sexe: 'F', dateNaissance: '1989-02-07', telephone: '+237 691 77 88 21', adresse: 'Ndokoti, Douala', actif: true, affiliation: affiliation(2, 'SP-112093') },
  { id: 7, numeroDossier: 'PAT-2026-00007', nom: 'BELLO', prenom: 'Ibrahim', sexe: 'M', dateNaissance: '1975-08-14', telephone: '+237 678 21 09 54', adresse: 'Deïdo, Douala', actif: true },
  { id: 8, numeroDossier: 'PAT-2026-00008', nom: 'NDOUMBE', prenom: 'Sylvie', sexe: 'F', dateNaissance: '1999-12-02', telephone: '+237 652 66 10 03', adresse: 'Bali, Douala', actif: false },
];

const familles: FamilleExamen[] = [
  { id: 1, libelle: 'Hématologie' },
  { id: 2, libelle: 'Biochimie' },
  { id: 3, libelle: 'Sérologie' },
  { id: 4, libelle: 'Parasitologie' },
  { id: 5, libelle: 'Bactériologie' },
];
const libFamille = (id: number) => familles.find((f) => f.id === id)?.libelle ?? '';

let idVR = 100;
const vr = (sexe: 'M' | 'F', valeurMin: number, valeurMax: number, ageMin = 18, ageMax = 120) => ({
  id: ++idVR, sexe, ageMin, ageMax, valeurMin, valeurMax,
});

const examens: Examen[] = [
  { id: 1, code: 'HB', libelle: 'Hémoglobine', prix: 3000, delaiHeures: 4, typeEchantillon: 'SANG', unite: 'g/dL', actif: true, familleId: 1, familleLibelle: '', valeursReference: [vr('M', 13, 17), vr('F', 12, 16)] },
  { id: 2, code: 'GB', libelle: 'Globules blancs', prix: 3000, delaiHeures: 4, typeEchantillon: 'SANG', unite: '10³/µL', actif: true, familleId: 1, familleLibelle: '', valeursReference: [vr('M', 4, 10), vr('F', 4, 10)] },
  { id: 3, code: 'GLY', libelle: 'Glycémie à jeun', prix: 2000, delaiHeures: 2, typeEchantillon: 'SANG', unite: 'g/L', actif: true, familleId: 2, familleLibelle: '', valeursReference: [vr('M', 0.7, 1.1), vr('F', 0.7, 1.1)] },
  { id: 4, code: 'CREA', libelle: 'Créatinine', prix: 4000, delaiHeures: 6, typeEchantillon: 'SANG', unite: 'mg/L', actif: true, familleId: 2, familleLibelle: '', valeursReference: [vr('M', 7, 13), vr('F', 5, 11)] },
  { id: 5, code: 'CHOL', libelle: 'Cholestérol total', prix: 5000, delaiHeures: 6, typeEchantillon: 'SANG', unite: 'g/L', actif: true, familleId: 2, familleLibelle: '', valeursReference: [vr('M', 1.5, 2.0), vr('F', 1.5, 2.0)] },
  { id: 6, code: 'ALAT', libelle: 'Transaminases ALAT', prix: 4500, delaiHeures: 6, typeEchantillon: 'SANG', unite: 'UI/L', actif: true, familleId: 2, familleLibelle: '', valeursReference: [vr('M', 7, 40), vr('F', 7, 35)] },
  { id: 7, code: 'GE', libelle: 'Goutte épaisse (paludisme)', prix: 2500, delaiHeures: 2, typeEchantillon: 'SANG', unite: 'parasites/µL', actif: true, familleId: 4, familleLibelle: '', valeursReference: [vr('M', 0, 0, 0), vr('F', 0, 0, 0)] },
  { id: 8, code: 'CRP', libelle: 'Protéine C réactive', prix: 6000, delaiHeures: 4, typeEchantillon: 'SANG', unite: 'mg/L', actif: true, familleId: 3, familleLibelle: '', valeursReference: [vr('M', 0, 6, 0), vr('F', 0, 6, 0)] },
  { id: 9, code: 'ECBU', libelle: 'Examen cytobactériologique des urines', prix: 8000, delaiHeures: 48, typeEchantillon: 'URINE', unite: 'leucocytes/mL', actif: true, familleId: 5, familleLibelle: '', valeursReference: [vr('M', 0, 10000, 0), vr('F', 0, 10000, 0)] },
  { id: 10, code: 'KAOP', libelle: 'Examen parasitologique des selles', prix: 3500, delaiHeures: 24, typeEchantillon: 'SELLES', unite: '', actif: false, familleId: 4, familleLibelle: '', valeursReference: [] },
];
examens.forEach((e) => (e.familleLibelle = libFamille(e.familleId)));

const bilans: Bilan[] = [
  { id: 1, libelle: 'Bilan lipidique', prix: 9000, examenIds: [5, 3] },
  { id: 2, libelle: 'Bilan rénal', prix: 7000, examenIds: [4, 3] },
  { id: 3, libelle: 'Bilan de fièvre', prix: 10000, examenIds: [1, 2, 7, 8] },
];

/* ---------------------------- Demandes & suite ---------------------------- */
const demandes: Demande[] = [];
const echantillons: Echantillon[] = [];
const resultats: Resultat[] = [];
const comptesRendus: CompteRendu[] = [];
const journal: JournalAudit[] = [];
let idDemande = 0, idLigne = 0, idEch = 0, idRes = 0, idCR = 0, idJournal = 0, seqEch = 120;

/** Utilisateur connecté (renseigné par AuthService) : sert à la traçabilité. */
let courant: Utilisateur | null = null;
const nomUtil = (u: Utilisateur | null) => (u ? `${u.prenom} ${u.nom}` : 'Système');

function tracer(action: string, entite: string, idEntite: number, details: string) {
  journal.unshift({
    id: ++idJournal,
    utilisateurId: courant?.id ?? 0,
    utilisateurNom: nomUtil(courant),
    action, entite, idEntite, dateAction: maintenant(), details,
  });
}

/** RG8 : bornes de référence selon le sexe et l'âge du patient. */
function bornes(examen: Examen, patient: Patient) {
  const a = age(patient.dateNaissance);
  return (
    examen.valeursReference.find((v) => v.sexe === patient.sexe && a >= v.ageMin && a <= v.ageMax) ??
    examen.valeursReference.find((v) => v.sexe === patient.sexe) ??
    null
  );
}
/** RG8 : Resultat.calculerIndicateur() */
function calculerIndicateur(valeur: string, min: number | null, max: number | null): Indicateur | null {
  const v = Number(String(valeur).replace(',', '.'));
  if (Number.isNaN(v) || min === null || max === null) return null;
  if (v < min) return 'BAS';
  if (v > max) return 'ELEVE';
  return 'NORMAL';
}

/** RG11 : Demande.calculerParts() */
function calculerParts(montant: number, patient: Patient) {
  if (!patient.affiliation) return { partAssurance: 0, partPatient: montant };
  const { convention } = trouverConvention(patient.affiliation.conventionId);
  const partAssurance = Math.min(Math.round(montant * convention.tauxCouverture), convention.plafond);
  return { partAssurance, partPatient: montant - partAssurance };
}

function creerDemandeInterne(req: DemandeRequest, dateCreation: string): Demande {
  const patient = patients.find((p) => p.id === req.patientId) ?? erreur('Patient introuvable.');
  if (!patient.actif) erreur('Ce patient est désactivé.');
  if (!req.examenIds.length) erreur('Une demande doit contenir au moins un examen (RG2).');
  const lignes = req.examenIds.map((eid) => {
    const ex = examens.find((e) => e.id === eid) ?? erreur('Examen introuvable.');
    return { id: ++idLigne, examenId: ex.id, examenCode: ex.code, examenLibelle: ex.libelle, prixApplique: ex.prix };
  });
  const montantTotal = lignes.reduce((s, l) => s + l.prixApplique, 0);
  const d: Demande = {
    id: ++idDemande,
    numero: `DEM-2026-${pad(idDemande + 30).padStart(5, '0')}`,
    patientId: patient.id,
    patientNom: `${patient.nom} ${patient.prenom}`,
    dateCreation,
    medecinPrescripteur: req.medecinPrescripteur,
    urgence: req.urgence,
    statut: 'CREEE',
    montantTotal,
    ...calculerParts(montantTotal, patient),
    lignes,
  };
  demandes.unshift(d);
  return d;
}

function creerEchantillonInterne(demande: Demande, date: string): Echantillon {
  const ex = examens.find((e) => e.id === demande.lignes[0].examenId)!;
  const identifiant = `ECH-2026-${String(++seqEch).padStart(6, '0')}`; // RG3
  const e: Echantillon = {
    id: ++idEch, identifiant, codeBarres: identifiant,
    demandeId: demande.id, demandeNumero: demande.numero, patientNom: demande.patientNom,
    typeEchantillon: ex.typeEchantillon, datePrelevement: date,
    preleveurNom: 'Didier FOTSO', conforme: null, statut: 'PRELEVE',
  };
  echantillons.unshift(e);
  return e;
}

function creerResultatsInterne(demande: Demande) {
  const patient = patients.find((p) => p.id === demande.patientId)!;
  for (const l of demande.lignes) {
    if (resultats.some((r) => r.ligneDemandeId === l.id)) continue;
    const ex = examens.find((e) => e.id === l.examenId)!;
    const b = bornes(ex, patient);
    resultats.push({
      id: ++idRes, ligneDemandeId: l.id, demandeId: demande.id, demandeNumero: demande.numero,
      patientNom: demande.patientNom, examenCode: ex.code, examenLibelle: ex.libelle, unite: ex.unite,
      valeurMin: b?.valeurMin ?? null, valeurMax: b?.valeurMax ?? null,
      valeur: null, indicateur: null, verrouille: false, versions: [],
    });
  }
}

/** Jeu de démonstration : une demande à chaque étape du cycle de vie. */
function amorcer() {
  const scenario: { req: DemandeRequest; jourDecal: number; heure: string; jusqua: StatutDemande; valeurs?: string[] }[] = [
    { req: { patientId: 5, medecinPrescripteur: 'Dr NANA (Hôpital Laquintinie)', urgence: false, examenIds: [3, 5] }, jourDecal: -6, heure: '08:10', jusqua: 'REMISE', valeurs: ['1.32', '2.4'] },
    { req: { patientId: 1, medecinPrescripteur: 'Dr EBOGO', urgence: false, examenIds: [1, 2, 7] }, jourDecal: -3, heure: '09:00', jusqua: 'VALIDEE', valeurs: ['14.2', '11.8', '0'] },
    { req: { patientId: 3, medecinPrescripteur: 'Dr NANA (Hôpital Laquintinie)', urgence: true, examenIds: [4, 6] }, jourDecal: -1, heure: '10:20', jusqua: 'RESULTATS_SAISIS', valeurs: ['15.6', '28'] },
    { req: { patientId: 2, medecinPrescripteur: 'Dr MOUKOKO', urgence: false, examenIds: [1, 8] }, jourDecal: 0, heure: '07:45', jusqua: 'EN_ANALYSE', valeurs: ['10.9'] },
    { req: { patientId: 6, medecinPrescripteur: 'Dr EBOGO', urgence: false, examenIds: [9] }, jourDecal: 0, heure: '08:30', jusqua: 'PRELEVEE' },
    { req: { patientId: 4, medecinPrescripteur: 'Dr ABENA', urgence: true, examenIds: [3, 7, 8] }, jourDecal: 0, heure: '09:05', jusqua: 'CREEE' },
    { req: { patientId: 7, medecinPrescripteur: 'Dr MOUKOKO', urgence: false, examenIds: [5, 3, 4] }, jourDecal: 0, heure: '09:40', jusqua: 'CREEE' },
  ];
  for (const s of scenario) {
    const d = creerDemandeInterne(s.req, moment(s.jourDecal, s.heure));
    const cible = ORDRE_STATUTS_DEMANDE.indexOf(s.jusqua);
    if (cible >= 1) {
      creerEchantillonInterne(d, moment(s.jourDecal, '10:00'));
      d.statut = 'PRELEVEE';
    }
    if (cible >= 2) {
      const e = echantillons.find((x) => x.demandeId === d.id)!;
      e.statut = 'CONFORME'; e.conforme = true;
      d.statut = 'EN_ANALYSE';
      creerResultatsInterne(d);
      resultats.filter((r) => r.demandeId === d.id).forEach((r, i) => {
        const v = s.valeurs?.[i];
        if (v !== undefined) {
          r.valeur = v; r.indicateur = calculerIndicateur(v, r.valeurMin, r.valeurMax);
          r.technicienNom = 'Sandrine EKANI'; r.dateSaisie = moment(s.jourDecal, '13:00');
        }
      });
    }
    if (cible >= 3) d.statut = 'RESULTATS_SAISIS';
    if (cible >= 4) {
      resultats.filter((r) => r.demandeId === d.id).forEach((r) => {
        r.verrouille = true; r.biologisteNom = 'Martin TCHOUA'; r.dateValidation = moment(s.jourDecal, '16:00');
      });
      d.statut = 'VALIDEE';
      comptesRendus.push({ id: ++idCR, demandeId: d.id, dateGeneration: moment(s.jourDecal, '16:05'), signataireNom: 'Dr Martin TCHOUA', cheminPDF: `/rapports/${d.numero}.pdf` });
    }
    if (cible >= 5) d.statut = 'REMISE';
  }
  // Un échantillon rejeté pour illustrer RG10
  const dPrelevee = demandes.find((d) => d.statut === 'PRELEVEE')!;
  const rej = creerEchantillonInterne(dPrelevee, moment(0, '08:35'));
  const premier = echantillons.find((e) => e.demandeId === dPrelevee.id && e.id !== rej.id)!;
  premier.statut = 'REJETE'; premier.conforme = false; premier.motifRejet = 'Flacon non stérile';
  tracer('REJET_ECHANTILLON', 'Echantillon', premier.id, `Motif : ${premier.motifRejet}`);
}
amorcer();

/* ------------------------------- Rendez-vous ------------------------------ */
const creneaux: Creneau[] = [];
const rendezVous: RendezVous[] = [];
let idCreneau = 0, idRdv = 0;
(function amorcerCreneaux() {
  const lundi = new Date();
  lundi.setDate(lundi.getDate() - ((lundi.getDay() + 6) % 7));
  const plages = [['07:30', '08:30'], ['08:30', '09:30'], ['09:30', '10:30'], ['10:30', '11:30'], ['14:00', '15:00']];
  for (let j = 0; j < 12; j++) {
    const d = new Date(lundi);
    d.setDate(lundi.getDate() + j);
    if (d.getDay() === 0) continue; // fermé le dimanche
    for (const [debut, fin] of plages) {
      creneaux.push({ id: ++idCreneau, date: isoDate(d), heureDebut: debut, heureFin: fin, capacite: 3, nbReservations: 0 });
    }
  }
  const exemples: [number, number, LieuRdv, string, string?][] = [
    [1, 1, 'LABORATOIRE', 'Bilan de contrôle'],
    [2, 7, 'LABORATOIRE', 'Glycémie à jeun'],
    [3, 4, 'DOMICILE', 'Prélèvement à domicile', 'Logbessou, Douala'],
    [8, 2, 'LABORATOIRE', 'Bilan de fièvre'],
    [12, 5, 'LABORATOIRE', 'Bilan lipidique'],
    [13, 6, 'DOMICILE', 'Prélèvement à domicile', 'Ndokoti, Douala'],
    [17, 3, 'LABORATOIRE', 'Contrôle créatinine'],
    [22, 1, 'LABORATOIRE', 'Résultats + nouveau bilan'],
  ];
  for (const [cid, pid, lieu, motif, adresse] of exemples) {
    const c = creneaux[cid - 1];
    const p = patients.find((x) => x.id === pid)!;
    c.nbReservations++;
    rendezVous.push({
      id: ++idRdv, creneauId: c.id, date: c.date, heureDebut: c.heureDebut, heureFin: c.heureFin,
      patientId: p.id, patientNom: `${p.nom} ${p.prenom}`, dateReservation: moment(-7, '10:00'),
      statut: idRdv % 3 === 0 ? 'EN_ATTENTE' : 'CONFIRME', lieu, adresseDomicile: adresse, motif,
    });
  }
})();

/* Quelques lignes d'historique pour que le journal d'audit ne soit pas vide. */
(function amorcerJournal() {
  const exemples: [number, string, string, number, string][] = [
    [2, 'CREATION_PATIENT', 'Patient', 7, 'PAT-2026-00007'],
    [2, 'CREATION_DEMANDE', 'Demande', 7, 'DEM-2026-00037 – 3 examen(s)'],
    [3, 'PRELEVEMENT', 'Echantillon', 6, 'ECH-2026-000126'],
    [4, 'SAISIE_RESULTAT', 'Resultat', 7, 'CREA = 15.6'],
    [5, 'VALIDATION_RESULTAT', 'Resultat', 3, 'HB'],
    [1, 'CREATION_EXAMEN', 'Examen', 9, 'ECBU'],
  ];
  for (const [uid, action, entite, idEntite, details] of exemples) {
    courant = utilisateurs.find((u) => u.id === uid) ?? null;
    tracer(action, entite, idEntite, details);
  }
  courant = null;
})();

/* ========================================================================= */
/* API FICTIVE : une fonction par route REST (mêmes noms que les services).  */
/* ========================================================================= */
export const mockDb = {
  /* ------------------------------- M1 ---------------------------------- */
  definirUtilisateurCourant(u: Utilisateur | null) {
    courant = u;
  },

  /** POST /api/auth/login */
  login(email: string, motDePasse: string): LoginResponse {
    const u = utilisateurs.find((x) => x.email.toLowerCase() === email.trim().toLowerCase());
    if (!u || motDePasse !== (motsDePasse[u.email] ?? MOT_DE_PASSE_DEMO)) erreur('Email ou mot de passe incorrect.');
    if (!u.actif) erreur('Ce compte est désactivé.');
    courant = u;
    tracer('CONNEXION', 'Utilisateur', u.id, 'Ouverture de session');
    return { token: `jeton-fictif-${u.role.toLowerCase()}`, utilisateur: u };
  },

  utilisateurs: () => utilisateurs,

  creerUtilisateur(u: Omit<Utilisateur, 'id' | 'actif'> & { motDePasse?: string }): Utilisateur {
    if (utilisateurs.some((x) => x.email === u.email)) erreur('Cet email est déjà utilisé.');
    // Le mot de passe n'est jamais renvoyé : on ne garde que les champs publics.
    if (u.role === 'PATIENT') erreur('Un compte patient se crée depuis la fiche du patient (bouton « Compte portail »).');
    const nouveau: Utilisateur = { id: utilisateurs.length + 1, nom: u.nom, prenom: u.prenom, email: u.email, role: u.role, actif: true };
    utilisateurs.push(nouveau);
    if (u.motDePasse) motsDePasse[u.email] = u.motDePasse;
    tracer('CREATION_COMPTE', 'Utilisateur', nouveau.id, `${u.email} (${u.role})`);
    return nouveau;
  },

  /** RG12 : on désactive / réactive, on ne supprime jamais. */
  basculerUtilisateur(id: number): Utilisateur {
    const u = utilisateurs.find((x) => x.id === id) ?? erreur('Utilisateur introuvable.');
    u.actif = !u.actif;
    tracer(u.actif ? 'REACTIVATION_COMPTE' : 'DESACTIVATION_COMPTE', 'Utilisateur', id, u.email);
    return u;
  },

  journal: () => journal,

  /* ------------------------------- M2 ---------------------------------- */
  patients(recherche = ''): Patient[] {
    const q = recherche.trim().toLowerCase();
    return patients.filter((p) =>
      !q || `${p.nom} ${p.prenom} ${p.numeroDossier} ${p.telephone}`.toLowerCase().includes(q),
    );
  },

  patient: (id: number) => patients.find((p) => p.id === id) ?? erreur('Patient introuvable.'),

  /** RG1 : le numéro de dossier est généré ici, jamais saisi. */
  creerPatient(req: PatientRequest): Patient {
    const id = patients.length + 1;
    const p: Patient = {
      id, numeroDossier: `PAT-2026-${String(id).padStart(5, '0')}`,
      nom: req.nom.toUpperCase(), prenom: req.prenom, sexe: req.sexe, dateNaissance: req.dateNaissance,
      telephone: req.telephone, adresse: req.adresse, actif: true,
      affiliation: req.conventionId ? affiliation(req.conventionId, req.numeroAdherent ?? '') : undefined,
    };
    patients.push(p);
    tracer('CREATION_PATIENT', 'Patient', id, p.numeroDossier);
    return p;
  },

  modifierPatient(id: number, req: PatientRequest): Patient {
    const p = mockDb.patient(id);
    Object.assign(p, {
      nom: req.nom.toUpperCase(), prenom: req.prenom, sexe: req.sexe, dateNaissance: req.dateNaissance,
      telephone: req.telephone, adresse: req.adresse,
      affiliation: req.conventionId ? affiliation(req.conventionId, req.numeroAdherent ?? '') : undefined,
    });
    tracer('MODIFICATION_PATIENT', 'Patient', id, p.numeroDossier);
    return p;
  },

  basculerPatient(id: number): Patient {
    const p = mockDb.patient(id);
    p.actif = !p.actif;
    tracer(p.actif ? 'REACTIVATION_PATIENT' : 'DESACTIVATION_PATIENT', 'Patient', id, p.numeroDossier);
    return p;
  },

  /** POST /api/patients/{id}/compte : ouvre le compte du portail (M9). */
  creerComptePortail(id: number, email: string, motDePasse: string): Patient {
    const p = mockDb.patient(id);
    if (p.emailPortail) erreur(`Ce patient a déjà un compte portail (${p.emailPortail}).`);
    if (!email.trim() || motDePasse.length < 8) erreur('Email et mot de passe (8 caractères minimum) obligatoires.');
    if (utilisateurs.some((x) => x.email.toLowerCase() === email.trim().toLowerCase())) erreur('Cet email est déjà utilisé.');
    const u: Utilisateur = { id: utilisateurs.length + 1, nom: p.nom, prenom: p.prenom, email: email.trim().toLowerCase(), role: 'PATIENT', actif: true };
    utilisateurs.push(u);
    motsDePasse[u.email] = motDePasse;
    compteVersPatient[u.id] = p.id;
    p.emailPortail = u.email;
    tracer('CREATION_COMPTE_PORTAIL', 'Patient', id, `${p.numeroDossier} → ${u.email}`);
    return p;
  },

  demandesDuPatient: (id: number) => demandes.filter((d) => d.patientId === id),
  rendezVousDuPatient: (id: number) => rendezVous.filter((r) => r.patientId === id),

  /* ------------------------------- M3 ---------------------------------- */
  familles: () => familles,
  examens: () => examens,
  bilans: () => bilans,

  creerExamen(e: Omit<Examen, 'id' | 'familleLibelle' | 'actif'>): Examen {
    if (examens.some((x) => x.code === e.code)) erreur('Ce code examen existe déjà.');
    const nouveau: Examen = { ...e, id: examens.length + 1, actif: true, familleLibelle: libFamille(e.familleId) };
    examens.push(nouveau);
    tracer('CREATION_EXAMEN', 'Examen', nouveau.id, nouveau.code);
    return nouveau;
  },

  basculerExamen(id: number): Examen {
    const e = examens.find((x) => x.id === id) ?? erreur('Examen introuvable.');
    e.actif = !e.actif;
    return e;
  },

  /* ------------------------------- M4 ---------------------------------- */
  demandes: () => demandes,
  demande: (id: number) => demandes.find((d) => d.id === id) ?? erreur('Demande introuvable.'),

  creerDemande(req: DemandeRequest): Demande {
    const rdv = req.rendezVousId ? rendezVous.find((r) => r.id === req.rendezVousId) : undefined;
    if (req.rendezVousId) {
      if (!rdv) erreur('Rendez-vous introuvable.');
      if (rdv.patientId !== req.patientId) erreur('Ce rendez-vous concerne un autre patient.');
      if (rdv.statut === 'ANNULE' || rdv.statut === 'HONORE') erreur('Ce rendez-vous est déjà annulé ou honoré.');
    }
    const d = creerDemandeInterne(req, maintenant());
    if (rdv) rdv.statut = 'HONORE';
    tracer('CREATION_DEMANDE', 'Demande', d.id, `${d.numero} – ${d.lignes.length} examen(s)`);
    return d;
  },

  /** RG4 : DemandeService.changerStatut() – seule l'étape suivante est permise. */
  changerStatut(id: number, nouveau: StatutDemande): Demande {
    const d = mockDb.demande(id);
    const i = ORDRE_STATUTS_DEMANDE.indexOf(d.statut);
    if (ORDRE_STATUTS_DEMANDE[i + 1] !== nouveau) {
      erreur(`Transition interdite : ${d.statut} → ${nouveau} (RG4).`);
    }
    d.statut = nouveau;
    tracer('CHANGEMENT_STATUT', 'Demande', id, `→ ${nouveau}`);
    return d;
  },

  /* ------------------------------- M6 ---------------------------------- */
  echantillons: () => echantillons,
  echantillonsDeLaDemande: (id: number) => echantillons.filter((e) => e.demandeId === id),

  /** POST /api/echantillons : prélèvement → identifiant + code-barres (RG3). */
  preleverEchantillon(demandeId: number): Echantillon {
    const d = mockDb.demande(demandeId);
    const actifs = echantillons.filter((e) => e.demandeId === d.id && e.statut !== 'REJETE');
    if (d.statut !== 'CREEE' && !(d.statut === 'PRELEVEE' && actifs.length === 0)) {
      erreur("Cette demande n'attend pas de prélèvement.");
    }
    const e = creerEchantillonInterne(d, maintenant());
    e.preleveurNom = nomUtil(courant);
    d.statut = 'PRELEVEE';
    tracer('PRELEVEMENT', 'Echantillon', e.id, e.identifiant);
    return e;
  },

  receptionnerEchantillon(id: number): Echantillon {
    const e = echantillons.find((x) => x.id === id) ?? erreur('Échantillon introuvable.');
    if (e.statut !== 'PRELEVE') erreur('Échantillon déjà réceptionné.');
    e.statut = 'RECEPTIONNE';
    return e;
  },

  /** Contrôle conforme → la demande passe « En analyse » (T2). */
  declarerConforme(id: number): Echantillon {
    const e = echantillons.find((x) => x.id === id) ?? erreur('Échantillon introuvable.');
    if (e.statut !== 'RECEPTIONNE') erreur("L'échantillon doit d'abord être réceptionné.");
    e.statut = 'CONFORME';
    e.conforme = true;
    const d = mockDb.demande(e.demandeId);
    if (d.statut === 'PRELEVEE') d.statut = 'EN_ANALYSE';
    creerResultatsInterne(d);
    tracer('CONTROLE_CONFORME', 'Echantillon', id, e.identifiant);
    return e;
  },

  /** RG10 : rejet avec motif obligatoire → nouveau prélèvement nécessaire (T6). */
  rejeterEchantillon(id: number, motif: string): Echantillon {
    const e = echantillons.find((x) => x.id === id) ?? erreur('Échantillon introuvable.');
    if (!motif.trim()) erreur('Le motif de rejet est obligatoire (RG10).');
    e.statut = 'REJETE';
    e.conforme = false;
    e.motifRejet = motif;
    const d = mockDb.demande(e.demandeId);
    if (d.statut === 'EN_ANALYSE') d.statut = 'PRELEVEE';
    tracer('REJET_ECHANTILLON', 'Echantillon', id, `Motif : ${motif}`);
    return e;
  },

  /* ------------------------------- M7 ---------------------------------- */
  resultats: () => resultats,
  resultatsDeLaDemande: (id: number) => resultats.filter((r) => r.demandeId === id),

  /** PUT /api/resultats/{id} : saisie par le technicien (RG5). */
  saisirResultat(id: number, valeur: string): Resultat {
    const r = resultats.find((x) => x.id === id) ?? erreur('Résultat introuvable.');
    if (r.verrouille) erreur('Résultat validé : utilisez « Corriger » (RG6).');
    r.valeur = valeur;
    r.indicateur = calculerIndicateur(valeur, r.valeurMin, r.valeurMax);
    r.technicienNom = nomUtil(courant);
    r.dateSaisie = maintenant();
    const d = mockDb.demande(r.demandeId);
    const tous = resultats.filter((x) => x.demandeId === d.id);
    if (d.statut === 'EN_ANALYSE' && tous.every((x) => x.valeur !== null)) d.statut = 'RESULTATS_SAISIS';
    tracer('SAISIE_RESULTAT', 'Resultat', id, `${r.examenCode} = ${valeur}`);
    return r;
  },

  /** POST /api/resultats/{id}/validation : biologiste uniquement (RG5, RG6). */
  validerResultat(id: number): Resultat {
    const r = resultats.find((x) => x.id === id) ?? erreur('Résultat introuvable.');
    if (r.valeur === null) erreur("Impossible de valider un résultat non saisi.");
    r.verrouille = true;
    r.biologisteNom = nomUtil(courant);
    r.dateValidation = maintenant();
    const d = mockDb.demande(r.demandeId);
    const tous = resultats.filter((x) => x.demandeId === d.id);
    if (d.statut === 'RESULTATS_SAISIS' && tous.every((x) => x.verrouille)) {
      d.statut = 'VALIDEE';
      comptesRendus.push({ id: ++idCR, demandeId: d.id, dateGeneration: maintenant(), signataireNom: nomUtil(courant), cheminPDF: `/rapports/${d.numero}.pdf` });
    }
    tracer('VALIDATION_RESULTAT', 'Resultat', id, r.examenCode);
    return r;
  },

  /** RG6 : correction d'un résultat verrouillé → nouvelle VersionResultat. */
  corrigerResultat(id: number, valeur: string, motif: string): Resultat {
    const r = resultats.find((x) => x.id === id) ?? erreur('Résultat introuvable.');
    if (!motif.trim()) erreur('Le motif de correction est obligatoire (RG6).');
    r.versions.unshift({ id: Date.now(), ancienneValeur: r.valeur ?? '', auteurNom: nomUtil(courant), dateModif: maintenant(), motif });
    r.valeur = valeur;
    r.indicateur = calculerIndicateur(valeur, r.valeurMin, r.valeurMax);
    tracer('CORRECTION_RESULTAT', 'Resultat', id, `Motif : ${motif}`);
    return r;
  },

  /* ------------------------------- M8 ---------------------------------- */
  compteRendu: (demandeId: number) =>
    comptesRendus.find((c) => c.demandeId === demandeId) ?? erreur("Pas encore de compte rendu : la demande n'est pas validée."),

  /* ------------------------------- M5 ---------------------------------- */
  creneaux: (debut: string, fin: string) => creneaux.filter((c) => c.date >= debut && c.date <= fin),
  rendezVous: () => rendezVous,

  /** POST /api/creneaux/generation : crée les créneaux manquants d'une période. */
  genererCreneaux(req: GenerationCreneauxRequest): Creneau[] {
    if (req.dateFin < req.dateDebut) erreur('La date de fin doit suivre la date de début.');
    const fermes = req.joursFermes ?? ['SUNDAY'];
    const nomsJours = ['SUNDAY', 'MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'];
    const crees: Creneau[] = [];
    for (let d = new Date(req.dateDebut + 'T00:00:00'); isoDate(d) <= req.dateFin; d.setDate(d.getDate() + 1)) {
      if (fermes.includes(nomsJours[d.getDay()])) continue;
      for (const pl of req.plages) {
        if (creneaux.some((c) => c.date === isoDate(d) && c.heureDebut === pl.heureDebut)) continue;
        const c: Creneau = { id: ++idCreneau, date: isoDate(d), heureDebut: pl.heureDebut, heureFin: pl.heureFin, capacite: req.capacite, nbReservations: 0 };
        creneaux.push(c);
        crees.push(c);
      }
    }
    tracer('GENERATION_CRENEAUX', 'Creneau', 0, `${crees.length} créneau(x) du ${req.dateDebut} au ${req.dateFin}`);
    return crees;
  },

  /** POST /api/rendez-vous : RG9 (capacité) + adresse obligatoire à domicile. */
  reserver(req: RendezVousRequest): RendezVous {
    const c = creneaux.find((x) => x.id === req.creneauId) ?? erreur('Créneau introuvable.');
    if (c.nbReservations >= c.capacite) erreur('Ce créneau est complet (RG9).');
    if (req.lieu === 'DOMICILE' && !req.adresseDomicile?.trim()) erreur("L'adresse est obligatoire pour un prélèvement à domicile.");
    const p = mockDb.patient(req.patientId);
    c.nbReservations++;
    const r: RendezVous = {
      id: ++idRdv, creneauId: c.id, date: c.date, heureDebut: c.heureDebut, heureFin: c.heureFin,
      patientId: p.id, patientNom: `${p.nom} ${p.prenom}`, dateReservation: maintenant(),
      statut: 'EN_ATTENTE', lieu: req.lieu, adresseDomicile: req.adresseDomicile, motif: req.motif,
    };
    rendezVous.push(r);
    tracer('RESERVATION_RDV', 'RendezVous', r.id, `${c.date} ${c.heureDebut}`);
    return r;
  },

  /** PATCH /api/rendez-vous/{id} : confirmer, annuler ou reporter. */
  modifierRendezVous(id: number, action: 'CONFIRMER' | 'ANNULER' | 'REPORTER', creneauId?: number): RendezVous {
    const r = rendezVous.find((x) => x.id === id) ?? erreur('Rendez-vous introuvable.');
    const ancien = creneaux.find((c) => c.id === r.creneauId)!;
    if (action === 'CONFIRMER') r.statut = 'CONFIRME';
    if (action === 'ANNULER') { r.statut = 'ANNULE'; ancien.nbReservations--; }
    if (action === 'REPORTER') {
      const c = creneaux.find((x) => x.id === creneauId) ?? erreur('Nouveau créneau introuvable.');
      if (c.nbReservations >= c.capacite) erreur('Ce créneau est complet (RG9).');
      ancien.nbReservations--; c.nbReservations++;
      Object.assign(r, { creneauId: c.id, date: c.date, heureDebut: c.heureDebut, heureFin: c.heureFin, statut: 'REPORTE' });
    }
    tracer(`${action}_RDV`, 'RendezVous', id, `${r.date} ${r.heureDebut}`);
    return r;
  },

  /* ------------------------------- M9 ---------------------------------- */
  /** RG7 : le patient ne voit que SES demandes, et seulement validées / remises. */
  portailDemandes(): Demande[] {
    const pid = courant ? compteVersPatient[courant.id] : undefined;
    return demandes.filter((d) => d.patientId === pid && (d.statut === 'VALIDEE' || d.statut === 'REMISE'));
  },
  portailRendezVous(): RendezVous[] {
    const pid = courant ? compteVersPatient[courant.id] : undefined;
    return rendezVous.filter((r) => r.patientId === pid);
  },
  portailPatient(): Patient {
    const pid = courant ? compteVersPatient[courant.id] : undefined;
    return patients.find((p) => p.id === pid) ?? erreur('Aucun dossier lié à ce compte.');
  },
  /** T5 : quand le patient ouvre son compte rendu, la demande passe « Remise ». */
  marquerRemise(demandeId: number): Demande {
    const d = mockDb.demande(demandeId);
    if (d.statut === 'VALIDEE') { d.statut = 'REMISE'; tracer('REMISE', 'Demande', d.id, 'Consulté sur le portail'); }
    return d;
  },

  /* ------------------------------- M10 --------------------------------- */
  assurances: () => assurances,
  creerAssurance(nom: string, contact: string): Assurance {
    const a: Assurance = { id: assurances.length + 1, nom, contact, conventions: [] };
    assurances.push(a);
    return a;
  },
  creerConvention(c: Omit<Convention, 'id'>): Convention {
    const a = assurances.find((x) => x.id === c.assuranceId) ?? erreur('Assurance introuvable.');
    const nouvelle = { ...c, id: Math.max(0, ...assurances.flatMap((x) => x.conventions.map((y) => y.id))) + 1 };
    a.conventions.push(nouvelle);
    return nouvelle;
  },

  /* --------------------------- Tableau de bord ------------------------- */
  statistiques(): StatistiquesJour {
    const auj = jour(0);
    const duJour = demandes.filter((d) => d.dateCreation.startsWith(auj));
    return {
      patientsDuJour: new Set(duJour.map((d) => d.patientId)).size,
      demandesEnCours: demandes.filter((d) => d.statut !== 'VALIDEE' && d.statut !== 'REMISE').length,
      echantillonsATraiter: echantillons.filter((e) => e.statut === 'PRELEVE' || e.statut === 'RECEPTIONNE').length,
      resultatsAValider: resultats.filter((r) => r.valeur !== null && !r.verrouille).length,
      rendezVousDuJour: rendezVous.filter((r) => r.date === auj && r.statut !== 'ANNULE').length,
      recetteDuJour: duJour.reduce((s, d) => s + d.partPatient, 0),
    };
  },

  /** Utilitaire pour les écrans : rôle → prénom affiché. */
  roleCourant: (): Role | null => courant?.role ?? null,
};
