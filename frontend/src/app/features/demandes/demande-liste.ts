import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ORDRE_STATUTS_DEMANDE, StatutDemande } from '../../core/models/enums';
import { Demande } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';
import { DemandeService } from '../../core/services/demande.service';
import { LIBELLES } from '../../shared/libelles';
import { Avatar, Badge, FcfaPipe } from '../../shared/ui';

/** M4 – Liste des demandes avec onglets par statut (maquette « Sadax – Manage Orders »). */
@Component({
  selector: 'app-demande-liste',
  imports: [FormsModule, RouterLink, DatePipe, Avatar, Badge, FcfaPipe],
  template: `
    <div class="page">
      <div class="page-entete">
        <div>
          <h1>Demandes d'analyses</h1>
          <p>Prescriptions, montants et suivi du statut (Créée → Remise).</p>
        </div>
        @if (auth.aLeRole('RECEPTIONNISTE')) {
          <a class="btn btn--primaire" routerLink="/demandes/nouvelle"><span class="icone">add</span>Nouvelle demande</a>
        }
      </div>

      <div class="onglets">
        <button class="onglet" [class.actif]="statut() === null" (click)="statut.set(null)">
          Toutes<span class="compteur">{{ demandes().length }}</span>
        </button>
        @for (s of statuts; track s) {
          <button class="onglet" [class.actif]="statut() === s" (click)="statut.set(s)">
            {{ libelle(s) }}<span class="compteur">{{ compter(s) }}</span>
          </button>
        }
      </div>

      <section class="carte carte--sans-marge">
        <div class="carte__entete">
          <div class="recherche">
            <span class="icone">search</span>
            <input placeholder="N° de demande, patient ou médecin…" [ngModel]="recherche()" (ngModelChange)="recherche.set($event)" />
          </div>
          <label class="case"><input type="checkbox" [ngModel]="urgentesSeules()" (ngModelChange)="urgentesSeules.set($event)" />Urgentes seulement</label>
        </div>
        <div class="tableau-conteneur mt">
          <table class="tableau">
            <thead>
              <tr><th>N° demande</th><th>Patient</th><th>Date</th><th>Examens</th><th>Montant</th><th>Part patient</th><th>Statut</th></tr>
            </thead>
            <tbody>
              @for (d of affichees(); track d.id) {
                <tr class="cliquable" [class.ligne--alerte]="d.urgence" [routerLink]="['/demandes', d.id]">
                  <td>
                    <div class="mono lien-ligne">{{ d.numero }}</div>
                    @if (d.urgence) { <span class="puce-urgent"><span class="icone">priority_high</span>Urgent</span> }
                  </td>
                  <td>
                    <div class="personne">
                      <app-avatar [nom]="d.patientNom" [petit]="true" />
                      <div>
                        <div class="personne__nom">{{ d.patientNom }}</div>
                        <div class="personne__sous">{{ d.medecinPrescripteur }}</div>
                      </div>
                    </div>
                  </td>
                  <td>{{ d.dateCreation | date: 'dd/MM/yyyy HH:mm' }}</td>
                  <td class="mono">{{ codes(d) }}</td>
                  <td>{{ d.montantTotal | fcfa }}</td>
                  <td class="gras">{{ d.partPatient | fcfa }}</td>
                  <td><app-badge [valeur]="d.statut" /></td>
                </tr>
              } @empty {
                <tr><td colspan="7"><div class="vide"><span class="icone">assignment</span>Aucune demande.</div></td></tr>
              }
            </tbody>
          </table>
        </div>
      </section>
    </div>
  `,
})
export class DemandeListe {
  private readonly demandeService = inject(DemandeService);
  protected readonly auth = inject(AuthService);

  protected readonly demandes = signal<Demande[]>([]);
  protected readonly statut = signal<StatutDemande | null>(null);
  protected readonly recherche = signal('');
  protected readonly urgentesSeules = signal(false);
  protected readonly statuts = ORDRE_STATUTS_DEMANDE;

  protected readonly affichees = computed(() => {
    const q = this.recherche().trim().toLowerCase();
    return this.demandes()
      .filter((d) => this.statut() === null || d.statut === this.statut())
      .filter((d) => !this.urgentesSeules() || d.urgence)
      .filter((d) => !q || `${d.numero} ${d.patientNom} ${d.medecinPrescripteur}`.toLowerCase().includes(q));
  });

  constructor() {
    this.demandeService.lister().subscribe((l) => this.demandes.set(l));
  }

  protected libelle(s: StatutDemande): string {
    return LIBELLES[s].libelle;
  }
  protected compter(s: StatutDemande): number {
    return this.demandes().filter((d) => d.statut === s).length;
  }
  protected codes(d: Demande): string {
    return d.lignes.map((l) => l.examenCode).join(' · ');
  }
}
