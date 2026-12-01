import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Demande, Echantillon, Resultat } from '../../core/models/models';
import { DemandeService } from '../../core/services/demande.service';
import { EchantillonService } from '../../core/services/echantillon.service';
import { ResultatService } from '../../core/services/resultat.service';
import { Badge } from '../../shared/ui';

/**
 * Tableau de bord du TECHNICIEN : échantillons à réceptionner et contrôler,
 * puis avancement de la saisie des résultats par demande.
 */
@Component({
  selector: 'app-tdb-technicien',
  imports: [RouterLink, DatePipe, Badge],
  styleUrl: './tdb.scss',
  template: `
    <div class="stats">
      <div class="carte stat stat--orange">
        <div class="stat__icone"><span class="icone">move_to_inbox</span></div>
        <div><div class="stat__libelle">À réceptionner</div><div class="stat__valeur">{{ compter('PRELEVE') }}</div></div>
      </div>
      <div class="carte stat">
        <div class="stat__icone"><span class="icone">fact_check</span></div>
        <div><div class="stat__libelle">À contrôler</div><div class="stat__valeur">{{ compter('RECEPTIONNE') }}</div></div>
      </div>
      <div class="carte stat stat--violet">
        <div class="stat__icone"><span class="icone">edit_note</span></div>
        <div><div class="stat__libelle">Résultats à saisir</div><div class="stat__valeur">{{ aSaisir() }}</div></div>
      </div>
      <div class="carte stat">
        <div class="stat__icone" style="background: var(--rouge-clair); color: var(--rouge)"><span class="icone">priority_high</span></div>
        <div><div class="stat__libelle">Urgences en cours</div><div class="stat__valeur">{{ urgences() }}</div></div>
      </div>
    </div>

    <div class="grille-2">
      <!-- ===== Échantillons à traiter ===== -->
      <section class="carte">
        <div class="carte__entete">
          <h2><span class="icone">science</span>Échantillons à traiter</h2>
          <a class="btn btn--primaire btn--petit" routerLink="/echantillons">Ouvrir</a>
        </div>
        @for (e of aTraiter(); track e.id) {
          <a class="tache" routerLink="/echantillons">
            <div class="tache__texte">
              <div class="mono gras">{{ e.identifiant }}</div>
              <div class="doux petit">{{ e.patientNom }} · prélevé à {{ e.datePrelevement | date: 'HH:mm' }}</div>
            </div>
            <app-badge [valeur]="e.typeEchantillon" />
            <app-badge [valeur]="e.statut" />
          </a>
        } @empty {
          <div class="vide"><span class="icone">inbox</span>Aucun échantillon en attente.</div>
        }
      </section>

      <!-- ===== Saisie des résultats par demande ===== -->
      <section class="carte">
        <div class="carte__entete">
          <h2><span class="icone">lab_research</span>Analyses en cours</h2>
          <a class="btn btn--primaire btn--petit" routerLink="/resultats">Saisir</a>
        </div>
        @for (a of avancement(); track a.demande.id) {
          <a class="tache" routerLink="/resultats">
            <div class="tache__texte">
              <div class="ligne entre">
                <span class="gras">{{ a.demande.patientNom }}</span>
                <span class="petit doux">{{ a.saisis }}/{{ a.total }} saisis</span>
              </div>
              <div class="doux petit mono">{{ a.demande.numero }}</div>
              <div class="barre mt"><span [style.width.%]="a.total ? (a.saisis / a.total) * 100 : 0"></span></div>
            </div>
            @if (a.demande.urgence) { <span class="puce-urgent"><span class="icone">priority_high</span></span> }
          </a>
        } @empty {
          <div class="vide"><span class="icone">task_alt</span>Aucune analyse en cours.</div>
        }
      </section>
    </div>
  `,
})
export class TdbTechnicien {
  private readonly demandeService = inject(DemandeService);
  private readonly echantillonService = inject(EchantillonService);
  private readonly resultatService = inject(ResultatService);

  private readonly demandes = signal<Demande[]>([]);
  private readonly echantillons = signal<Echantillon[]>([]);
  private readonly resultats = signal<Resultat[]>([]);

  protected readonly aTraiter = computed(() =>
    this.echantillons().filter((e) => e.statut === 'PRELEVE' || e.statut === 'RECEPTIONNE'),
  );
  protected readonly aSaisir = computed(() => this.resultats().filter((r) => r.valeur === null).length);
  protected readonly urgences = computed(
    () => this.demandes().filter((d) => d.urgence && ['PRELEVEE', 'EN_ANALYSE'].includes(d.statut)).length,
  );

  /** Pour chaque demande en analyse : nombre de résultats saisis / total. */
  protected readonly avancement = computed(() =>
    this.demandes()
      .filter((d) => d.statut === 'EN_ANALYSE')
      .map((d) => {
        const liste = this.resultats().filter((r) => r.demandeId === d.id);
        return { demande: d, total: liste.length, saisis: liste.filter((r) => r.valeur !== null).length };
      }),
  );

  constructor() {
    forkJoin({ d: this.demandeService.lister(), e: this.echantillonService.lister(), r: this.resultatService.lister() }).subscribe(
      (x) => {
        this.demandes.set(x.d);
        this.echantillons.set(x.e);
        this.resultats.set(x.r);
      },
    );
  }

  protected compter(statut: string): number {
    return this.echantillons().filter((e) => e.statut === statut).length;
  }
}
