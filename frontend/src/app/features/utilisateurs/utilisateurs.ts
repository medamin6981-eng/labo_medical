import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { messageErreur } from '../../core/api/api.service';
import { Role } from '../../core/models/enums';
import { JournalAudit, Utilisateur } from '../../core/models/models';
import { UtilisateurService } from '../../core/services/autres.service';
import { LIBELLES_ROLES } from '../../shared/libelles';
import { Avatar, Badge } from '../../shared/ui';

/** M1 – Comptes utilisateurs (rôles, désactivation RG12) et journal d'audit. */
@Component({
  selector: 'app-utilisateurs',
  imports: [FormsModule, DatePipe, Avatar, Badge],
  template: `
    <div class="page">
      <div class="page-entete">
        <div>
          <h1>Utilisateurs et sécurité</h1>
          <p>Comptes du personnel, rôles et traçabilité des actions critiques.</p>
        </div>
        @if (onglet() === 'COMPTES') {
          <button class="btn btn--primaire" (click)="ouvrir()"><span class="icone">person_add</span>Nouveau compte</button>
        }
      </div>

      <div class="onglets">
        <button class="onglet" [class.actif]="onglet() === 'COMPTES'" (click)="onglet.set('COMPTES')">Comptes<span class="compteur">{{ utilisateurs().length }}</span></button>
        <button class="onglet" [class.actif]="onglet() === 'JOURNAL'" (click)="onglet.set('JOURNAL')">Journal d'audit<span class="compteur">{{ journal().length }}</span></button>
      </div>

      @if (onglet() === 'COMPTES') {
        <section class="carte carte--sans-marge">
          <table class="tableau">
            <thead><tr><th>Utilisateur</th><th>Email</th><th>Rôle</th><th>Statut</th><th class="droite"></th></tr></thead>
            <tbody>
              @for (u of utilisateurs(); track u.id) {
                <tr>
                  <td><div class="personne"><app-avatar [nom]="u.prenom + ' ' + u.nom" [petit]="true" /><span class="personne__nom">{{ u.prenom }} {{ u.nom }}</span></div></td>
                  <td>{{ u.email }}</td>
                  <td><span class="badge badge--bleu">{{ roles[u.role] }}</span></td>
                  <td><app-badge [valeur]="u.actif ? 'ACTIF' : 'INACTIF'" /></td>
                  <td class="droite">
                    <button class="btn btn--petit" [class.btn--danger]="u.actif" (click)="basculer(u)">{{ u.actif ? 'Désactiver' : 'Réactiver' }}</button>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </section>
      } @else {
        <section class="carte carte--sans-marge">
          <table class="tableau">
            <thead><tr><th>Date</th><th>Utilisateur</th><th>Action</th><th>Entité</th><th>Détails</th></tr></thead>
            <tbody>
              @for (j of journal(); track j.id) {
                <tr>
                  <td>{{ j.dateAction | date: 'dd/MM/yyyy HH:mm' }}</td>
                  <td>{{ j.utilisateurNom }}</td>
                  <td><span class="mono petit gras">{{ j.action }}</span></td>
                  <td>{{ j.entite }} #{{ j.idEntite }}</td>
                  <td class="doux">{{ j.details }}</td>
                </tr>
              }
            </tbody>
          </table>
        </section>
      }
    </div>

    @if (formulaire()) {
      <div class="modale-fond" (click)="formulaire.set(false)">
        <form class="modale" (click)="$event.stopPropagation()" (ngSubmit)="creer()">
          <h2>Nouveau compte</h2>
          <div class="formulaire">
            <div class="champ"><label>Prénom *</label><input name="prenom" [(ngModel)]="f.prenom" /></div>
            <div class="champ"><label>Nom *</label><input name="nom" [(ngModel)]="f.nom" /></div>
            <div class="champ pleine"><label>Email *</label><input name="email" type="email" [(ngModel)]="f.email" /></div>
            <div class="champ">
              <label>Rôle *</label>
              <select name="role" [(ngModel)]="f.role">
                @for (r of listeRoles; track r) { <option [value]="r">{{ roles[r] }}</option> }
              </select>
            </div>
            <div class="champ"><label>Mot de passe provisoire *</label><input name="mdp" type="password" [(ngModel)]="f.motDePasse" autocomplete="new-password" /></div>
          </div>
          <p class="doux petit">Le mot de passe est haché par le serveur (BCrypt) : il n'est jamais stocké en clair.</p>
          @if (erreur()) { <div class="alerte alerte--erreur">{{ erreur() }}</div> }
          <div class="modale__pied">
            <button type="button" class="btn" (click)="formulaire.set(false)">Annuler</button>
            <button type="submit" class="btn btn--primaire">Créer le compte</button>
          </div>
        </form>
      </div>
    }
  `,
})
export class Utilisateurs {
  private readonly service = inject(UtilisateurService);

  protected readonly utilisateurs = signal<Utilisateur[]>([]);
  protected readonly journal = signal<JournalAudit[]>([]);
  protected readonly onglet = signal<'COMPTES' | 'JOURNAL'>('COMPTES');
  protected readonly formulaire = signal(false);
  protected readonly erreur = signal('');
  protected readonly roles = LIBELLES_ROLES;
  /** Le compte PATIENT se crée depuis la fiche du patient (il doit être lié à un dossier). */
  protected readonly listeRoles = (Object.keys(LIBELLES_ROLES) as Role[]).filter((r) => r !== 'PATIENT');
  protected f = this.vide();

  constructor() {
    this.charger();
  }

  protected ouvrir(): void {
    this.f = this.vide();
    this.erreur.set('');
    this.formulaire.set(true);
  }

  protected creer(): void {
    if (!this.f.nom || !this.f.prenom || !this.f.email || this.f.motDePasse.length < 8) {
      this.erreur.set('Tous les champs sont obligatoires (mot de passe : 8 caractères minimum).');
      return;
    }
    this.service.creer(this.f).subscribe({
      next: () => {
        this.formulaire.set(false);
        this.charger();
      },
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  protected basculer(u: Utilisateur): void {
    this.service.basculerActif(u.id).subscribe(() => this.charger());
  }

  private vide() {
    return { nom: '', prenom: '', email: '', role: 'RECEPTIONNISTE' as Role, motDePasse: '' };
  }

  private charger(): void {
    forkJoin({ u: this.service.lister(), j: this.service.journal() }).subscribe((r) => {
      this.utilisateurs.set(r.u);
      this.journal.set(r.j);
    });
  }
}
