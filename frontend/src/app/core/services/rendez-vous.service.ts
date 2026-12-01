import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../api/api.service';
import { mockDb } from '../mock/mock-db';
import { Creneau, GenerationCreneauxRequest, RendezVous, RendezVousRequest } from '../models/models';

/** M5 – Rendez-vous. Accès : réceptionniste, patient (ses propres rendez-vous). */
@Injectable({ providedIn: 'root' })
export class RendezVousService {
  private readonly api = inject(ApiService);

  /** GET /api/creneaux?debut=aaaa-mm-jj&fin=aaaa-mm-jj */
  creneaux(debut: string, fin: string): Observable<Creneau[]> {
    return this.api.get(`/creneaux?debut=${debut}&fin=${fin}`, () => mockDb.creneaux(debut, fin));
  }

  /** POST /api/creneaux/generation – administrateur ; les créneaux existants sont conservés. */
  genererCreneaux(req: GenerationCreneauxRequest): Observable<Creneau[]> {
    return this.api.post('/creneaux/generation', req, () => mockDb.genererCreneaux(req));
  }

  /** GET /api/rendez-vous */
  lister(): Observable<RendezVous[]> {
    return this.api.get('/rendez-vous', () => mockDb.rendezVous());
  }

  /**
   * POST /api/rendez-vous
   * Le back-end refuse si le créneau est complet (RG9) ou si l'adresse
   * manque pour un rendez-vous à domicile.
   */
  reserver(req: RendezVousRequest): Observable<RendezVous> {
    return this.api.post('/rendez-vous', req, () => mockDb.reserver(req));
  }

  /** PATCH /api/rendez-vous/{id}   corps : { "action": "CONFIRMER" } */
  confirmer(id: number): Observable<RendezVous> {
    return this.api.patch(`/rendez-vous/${id}`, { action: 'CONFIRMER' }, () => mockDb.modifierRendezVous(id, 'CONFIRMER'));
  }

  /** PATCH /api/rendez-vous/{id}   corps : { "action": "ANNULER" } */
  annuler(id: number): Observable<RendezVous> {
    return this.api.patch(`/rendez-vous/${id}`, { action: 'ANNULER' }, () => mockDb.modifierRendezVous(id, 'ANNULER'));
  }

  /** PATCH /api/rendez-vous/{id}   corps : { "action": "REPORTER", "creneauId": 42 } */
  reporter(id: number, creneauId: number): Observable<RendezVous> {
    return this.api.patch(`/rendez-vous/${id}`, { action: 'REPORTER', creneauId }, () =>
      mockDb.modifierRendezVous(id, 'REPORTER', creneauId),
    );
  }
}
