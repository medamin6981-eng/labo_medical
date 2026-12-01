import { Component, computed, inject } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';
import { LIBELLES_ROLES } from '../../shared/libelles';
import { TdbAdmin } from './tdb-admin';
import { TdbBiologiste } from './tdb-biologiste';
import { TdbPreleveur } from './tdb-preleveur';
import { TdbReception } from './tdb-reception';
import { TdbTechnicien } from './tdb-technicien';

/**
 * TABLEAU DE BORD – page d'accueil du personnel.
 *
 * Le rôle de l'utilisateur connecté (renvoyé par POST /api/auth/login et
 * gardé dans AuthService) décide quel tableau de bord est affiché :
 * chacun ne voit que ce qu'il a à faire.
 *   ADMIN          → tdb-admin.ts       (supervision, comptes, journal)
 *   RECEPTIONNISTE → tdb-reception.ts   (accueil, demandes, rendez-vous)
 *   PRELEVEUR      → tdb-preleveur.ts   (prélèvements, tournée à domicile)
 *   TECHNICIEN     → tdb-technicien.ts  (échantillons, saisie des résultats)
 *   BIOLOGISTE     → tdb-biologiste.ts  (validation, résultats hors normes)
 * Le PATIENT n'a pas de tableau de bord : il arrive sur son portail (M9).
 */
@Component({
  selector: 'app-tableau-de-bord',
  imports: [TdbAdmin, TdbReception, TdbPreleveur, TdbTechnicien, TdbBiologiste],
  template: `
    <div class="page">
      <div class="page-entete">
        <div>
          <h1>Tableau de bord <span class="badge badge--bleu">{{ libelleRole() }}</span></h1>
          <p>{{ sousTitre() }}</p>
        </div>
      </div>

      @switch (auth.role()) {
        @case ('ADMIN') { <app-tdb-admin /> }
        @case ('RECEPTIONNISTE') { <app-tdb-reception /> }
        @case ('PRELEVEUR') { <app-tdb-preleveur /> }
        @case ('TECHNICIEN') { <app-tdb-technicien /> }
        @case ('BIOLOGISTE') { <app-tdb-biologiste /> }
      }
    </div>
  `,
  styles: `h1 { display: flex; align-items: center; gap: 10px; } h1 .badge { font-size: 13px; }`,
})
export class TableauDeBord {
  protected readonly auth = inject(AuthService);

  protected readonly libelleRole = computed(() => {
    const r = this.auth.role();
    return r ? LIBELLES_ROLES[r] : '';
  });

  protected readonly sousTitre = computed(() => {
    switch (this.auth.role()) {
      case 'ADMIN': return "Vue d'ensemble du laboratoire, des comptes et de la traçabilité.";
      case 'RECEPTIONNISTE': return 'Accueil des patients, demandes du jour et rendez-vous.';
      case 'PRELEVEUR': return 'Prélèvements à réaliser au laboratoire et à domicile.';
      case 'TECHNICIEN': return 'Échantillons à traiter et résultats à saisir.';
      case 'BIOLOGISTE': return 'Résultats à valider et valeurs anormales à surveiller.';
      default: return '';
    }
  });
}
