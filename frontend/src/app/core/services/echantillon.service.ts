import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../api/api.service';
import { mockDb } from '../mock/mock-db';
import { Echantillon } from '../models/models';

/** M6 – Échantillons. Accès : préleveur, technicien. */
@Injectable({ providedIn: 'root' })
export class EchantillonService {
  private readonly api = inject(ApiService);

  /** GET /api/echantillons */
  lister(): Observable<Echantillon[]> {
    return this.api.get('/echantillons', () => mockDb.echantillons());
  }

  /** GET /api/demandes/{id}/echantillons */
  deLaDemande(demandeId: number): Observable<Echantillon[]> {
    return this.api.get(`/demandes/${demandeId}/echantillons`, () => mockDb.echantillonsDeLaDemande(demandeId));
  }

  /**
   * POST /api/echantillons   corps : { "demandeId": 12 }
   * Le back-end génère l'identifiant ECH-aaaa-nnnnnn et le code-barres (RG3),
   * puis passe la demande à « PRELEVEE ».
   */
  prelever(demandeId: number): Observable<Echantillon> {
    return this.api.post('/echantillons', { demandeId }, () => mockDb.preleverEchantillon(demandeId));
  }

  /** PATCH /api/echantillons/{id}/reception */
  receptionner(id: number): Observable<Echantillon> {
    return this.api.patch(`/echantillons/${id}/reception`, {}, () => mockDb.receptionnerEchantillon(id));
  }

  /** PATCH /api/echantillons/{id}/conforme → la demande passe « EN_ANALYSE » */
  declarerConforme(id: number): Observable<Echantillon> {
    return this.api.patch(`/echantillons/${id}/conforme`, {}, () => mockDb.declarerConforme(id));
  }

  /** PATCH /api/echantillons/{id}/rejet   corps : { "motif": "…" } (RG10) */
  rejeter(id: number, motif: string): Observable<Echantillon> {
    return this.api.patch(`/echantillons/${id}/rejet`, { motif }, () => mockDb.rejeterEchantillon(id, motif));
  }
}
