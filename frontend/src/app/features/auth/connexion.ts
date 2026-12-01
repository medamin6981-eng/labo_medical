import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { API_CONFIG } from '../../core/api/api.config';
import { messageErreur } from '../../core/api/api.service';
import { AuthService } from '../../core/services/auth.service';

/**
 * M1 – Écran de connexion (maquette « BonSanté » : formulaire à gauche,
 * visuel à droite). Appelle POST /api/auth/login.
 */
@Component({
  selector: 'app-connexion',
  imports: [FormsModule],
  templateUrl: './connexion.html',
  styleUrl: './connexion.scss',
})
export class Connexion {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected email = '';
  protected motDePasse = '';
  protected voirMotDePasse = signal(false);
  protected enCours = signal(false);
  protected erreur = signal('');

  /** En mode fictif, des boutons remplissent les comptes de démonstration. */
  protected readonly modeDemo = API_CONFIG.utiliserDonneesFictives;
  protected readonly comptesDemo = [
    { role: 'Réception', email: 'reception@labo.cm' },
    { role: 'Préleveur', email: 'preleveur@labo.cm' },
    { role: 'Technicien', email: 'technicien@labo.cm' },
    { role: 'Biologiste', email: 'biologiste@labo.cm' },
    { role: 'Admin', email: 'admin@labo.cm' },
    { role: 'Patient', email: 'patient@labo.cm' },
  ];

  protected remplir(email: string): void {
    this.email = email;
    this.motDePasse = 'demo1234';
    this.erreur.set('');
  }

  protected seConnecter(): void {
    if (!this.email || !this.motDePasse) {
      this.erreur.set('Renseignez votre email et votre mot de passe.');
      return;
    }
    this.enCours.set(true);
    this.erreur.set('');
    this.auth.connexion({ email: this.email, motDePasse: this.motDePasse }).subscribe({
      next: () => this.router.navigateByUrl(this.auth.pageAccueil()),
      error: (e) => {
        this.erreur.set(messageErreur(e));
        this.enCours.set(false);
      },
    });
  }
}
