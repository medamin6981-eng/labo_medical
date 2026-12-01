import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Demande, Echantillon, RendezVous } from '../../core/models/models';
import { DemandeService } from '../../core/services/demande.service';
import { EchantillonService } from '../../core/services/echantillon.service';
import { RendezVousService } from '../../core/services/rendez-vous.service';
import { aujourdhui } from '../../shared/libelles';
import { Avatar, Badge } from '../../shared/ui';

/**
 * Tableau de bord du PRÉLEVEUR : ce qu'il doit prélever maintenant
 * (urgences d'abord), sa tournée à domicile et les reprises après rejet (RG10).
 */
@Component({
  selector: 'app-tdb-preleveur',
  imports: [RouterLink, DatePipe, Avatar, Badge],
  styleUrl: './tdb.scss',
  template: `
    <div class="stats">
      <div class="carte stat stat--orange">
        <div class="stat__icone"><span class="icone">vaccines</span></div>
        <div><div class="stat__libelle">À prélever</div><div class="stat__valeur">{{ aPrelever().length }}</div></div>
      </div>
      <div class="carte stat">
        <div class="stat__icone" style="background: var(--rouge-clair); color: var(--rouge)"><span class="icone">priority_high</span></div>
        <div><div class="stat__libelle">Dont urgentes</div><div class="stat__valeur">{{ urgentes() }}</div></div>
      </div>
      <div class="carte stat stat--violet">
        <div class="stat__icone"><span class="icone">home_health</span></div>
        <div><div class="stat__libelle">Visites à domicile aujourd'hui</div><div class="stat__valeur">{{ tournee().length }}</div></div>
      </div>
      <div class="carte stat stat--teal">
        <div class="stat__icone"><span class="icone">science</span></div>
        <div><div class="stat__libelle">Prélèvements aujourd'hui</div><div class="stat__valeur">{{ prelevesAujourdhui().length }}</div></div>
      </div>
    </div>

    <div class="grille-principale">
      <!-- ===== File des prélèvements ===== -->
      <section class="carte">
        <div class="carte__entete">
          <h2><span class="icone">vaccines</span>Patients à prélever</h2>
          <a class="btn btn--primaire btn--petit" routerLink="/echantillons">Ouvrir les prélèvements</a>
        </div>
        @for (d of aPrelever(); track d.id) {
          <a class="tache" [routerLink]="['/demandes', d.id]">
            <app-avatar [nom]="d.patientNom" />
            <div class="tache__texte">
              <div class="gras">{{ d.patientNom }}</div>
              <div class="doux petit">{{ d.numero }} · {{ d.lignes.length }} examen(s) · depuis {{ d.dateCreation | date: 'HH:mm' }}</div>
            </div>
            @if (estReprise(d)) { <span class="badge badge--rouge">À reprélever</span> }
            @if (d.urgence) { <span class="puce-urgent"><span class="icone">priority_high</span>Urgent</span> }
            <span class="icone doux">chevron_right</span>
          </a>
        } @empty {
          <div class="vide"><span class="icone">task_alt</span>Aucun prélèvement en attente.</div>
        }
      </section>

      <div class="pile">
        <!-- ===== Tournée à domicile ===== -->
        <section class="carte">
          <div class="carte__entete"><h2><span class="icone">directions_car</span>Tournée à domicile</h2></div>
          @for (r of tournee(); track r.id) {
            <div class="tache">
              <div class="rdv__heure">{{ r.heureDebut }}</div>
              <div class="tache__texte">
                <div class="gras">{{ r.patientNom }}</div>
                <div class="adresse"><span class="icone" style="font-size:16px">location_on</span>{{ r.adresseDomicile }}</div>
              </div>
              <app-badge [valeur]="r.statut" />
            </div>
          } @empty {
            <div class="vide petit">Pas de visite à domicile aujourd'hui.</div>
          }
        </section>

        <!-- ===== Mes derniers prélèvements ===== -->
        <section class="carte">
          <div class="carte__entete"><h2><span class="icone">history</span>Derniers prélèvements</h2></div>
          @for (e of derniers(); track e.id) {
            <div class="ligne entre tache">
              <div class="tache__texte">
                <div class="mono gras">{{ e.identifiant }}</div>
                <div class="doux petit">{{ e.patientNom }} · {{ e.datePrelevement | date: 'dd/MM HH:mm' }}</div>
              </div>
              <app-badge [valeur]="e.statut" />
            </div>
          }
        </section>
      </div>
    </div>
  `,
})
export class TdbPreleveur {
  private readonly demandeService = inject(DemandeService);
  private readonly echantillonService = inject(EchantillonService);
  private readonly rdvService = inject(RendezVousService);

  private readonly demandes = signal<Demande[]>([]);
  private readonly echantillons = signal<Echantillon[]>([]);
  private readonly rendezVous = signal<RendezVous[]>([]);

  /** Demandes créées, ou dont tous les échantillons ont été rejetés (RG10). Urgentes en tête. */
  protected readonly aPrelever = computed(() =>
    this.demandes()
      .filter((d) => d.statut === 'CREEE' || this.estReprise(d))
      .sort((a, b) => Number(b.urgence) - Number(a.urgence)),
  );
  protected readonly urgentes = computed(() => this.aPrelever().filter((d) => d.urgence).length);

  protected readonly tournee = computed(() =>
    this.rendezVous()
      .filter((r) => r.date === aujourdhui() && r.lieu === 'DOMICILE' && r.statut !== 'ANNULE')
      .sort((a, b) => a.heureDebut.localeCompare(b.heureDebut)),
  );

  protected readonly prelevesAujourdhui = computed(() =>
    this.echantillons().filter((e) => e.datePrelevement.startsWith(aujourdhui())),
  );
  protected readonly derniers = computed(() => this.echantillons().slice(0, 5));

  constructor() {
    forkJoin({ d: this.demandeService.lister(), e: this.echantillonService.lister(), r: this.rdvService.lister() }).subscribe(
      (x) => {
        this.demandes.set(x.d);
        this.echantillons.set(x.e);
        this.rendezVous.set(x.r);
      },
    );
  }

  /** Demande « Prélevée » mais sans échantillon valable : il faut reprélever. */
  protected estReprise(d: Demande): boolean {
    if (d.statut !== 'PRELEVEE') return false;
    return !this.echantillons().some((e) => e.demandeId === d.id && e.statut !== 'REJETE');
  }
}
