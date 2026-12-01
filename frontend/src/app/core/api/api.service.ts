import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, defer, delay, of } from 'rxjs';
import { API_CONFIG } from './api.config';

/**
 * Point d'entrée UNIQUE vers le back-end.
 *
 * Chaque méthode reçoit :
 *   - le chemin REST (ex. "/patients/3") ;
 *   - éventuellement le corps JSON envoyé ;
 *   - une fonction « fictif » qui produit la réponse quand on travaille
 *     sans back-end (API_CONFIG.utiliserDonneesFictives = true).
 *
 * Les services métier (patient.service.ts, demande.service.ts…) passent tous
 * par ici : on lit donc dans un seul fichier quelle route est appelée.
 */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  get<T>(chemin: string, fictif: () => T): Observable<T> {
    return API_CONFIG.utiliserDonneesFictives
      ? this.simuler(fictif)
      : this.http.get<T>(API_CONFIG.url + chemin);
  }

  post<T>(chemin: string, corps: unknown, fictif: () => T): Observable<T> {
    return API_CONFIG.utiliserDonneesFictives
      ? this.simuler(fictif)
      : this.http.post<T>(API_CONFIG.url + chemin, corps);
  }

  put<T>(chemin: string, corps: unknown, fictif: () => T): Observable<T> {
    return API_CONFIG.utiliserDonneesFictives
      ? this.simuler(fictif)
      : this.http.put<T>(API_CONFIG.url + chemin, corps);
  }

  patch<T>(chemin: string, corps: unknown, fictif: () => T): Observable<T> {
    return API_CONFIG.utiliserDonneesFictives
      ? this.simuler(fictif)
      : this.http.patch<T>(API_CONFIG.url + chemin, corps);
  }

  /**
   * Télécharge un fichier binaire (ex. le PDF du compte rendu). Passer par
   * HttpClient permet à l'intercepteur d'ajouter le jeton JWT, ce que ne fait
   * pas un simple window.open(url).
   */
  telecharger(chemin: string): Observable<Blob> {
    return this.http.get(API_CONFIG.url + chemin, { responseType: 'blob' });
  }

  /**
   * Mode sans back-end : exécute la fonction fictive avec un petit délai
   * (pour imiter le réseau). Si elle lève une erreur (ex. règle de gestion
   * non respectée), l'Observable renvoie cette erreur, comme le ferait l'API.
   */
  private simuler<T>(fictif: () => T): Observable<T> {
    return defer(() => of(structuredClone(fictif()))).pipe(delay(200));
  }
}

/** Récupère un message lisible depuis une erreur HTTP ou une erreur fictive. */
export function messageErreur(err: unknown): string {
  const e = err as { error?: { message?: string }; message?: string };
  return e?.error?.message ?? e?.message ?? 'Une erreur est survenue.';
}
