import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../api/api.service';
import { mockDb } from '../mock/mock-db';
import { Bilan, Examen, FamilleExamen } from '../models/models';

/** M3 – Catalogue des examens. Écriture réservée à l'administrateur. */
@Injectable({ providedIn: 'root' })
export class CatalogueService {
  private readonly api = inject(ApiService);

  /** GET /api/examens (avec leurs valeurs de référence) */
  examens(): Observable<Examen[]> {
    return this.api.get('/examens', () => mockDb.examens());
  }

  /** GET /api/familles-examens */
  familles(): Observable<FamilleExamen[]> {
    return this.api.get('/familles-examens', () => mockDb.familles());
  }

  /** GET /api/bilans */
  bilans(): Observable<Bilan[]> {
    return this.api.get('/bilans', () => mockDb.bilans());
  }

  /** POST /api/examens */
  creer(examen: Omit<Examen, 'id' | 'familleLibelle' | 'actif'>): Observable<Examen> {
    return this.api.post('/examens', examen, () => mockDb.creerExamen(examen));
  }

  /** PATCH /api/examens/{id}/actif – un examen n'est jamais supprimé (RG12). */
  basculerActif(id: number): Observable<Examen> {
    return this.api.patch(`/examens/${id}/actif`, {}, () => mockDb.basculerExamen(id));
  }
}
