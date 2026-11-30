import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Demande, Resultat } from '../../core/models/models';
import { DemandeService } from '../../core/services/demande.service';
import { ResultatService } from '../../core/services/resultat.service';
import { aujourdhui } from '../../shared/libelles';
import { Avatar, Badge } from '../../shared/ui';

/**
 * Tableau de bord du BIOLOGISTE : demandes dont les résultats attendent sa
 * validation (RG5), valeurs anormales à surveiller (RG8) et comptes rendus prêts.
 */
@Component({
  selector: 'app-tdb-biologiste',
  imports: [RouterLink, DatePipe, Avatar, Badge],
  styleUrl: './tdb.scss',
  template: `
    <div class="stats">
      <div class="carte stat stat--violet">
        <div class="stat__icone"><span class="icone">pending_actions</span></div>
        <div><div class="stat__libelle">Résultats à valider</div><div class="stat__valeur">{{ aValider().length }}</div></div>
      </div>
      <div class="carte stat">
        <div class="stat__icone" style="background: var(--rouge-clair); color: var(--rouge)"><span class="icone">warning</span></div>
        <div><div class="stat__libelle">Valeurs anormales à revoir</div><div class="stat__valeur">{{ anormaux().length }}</div></div>
      </div>
      <div class="carte stat stat--vert">
        <div class="stat__icone"><span class="icone">verified</span></div>
        <div><div class="stat__libelle">Validés aujourd'hui</div><div class="stat__valeur">{{ validesAujourdhui() }}</div></div>
      </div>
      <div class="carte stat stat--teal">
        <div class="stat__icone"><span class="icone">picture_as_pdf</span></div>
        <div><div class="stat__libelle">Comptes rendus prêts</div><div class="stat__valeur">{{ comptesRendus().length }}</div></div>
      </div>
    </div>

    <div class="grille-principale">
      <div class="pile">
        <!-- ===== Demandes à valider ===== -->
        <section class="carte">
          <div class="carte__entete">
            <h2><span class="icone">fact_check</span>Demandes à valider</h2>
            <a class="btn btn--primaire btn--petit" routerLink="/resultats">Valider</a>
          </div>
          @for (d of demandesAValider(); track d.demande.id) {
            <a class="tache" routerLink="/resultats">
              <app-avatar [nom]="d.demande.patientNom" />
              <div class="tache__texte">
                <div class="gras">{{ d.demande.patientNom }}</div>
                <div class="doux petit">{{ d.demande.numero }} · {{ d.nb }} résultat(s) saisi(s)</div>
              </div>
              @if (d.anormaux) { <span class="badge badge--rouge">{{ d.anormaux }} anormal(aux)</span> }
              @if (d.demande.urgence) { <span class="puce-urgent"><span class="icone">priority_high</span>Urgent</span> }
            </a>
          } @empty {
            <div class="vide"><span class="icone">task_alt</span>Rien à valider pour le moment.</div>
          }
        </section>

        <!-- ===== Valeurs anormales ===== -->
        <section class="carte carte--sans-marge">
          <div class="carte__entete"><h2><span class="icone">monitor_heart</span>Valeurs hors normes en attente</h2></div>
          <table class="tableau mt">
            <thead><tr><th>Patient</th><th>Examen</th><th>Valeur</th><th>Référence</th><th></th></tr></thead>
            <tbody>
              @for (r of anormaux(); track r.id) {
                <tr>
                  <td>{{ r.patientNom }}</td>
                  <td><span class="mono gras">{{ r.examenCode }}</span> {{ r.examenLibelle }}</td>
                  <td class="gras">{{ r.valeur }} {{ r.unite }}</td>
                  <td class="doux">{{ r.valeurMin }} – {{ r.valeurMax }}</td>
                  <td>@if (r.indicateur) { <app-badge [valeur]="r.indicateur" /> }</td>
                </tr>
              } @empty {
                <tr><td colspan="5"><div class="vide petit">Aucune valeur anormale en attente.</div></td></tr>
              }
            </tbody>
          </table>
        </section>
      </div>

      <!-- ===== Comptes rendus prêts ===== -->
      <section class="carte">
        <div class="carte__entete"><h2><span class="icone">description</span>Comptes rendus</h2></div>
        @for (d of comptesRendus(); track d.id) {
          <a class="tache" [routerLink]="['/demandes', d.id, 'compte-rendu']">
            <span class="icone" style="color: var(--rouge)">picture_as_pdf</span>
            <div class="tache__texte">
              <div class="gras">{{ d.patientNom }}</div>
              <div class="doux petit">{{ d.numero }} · {{ d.dateCreation | date: 'dd/MM' }}</div>
            </div>
            <app-badge [valeur]="d.statut" />
          </a>
        } @empty {
          <div class="vide petit">Aucun compte rendu.</div>
        }
      </section>
    </div>
  `,
})
export class TdbBiologiste {
  private readonly demandeService = inject(DemandeService);
  private readonly resultatService = inject(ResultatService);

  private readonly demandes = signal<Demande[]>([]);
  private readonly resultats = signal<Resultat[]>([]);

  /** Résultats saisis par le technicien mais pas encore validés. */
  protected readonly aValider = computed(() => this.resultats().filter((r) => r.valeur !== null && !r.verrouille));
  protected readonly anormaux = computed(() => this.aValider().filter((r) => r.indicateur && r.indicateur !== 'NORMAL'));
  protected readonly validesAujourdhui = computed(
    () => this.resultats().filter((r) => r.verrouille && r.dateValidation?.startsWith(aujourdhui())).length,
  );
  protected readonly comptesRendus = computed(() =>
    this.demandes().filter((d) => d.statut === 'VALIDEE' || d.statut === 'REMISE'),
  );

  /** Regroupe les résultats à valider par demande. */
  protected readonly demandesAValider = computed(() => {
    const ids = [...new Set(this.aValider().map((r) => r.demandeId))];
    return ids
      .map((id) => {
        const liste = this.aValider().filter((r) => r.demandeId === id);
        return {
          demande: this.demandes().find((d) => d.id === id)!,
          nb: liste.length,
          anormaux: liste.filter((r) => r.indicateur && r.indicateur !== 'NORMAL').length,
        };
      })
      .filter((x) => x.demande)
      .sort((a, b) => Number(b.demande.urgence) - Number(a.demande.urgence));
  });

  constructor() {
    forkJoin({ d: this.demandeService.lister(), r: this.resultatService.lister() }).subscribe((x) => {
      this.demandes.set(x.d);
      this.resultats.set(x.r);
    });
  }
}
