import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { messageErreur } from '../../core/api/api.service';
import { Assurance } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';
import { AssuranceService } from '../../core/services/autres.service';
import { FcfaPipe } from '../../shared/ui';

/**
 * M10 – Assurances et conventions (taux de couverture, plafond).
 * Ces valeurs servent au calcul RG11 : part assurance = montant × taux, plafonnée.
 */
@Component({
  selector: 'app-assurances',
  imports: [FormsModule, FcfaPipe],
  template: `
    <div class="page">
      <div class="page-entete">
        <div>
          <h1>Assurances et conventions</h1>
          <p>Part assurance = montant × taux de couverture, dans la limite du plafond (RG11).</p>
        </div>
        @if (auth.aLeRole('ADMIN')) {
          <button class="btn btn--primaire" (click)="nouvelleAssurance.set(true)"><span class="icone">add</span>Nouvelle assurance</button>
        }
      </div>

      @if (erreur()) { <div class="alerte alerte--erreur"><span class="icone">error</span>{{ erreur() }}</div> }

      <div class="grille-3">
        @for (a of assurances(); track a.id) {
          <section class="carte">
            <div class="carte__entete">
              <div class="ligne">
                <span class="logo-assurance"><span class="icone">health_and_safety</span></span>
                <div>
                  <h3>{{ a.nom }}</h3>
                  <div class="doux petit">{{ a.contact }}</div>
                </div>
              </div>
            </div>
            @for (c of a.conventions; track c.id) {
              <div class="convention">
                <div>
                  <div class="gras">{{ c.libelle }}</div>
                  <div class="doux petit">Plafond : {{ c.plafond | fcfa }}</div>
                </div>
                <div class="taux">{{ c.tauxCouverture * 100 }} %</div>
              </div>
            } @empty { <div class="vide petit">Aucune convention.</div> }
            @if (auth.aLeRole('ADMIN')) {
              <button class="btn btn--petit btn--bloc mt" (click)="ouvrirConvention(a)"><span class="icone">add</span>Ajouter une convention</button>
            }
          </section>
        }
      </div>
    </div>

    @if (nouvelleAssurance()) {
      <div class="modale-fond" (click)="nouvelleAssurance.set(false)">
        <form class="modale" (click)="$event.stopPropagation()" (ngSubmit)="creerAssurance()">
          <h2>Nouvelle assurance</h2>
          <div class="formulaire">
            <div class="champ pleine"><label>Nom *</label><input name="nom" [(ngModel)]="fa.nom" /></div>
            <div class="champ pleine"><label>Contact</label><input name="contact" [(ngModel)]="fa.contact" /></div>
          </div>
          <div class="modale__pied">
            <button type="button" class="btn" (click)="nouvelleAssurance.set(false)">Annuler</button>
            <button type="submit" class="btn btn--primaire" [disabled]="!fa.nom">Créer</button>
          </div>
        </form>
      </div>
    }

    @if (pourConvention(); as a) {
      <div class="modale-fond" (click)="pourConvention.set(null)">
        <form class="modale" (click)="$event.stopPropagation()" (ngSubmit)="creerConvention(a)">
          <h2>Convention – {{ a.nom }}</h2>
          <div class="formulaire">
            <div class="champ pleine"><label>Libellé *</label><input name="lib" [(ngModel)]="fc.libelle" /></div>
            <div class="champ"><label>Taux de couverture (%) *</label><input name="taux" type="number" min="0" max="100" [(ngModel)]="fc.taux" /></div>
            <div class="champ"><label>Plafond (FCFA) *</label><input name="plafond" type="number" min="0" [(ngModel)]="fc.plafond" /></div>
          </div>
          <div class="modale__pied">
            <button type="button" class="btn" (click)="pourConvention.set(null)">Annuler</button>
            <button type="submit" class="btn btn--primaire" [disabled]="!fc.libelle">Ajouter</button>
          </div>
        </form>
      </div>
    }
  `,
  styles: `
    .logo-assurance { width: 42px; height: 42px; border-radius: 12px; display: grid; place-items: center;
      background: var(--teal-clair); color: var(--teal); }
    .convention { display: flex; justify-content: space-between; align-items: center; padding: 12px 0;
      border-top: 1px solid var(--bordure); }
    .taux { font-size: 20px; font-weight: 800; color: var(--teal); }
  `,
})
export class Assurances {
  private readonly assuranceService = inject(AssuranceService);
  protected readonly auth = inject(AuthService);

  protected readonly assurances = signal<Assurance[]>([]);
  protected readonly nouvelleAssurance = signal(false);
  protected readonly pourConvention = signal<Assurance | null>(null);
  protected readonly erreur = signal('');
  protected fa = { nom: '', contact: '' };
  protected fc = { libelle: '', taux: 80, plafond: 50000 };

  constructor() {
    this.charger();
  }

  protected creerAssurance(): void {
    this.assuranceService.creer(this.fa.nom, this.fa.contact).subscribe({
      next: () => {
        this.nouvelleAssurance.set(false);
        this.fa = { nom: '', contact: '' };
        this.charger();
      },
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  protected ouvrirConvention(a: Assurance): void {
    this.fc = { libelle: '', taux: 80, plafond: 50000 };
    this.pourConvention.set(a);
  }

  protected creerConvention(a: Assurance): void {
    this.assuranceService
      .creerConvention({ assuranceId: a.id, libelle: this.fc.libelle, tauxCouverture: this.fc.taux / 100, plafond: this.fc.plafond })
      .subscribe({
        next: () => {
          this.pourConvention.set(null);
          this.charger();
        },
        error: (e) => this.erreur.set(messageErreur(e)),
      });
  }

  private charger(): void {
    this.assuranceService.lister().subscribe((l) => this.assurances.set(l));
  }
}
