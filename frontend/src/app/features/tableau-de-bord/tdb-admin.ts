import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ORDRE_STATUTS_DEMANDE, Role } from '../../core/models/enums';
import { Assurance, Demande, Examen, JournalAudit, Utilisateur } from '../../core/models/models';
import { AssuranceService, UtilisateurService } from '../../core/services/autres.service';
import { CatalogueService } from '../../core/services/catalogue.service';
import { DemandeService } from '../../core/services/demande.service';
import { LIBELLES, LIBELLES_ROLES } from '../../shared/libelles';
import { FcfaPipe } from '../../shared/ui';

/**
 * Tableau de bord de l'ADMINISTRATEUR : supervision du laboratoire
 * (comptes, catalogue, assurances, activité globale) et journal d'audit.
 */
@Component({
  selector: 'app-tdb-admin',
  imports: [RouterLink, DatePipe, FcfaPipe],
  styleUrl: './tdb.scss',
  template: `
    <div class="raccourcis">
      <a class="btn btn--primaire" routerLink="/utilisateurs"><span class="icone">person_add</span>Gérer les comptes</a>
      <a class="btn" routerLink="/catalogue"><span class="icone">menu_book</span>Catalogue</a>
      <a class="btn" routerLink="/assurances"><span class="icone">health_and_safety</span>Assurances</a>
    </div>

    <div class="stats">
      <div class="carte stat">
        <div class="stat__icone"><span class="icone">manage_accounts</span></div>
        <div><div class="stat__libelle">Comptes actifs</div><div class="stat__valeur">{{ comptesActifs() }} <span class="doux petit">/ {{ utilisateurs().length }}</span></div></div>
      </div>
      <div class="carte stat stat--teal">
        <div class="stat__icone"><span class="icone">menu_book</span></div>
        <div><div class="stat__libelle">Examens actifs</div><div class="stat__valeur">{{ examensActifs() }}</div></div>
      </div>
      <div class="carte stat stat--violet">
        <div class="stat__icone"><span class="icone">health_and_safety</span></div>
        <div><div class="stat__libelle">Conventions d'assurance</div><div class="stat__valeur">{{ conventions() }}</div></div>
      </div>
      <div class="carte stat stat--vert">
        <div class="stat__icone"><span class="icone">payments</span></div>
        <div><div class="stat__libelle">Chiffre d'affaires total</div><div class="stat__valeur" style="font-size:20px">{{ chiffreAffaires() | fcfa }}</div></div>
      </div>
    </div>

    <div class="grille-principale">
      <div class="pile">
        <!-- ===== Activité par statut (RG4) ===== -->
        <section class="carte">
          <div class="carte__entete"><h2><span class="icone">bar_chart</span>Demandes par statut</h2><span class="doux petit">{{ demandes().length }} au total</span></div>
          <div class="statuts">
            @for (s of parStatut(); track s.libelle) {
              <div class="statut">
                <span class="statut__nom">{{ s.libelle }}</span>
                <div class="barre"><span [style.width.%]="s.pct"></span></div>
                <span class="gras">{{ s.nb }}</span>
              </div>
            }
          </div>
        </section>

        <!-- ===== Journal d'audit ===== -->
        <section class="carte carte--sans-marge">
          <div class="carte__entete">
            <h2><span class="icone">policy</span>Dernières actions (journal d'audit)</h2>
            <a class="btn btn--petit" routerLink="/utilisateurs">Tout voir</a>
          </div>
          <table class="tableau mt">
            <tbody>
              @for (j of journal(); track j.id) {
                <tr>
                  <td class="doux">{{ j.dateAction | date: 'dd/MM HH:mm' }}</td>
                  <td>{{ j.utilisateurNom }}</td>
                  <td><span class="mono petit gras">{{ j.action }}</span></td>
                  <td class="doux">{{ j.details }}</td>
                </tr>
              }
            </tbody>
          </table>
        </section>
      </div>

      <!-- ===== Comptes par rôle ===== -->
      <section class="carte">
        <div class="carte__entete"><h2><span class="icone">groups</span>Comptes par rôle</h2></div>
        @for (r of parRole(); track r.role) {
          <div class="tache">
            <span class="icone doux">{{ r.icone }}</span>
            <div class="tache__texte gras">{{ r.libelle }}</div>
            <span class="badge badge--bleu">{{ r.nb }}</span>
          </div>
        }
      </section>
    </div>
  `,
  styles: `
    .statuts { display: grid; gap: 12px; }
    .statut { display: grid; grid-template-columns: 130px 1fr 30px; align-items: center; gap: 12px; }
    .statut__nom { font-size: 13px; color: var(--texte-doux); }
  `,
})
export class TdbAdmin {
  private readonly utilisateurService = inject(UtilisateurService);
  private readonly catalogue = inject(CatalogueService);
  private readonly assuranceService = inject(AssuranceService);
  private readonly demandeService = inject(DemandeService);

  protected readonly utilisateurs = signal<Utilisateur[]>([]);
  protected readonly demandes = signal<Demande[]>([]);
  private readonly examens = signal<Examen[]>([]);
  private readonly assurances = signal<Assurance[]>([]);
  protected readonly journal = signal<JournalAudit[]>([]);

  protected readonly comptesActifs = computed(() => this.utilisateurs().filter((u) => u.actif).length);
  protected readonly examensActifs = computed(() => this.examens().filter((e) => e.actif).length);
  protected readonly conventions = computed(() => this.assurances().reduce((s, a) => s + a.conventions.length, 0));
  protected readonly chiffreAffaires = computed(() => this.demandes().reduce((s, d) => s + d.montantTotal, 0));

  protected readonly parStatut = computed(() => {
    const total = this.demandes().length || 1;
    return ORDRE_STATUTS_DEMANDE.map((s) => {
      const nb = this.demandes().filter((d) => d.statut === s).length;
      return { libelle: LIBELLES[s].libelle, nb, pct: (nb / total) * 100 };
    });
  });

  protected readonly parRole = computed(() => {
    const icones: Record<Role, string> = {
      ADMIN: 'admin_panel_settings', RECEPTIONNISTE: 'support_agent', PRELEVEUR: 'vaccines',
      TECHNICIEN: 'biotech', BIOLOGISTE: 'clinical_notes', PATIENT: 'person',
    };
    return (Object.keys(LIBELLES_ROLES) as Role[]).map((role) => ({
      role, libelle: LIBELLES_ROLES[role], icone: icones[role],
      nb: this.utilisateurs().filter((u) => u.role === role).length,
    }));
  });

  constructor() {
    forkJoin({
      u: this.utilisateurService.lister(),
      j: this.utilisateurService.journal(),
      e: this.catalogue.examens(),
      a: this.assuranceService.lister(),
      d: this.demandeService.lister(),
    }).subscribe((x) => {
      this.utilisateurs.set(x.u);
      this.journal.set(x.j.slice(0, 8));
      this.examens.set(x.e);
      this.assurances.set(x.a);
      this.demandes.set(x.d);
    });
  }
}
