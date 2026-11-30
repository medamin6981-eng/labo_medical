import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Role } from '../models/enums';
import { AuthService } from '../services/auth.service';

/** Garde : la page exige d'être connecté. */
export const connecteGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.estConnecte() ? true : inject(Router).createUrlTree(['/connexion']);
};

/**
 * Garde par rôle (tableau « Droits par rôle » du dossier de projet).
 * Utilisation dans les routes : canActivate: [roleGuard('ADMIN', 'BIOLOGISTE')]
 */
export function roleGuard(...roles: Role[]): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    return auth.aLeRole(...roles) ? true : inject(Router).createUrlTree([auth.pageAccueil()]);
  };
}
