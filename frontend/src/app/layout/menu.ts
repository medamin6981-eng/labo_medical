import { Role } from '../core/models/enums';

/**
 * Menu latéral. Chaque entrée n'est visible que pour les rôles listés,
 * conformément au tableau « Droits par rôle » du dossier de projet.
 */
export interface EntreeMenu {
  libelle: string;
  icone: string; // nom d'icône Material Symbols
  lien: string;
  roles: Role[];
}

const PERSONNEL: Role[] = ['ADMIN', 'RECEPTIONNISTE', 'PRELEVEUR', 'TECHNICIEN', 'BIOLOGISTE'];

export const MENU: EntreeMenu[] = [
  { libelle: 'Tableau de bord', icone: 'space_dashboard', lien: '/tableau-de-bord', roles: PERSONNEL },
  { libelle: 'Patients', icone: 'groups', lien: '/patients', roles: ['ADMIN', 'RECEPTIONNISTE', 'PRELEVEUR', 'BIOLOGISTE'] },
  { libelle: 'Rendez-vous', icone: 'calendar_month', lien: '/rendez-vous', roles: ['ADMIN', 'RECEPTIONNISTE', 'PRELEVEUR'] },
  { libelle: 'Demandes', icone: 'assignment', lien: '/demandes', roles: PERSONNEL },
  { libelle: 'Échantillons', icone: 'science', lien: '/echantillons', roles: ['ADMIN', 'PRELEVEUR', 'TECHNICIEN', 'BIOLOGISTE'] },
  { libelle: 'Résultats', icone: 'lab_research', lien: '/resultats', roles: ['TECHNICIEN', 'BIOLOGISTE'] },
  { libelle: 'Catalogue', icone: 'menu_book', lien: '/catalogue', roles: PERSONNEL },
  { libelle: 'Assurances', icone: 'health_and_safety', lien: '/assurances', roles: ['ADMIN', 'RECEPTIONNISTE'] },
  { libelle: 'Utilisateurs', icone: 'manage_accounts', lien: '/utilisateurs', roles: ['ADMIN'] },
  // Portail patient (M9)
  { libelle: 'Mon espace', icone: 'home', lien: '/portail', roles: ['PATIENT'] },
];
