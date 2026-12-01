import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../api/api.service';
import { mockDb } from '../mock/mock-db';
import { Resultat } from '../models/models';

/** M7 – Résultats et validation. Saisie : technicien ; validation : biologiste (RG5). */
@Injectable({ providedIn: 'root' })
export class ResultatService {
  private readonly api = inject(ApiService);

  /** GET /api/resultats */
  lister(): Observable<Resultat[]> {
    return this.api.get('/resultats', () => mockDb.resultats());
  }

  /** GET /api/demandes/{id}/resultats */
  deLaDemande(demandeId: number): Observable<Resultat[]> {
    return this.api.get(`/demandes/${demandeId}/resultats`, () => mockDb.resultatsDeLaDemande(demandeId));
  }

  /**
   * PUT /api/resultats/{id}   corps : { "valeur": "1.05" }
   * Le back-end calcule l'indicateur NORMAL / BAS / ELEVE (RG8).
   */
  saisir(id: number, valeur: string): Observable<Resultat> {
    return this.api.put(`/resultats/${id}`, { valeur }, () => mockDb.saisirResultat(id, valeur));
  }

  /** POST /api/resultats/{id}/validation – verrouille le résultat (RG6). */
  valider(id: number): Observable<Resultat> {
    return this.api.post(`/resultats/${id}/validation`, {}, () => mockDb.validerResultat(id));
  }

  /**
   * POST /api/resultats/{id}/corrections   corps : { "valeur": "…", "motif": "…" }
   * Crée une VersionResultat (auteur, date, motif) – RG6.
   */
  corriger(id: number, valeur: string, motif: string): Observable<Resultat> {
    return this.api.post(`/resultats/${id}/corrections`, { valeur, motif }, () =>
      mockDb.corrigerResultat(id, valeur, motif),
    );
  }
}
