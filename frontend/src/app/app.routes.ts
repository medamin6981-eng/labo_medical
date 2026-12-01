import { Routes } from '@angular/router';
import { connecteGuard, roleGuard } from './core/auth/guards';
import { Coquille } from './layout/coquille';

/**
 * ROUTES DE L'APPLICATION
 * Chaque page est chargée à la demande (loadComponent).
 * Les gardes appliquent le tableau « Droits par rôle » du dossier de projet.
 */
export const routes: Routes = [
  {
    path: 'connexion',
    loadComponent: () => import('./features/auth/connexion').then((m) => m.Connexion),
  },
  {
    path: '',
    component: Coquille,
    canActivate: [connecteGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'tableau-de-bord' },

      // Tableau de bord du personnel
      {
        path: 'tableau-de-bord',
        canActivate: [roleGuard('ADMIN', 'RECEPTIONNISTE', 'PRELEVEUR', 'TECHNICIEN', 'BIOLOGISTE')],
        loadComponent: () => import('./features/tableau-de-bord/tableau-de-bord').then((m) => m.TableauDeBord),
      },

      // M2 – Patients
      {
        path: 'patients',
        canActivate: [roleGuard('ADMIN', 'RECEPTIONNISTE', 'PRELEVEUR', 'BIOLOGISTE')],
        loadComponent: () => import('./features/patients/patient-liste').then((m) => m.PatientListe),
      },
      {
        path: 'patients/:id',
        canActivate: [roleGuard('ADMIN', 'RECEPTIONNISTE', 'PRELEVEUR', 'BIOLOGISTE')],
        loadComponent: () => import('./features/patients/patient-detail').then((m) => m.PatientDetail),
      },

      // M3 – Catalogue
      {
        path: 'catalogue',
        canActivate: [roleGuard('ADMIN', 'RECEPTIONNISTE', 'PRELEVEUR', 'TECHNICIEN', 'BIOLOGISTE')],
        loadComponent: () => import('./features/catalogue/catalogue').then((m) => m.Catalogue),
      },

      // M4 – Demandes (+ M8 compte rendu)
      {
        path: 'demandes',
        canActivate: [roleGuard('ADMIN', 'RECEPTIONNISTE', 'PRELEVEUR', 'TECHNICIEN', 'BIOLOGISTE')],
        loadComponent: () => import('./features/demandes/demande-liste').then((m) => m.DemandeListe),
      },
      {
        path: 'demandes/nouvelle',
        canActivate: [roleGuard('RECEPTIONNISTE')],
        loadComponent: () => import('./features/demandes/demande-formulaire').then((m) => m.DemandeFormulaire),
      },
      {
        path: 'demandes/:id',
        canActivate: [roleGuard('ADMIN', 'RECEPTIONNISTE', 'PRELEVEUR', 'TECHNICIEN', 'BIOLOGISTE')],
        loadComponent: () => import('./features/demandes/demande-detail').then((m) => m.DemandeDetail),
      },
      {
        path: 'demandes/:id/compte-rendu',
        canActivate: [roleGuard('ADMIN', 'RECEPTIONNISTE', 'BIOLOGISTE', 'PATIENT')],
        loadComponent: () => import('./features/compte-rendu/compte-rendu').then((m) => m.CompteRenduPage),
      },

      // M5 – Rendez-vous
      {
        path: 'rendez-vous',
        canActivate: [roleGuard('ADMIN', 'RECEPTIONNISTE', 'PRELEVEUR')],
        loadComponent: () => import('./features/rendez-vous/rendez-vous').then((m) => m.RendezVousPage),
      },

      // M6 – Échantillons
      {
        path: 'echantillons',
        canActivate: [roleGuard('ADMIN', 'PRELEVEUR', 'TECHNICIEN', 'BIOLOGISTE')],
        loadComponent: () => import('./features/echantillons/echantillons').then((m) => m.Echantillons),
      },

      // M7 – Résultats
      {
        path: 'resultats',
        canActivate: [roleGuard('TECHNICIEN', 'BIOLOGISTE')],
        loadComponent: () => import('./features/resultats/resultats').then((m) => m.Resultats),
      },

      // M10 – Assurances
      {
        path: 'assurances',
        canActivate: [roleGuard('ADMIN', 'RECEPTIONNISTE')],
        loadComponent: () => import('./features/assurances/assurances').then((m) => m.Assurances),
      },

      // M1 – Comptes et journal d'audit
      {
        path: 'utilisateurs',
        canActivate: [roleGuard('ADMIN')],
        loadComponent: () => import('./features/utilisateurs/utilisateurs').then((m) => m.Utilisateurs),
      },

      // M9 – Portail patient
      {
        path: 'portail',
        canActivate: [roleGuard('PATIENT')],
        loadComponent: () => import('./features/portail/portail').then((m) => m.Portail),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
