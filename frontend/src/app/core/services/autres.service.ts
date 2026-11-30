import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../api/api.service';
import { mockDb } from '../mock/mock-db';
import { Assurance, Convention, Demande, JournalAudit, Patient, RendezVous, Utilisateur } from '../models/models';

/** M9 – Portail patient. Le back-end filtre sur le patient du jeton JWT (RG7). */
@Injectable({ providedIn: 'root' })
export class PortailService {
  private readonly api = inject(ApiService);

  /** GET /api/portail/moi – dossier du patient connecté */
  monDossier(): Observable<Patient> {
    return this.api.get('/portail/moi', () => mockDb.portailPatient());
  }

  /** GET /api/portail/resultats – uniquement les demandes VALIDEE ou REMISE */
  mesDemandes(): Observable<Demande[]> {
    return this.api.get('/portail/resultats', () => mockDb.portailDemandes());
  }

  /** GET /api/portail/rendez-vous */
  mesRendezVous(): Observable<RendezVous[]> {
    return this.api.get('/portail/rendez-vous', () => mockDb.portailRendezVous());
  }

  /**
   * GET /api/portail/resultats/{id}/rapport – le PDF.
   * Le premier téléchargement fait passer la demande à « REMISE » (T5).
   */
  ouvrirCompteRendu(demandeId: number): Observable<Demande> {
    return this.api.get(`/portail/resultats/${demandeId}`, () => mockDb.marquerRemise(demandeId));
  }
}

/** M10 – Assurances et conventions. Accès : administrateur. */
@Injectable({ providedIn: 'root' })
export class AssuranceService {
  private readonly api = inject(ApiService);

  /** GET /api/assurances (avec leurs conventions) */
  lister(): Observable<Assurance[]> {
    return this.api.get('/assurances', () => mockDb.assurances());
  }

  /** POST /api/assurances */
  creer(nom: string, contact: string): Observable<Assurance> {
    return this.api.post('/assurances', { nom, contact }, () => mockDb.creerAssurance(nom, contact));
  }

  /** POST /api/conventions */
  creerConvention(c: Omit<Convention, 'id'>): Observable<Convention> {
    return this.api.post('/conventions', c, () => mockDb.creerConvention(c));
  }
}

/** M1 – Gestion des comptes et journal d'audit. Accès : administrateur. */
@Injectable({ providedIn: 'root' })
export class UtilisateurService {
  private readonly api = inject(ApiService);

  /** GET /api/utilisateurs */
  lister(): Observable<Utilisateur[]> {
    return this.api.get('/utilisateurs', () => mockDb.utilisateurs());
  }

  /** POST /api/utilisateurs   (le back-end hache le mot de passe avec BCrypt) */
  creer(u: Omit<Utilisateur, 'id' | 'actif'> & { motDePasse: string }): Observable<Utilisateur> {
    return this.api.post('/utilisateurs', u, () => mockDb.creerUtilisateur(u));
  }

  /** PATCH /api/utilisateurs/{id}/actif – désactivation logique (RG12) */
  basculerActif(id: number): Observable<Utilisateur> {
    return this.api.patch(`/utilisateurs/${id}/actif`, {}, () => mockDb.basculerUtilisateur(id));
  }

  /** GET /api/journal-audit */
  journal(): Observable<JournalAudit[]> {
    return this.api.get('/journal-audit', () => mockDb.journal());
  }
}
