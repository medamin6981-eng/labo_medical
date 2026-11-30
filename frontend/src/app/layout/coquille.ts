import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/services/auth.service';
import { LIBELLES_ROLES } from '../shared/libelles';
import { Avatar } from '../shared/ui';
import { MENU } from './menu';

/**
 * « Coquille » de l'application une fois connecté :
 * menu latéral à gauche + barre du haut + page courante (router-outlet).
 */
@Component({
  selector: 'app-coquille',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Avatar],
  templateUrl: './coquille.html',
  styleUrl: './coquille.scss',
})
export class Coquille {
  protected readonly auth = inject(AuthService);
  protected readonly menuOuvert = signal(false);

  /** Seules les entrées autorisées pour le rôle connecté sont affichées. */
  protected readonly entrees = computed(() => {
    const role = this.auth.role();
    return MENU.filter((e) => role !== null && e.roles.includes(role));
  });

  protected readonly nomComplet = computed(() => {
    const u = this.auth.utilisateur();
    return u ? `${u.prenom} ${u.nom}` : '';
  });
  protected readonly libelleRole = computed(() => {
    const r = this.auth.role();
    return r ? LIBELLES_ROLES[r] : '';
  });

  protected readonly dateDuJour = new Date().toLocaleDateString('fr-FR', {
    weekday: 'long', day: 'numeric', month: 'long', year: 'numeric',
  });
}
