import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

/**
 * Intercepteur JWT : ajoute « Authorization: Bearer <jeton> » à chaque
 * requête vers l'API. Si le back-end répond 401 (jeton expiré ou invalide),
 * l'utilisateur est déconnecté et renvoyé vers la page de connexion.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const jeton = auth.jeton();

  const requete = jeton ? req.clone({ setHeaders: { Authorization: `Bearer ${jeton}` } }) : req;

  return next(requete).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status === 401) auth.deconnexion();
      return throwError(() => err);
    }),
  );
};
