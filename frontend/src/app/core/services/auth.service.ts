import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { ApiService } from '../api/api.service';
import { mockDb } from '../mock/mock-db';
import { Role } from '../models/enums';
import { LoginRequest, LoginResponse, Utilisateur } from '../models/models';

const CLE_JETON = 'labo.jeton';
const CLE_UTILISATEUR = 'labo.utilisateur';

/**
 * M1 – Authentification.
 *
 * Après la connexion, le jeton JWT est gardé dans le navigateur
 * (localStorage) puis ajouté automatiquement à chaque requête par
 * l'intercepteur (auth.interceptor.ts).
 *
 * Rappel du dossier de projet : Angular MASQUE les écrans selon le rôle,
 * mais c'est le back-end qui VÉRIFIE réellement les droits.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);

  /** Utilisateur connecté (null si personne). */
  readonly utilisateur = signal<Utilisateur | null>(this.lireUtilisateur());
  readonly estConnecte = computed(() => this.utilisateur() !== null);
  readonly role = computed<Role | null>(() => this.utilisateur()?.role ?? null);

  constructor() {
    mockDb.definirUtilisateurCourant(this.utilisateur());
  }

  /** POST /api/auth/login → { token, utilisateur } */
  connexion(identifiants: LoginRequest): Observable<LoginResponse> {
    return this.api
      .post<LoginResponse>('/auth/login', identifiants, () =>
        mockDb.login(identifiants.email, identifiants.motDePasse),
      )
      .pipe(
        tap((rep) => {
          localStorage.setItem(CLE_JETON, rep.token);
          localStorage.setItem(CLE_UTILISATEUR, JSON.stringify(rep.utilisateur));
          mockDb.definirUtilisateurCourant(rep.utilisateur);
          this.utilisateur.set(rep.utilisateur);
        }),
      );
  }

  deconnexion(): void {
    localStorage.removeItem(CLE_JETON);
    localStorage.removeItem(CLE_UTILISATEUR);
    mockDb.definirUtilisateurCourant(null);
    this.utilisateur.set(null);
    this.router.navigate(['/connexion']);
  }

  jeton(): string | null {
    return localStorage.getItem(CLE_JETON);
  }

  /** true si l'utilisateur connecté possède l'un des rôles donnés. */
  aLeRole(...roles: Role[]): boolean {
    const r = this.role();
    return r !== null && roles.includes(r);
  }

  /** Page d'accueil selon le rôle (le patient va sur son portail). */
  pageAccueil(): string {
    return this.role() === 'PATIENT' ? '/portail' : '/tableau-de-bord';
  }

  private lireUtilisateur(): Utilisateur | null {
    try {
      const brut = localStorage.getItem(CLE_UTILISATEUR);
      return brut ? (JSON.parse(brut) as Utilisateur) : null;
    } catch {
      return null;
    }
  }
}
