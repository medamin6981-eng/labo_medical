import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../api/api.service';
import { mockDb } from '../mock/mock-db';
import { StatutDemande } from '../models/enums';
import { CompteRendu, Demande, DemandeRequest, StatistiquesJour } from '../models/models';

/** M4 – Demandes d'analyses (+ compte rendu M8 et tableau de bord). */
@Injectable({ providedIn: 'root' })
export class DemandeService {
  private readonly api = inject(ApiService);

  /** GET /api/demandes */
  lister(): Observable<Demande[]> {
    return this.api.get('/demandes', () => mockDb.demandes());
  }

  /** GET /api/demandes/{id} */
  obtenir(id: number): Observable<Demande> {
    return this.api.get(`/demandes/${id}`, () => mockDb.demande(id));
  }

  /**
   * POST /api/demandes
   * Le back-end calcule montantTotal, partAssurance et partPatient (RG11).
   */
  creer(req: DemandeRequest): Observable<Demande> {
    return this.api.post('/demandes', req, () => mockDb.creerDemande(req));
  }

  /**
   * PATCH /api/demandes/{id}/statut   corps : { "statut": "PRELEVEE" }
   * Le back-end refuse toute transition hors de l'ordre RG4.
   */
  changerStatut(id: number, statut: StatutDemande): Observable<Demande> {
    return this.api.patch(`/demandes/${id}/statut`, { statut }, () => mockDb.changerStatut(id, statut));
  }

  /**
   * GET /api/demandes/{id}/compte-rendu – infos du compte rendu (M8).
   * Le PDF lui-même : GET /api/demandes/{id}/rapport (OpenPDF côté back-end).
   */
  compteRendu(id: number): Observable<CompteRendu> {
    return this.api.get(`/demandes/${id}/compte-rendu`, () => mockDb.compteRendu(id));
  }

  /** GET /api/tableau-de-bord – chiffres du jour */
  statistiques(): Observable<StatistiquesJour> {
    return this.api.get('/tableau-de-bord', () => mockDb.statistiques());
  }
}
