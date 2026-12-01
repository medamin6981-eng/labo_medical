import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../api/api.service';
import { mockDb } from '../mock/mock-db';
import { Demande, Patient, PatientRequest, RendezVous } from '../models/models';

/** M2 – Patients. Accès : réceptionniste (gestion), personnel (consultation). */
@Injectable({ providedIn: 'root' })
export class PatientService {
  private readonly api = inject(ApiService);

  /** GET /api/patients?recherche=… (nom, prénom, n° de dossier ou téléphone) */
  lister(recherche = ''): Observable<Patient[]> {
    const q = recherche ? `?recherche=${encodeURIComponent(recherche)}` : '';
    return this.api.get(`/patients${q}`, () => mockDb.patients(recherche));
  }

  /** GET /api/patients/{id} */
  obtenir(id: number): Observable<Patient> {
    return this.api.get(`/patients/${id}`, () => mockDb.patient(id));
  }

  /** POST /api/patients – le back-end génère numeroDossier (RG1). */
  creer(req: PatientRequest): Observable<Patient> {
    return this.api.post('/patients', req, () => mockDb.creerPatient(req));
  }

  /** PUT /api/patients/{id} */
  modifier(id: number, req: PatientRequest): Observable<Patient> {
    return this.api.put(`/patients/${id}`, req, () => mockDb.modifierPatient(id, req));
  }

  /** PATCH /api/patients/{id}/actif – désactivation logique (RG12). */
  basculerActif(id: number): Observable<Patient> {
    return this.api.patch(`/patients/${id}/actif`, {}, () => mockDb.basculerPatient(id));
  }

  /**
   * POST /api/patients/{id}/compte   corps : { "email": "…", "motDePasse": "…" }
   * Ouvre le compte du portail patient (M9) et le lie au dossier.
   */
  creerCompte(id: number, email: string, motDePasse: string): Observable<Patient> {
    return this.api.post(`/patients/${id}/compte`, { email, motDePasse }, () =>
      mockDb.creerComptePortail(id, email, motDePasse),
    );
  }

  /** GET /api/patients/{id}/demandes – historique des analyses. */
  historique(id: number): Observable<Demande[]> {
    return this.api.get(`/patients/${id}/demandes`, () => mockDb.demandesDuPatient(id));
  }

  /** GET /api/patients/{id}/rendez-vous */
  rendezVous(id: number): Observable<RendezVous[]> {
    return this.api.get(`/patients/${id}/rendez-vous`, () => mockDb.rendezVousDuPatient(id));
  }
}
