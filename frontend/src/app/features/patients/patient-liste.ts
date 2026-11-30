import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Patient } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';
import { PatientService } from '../../core/services/patient.service';
import { calculerAge } from '../../shared/libelles';
import { Avatar, Badge } from '../../shared/ui';
import { PatientFormulaire } from './patient-formulaire';

type Filtre = 'TOUS' | 'ACTIFS' | 'INACTIFS';

/** M2 – Liste des patients (maquettes « Sadax » / « Studio 813 »). */
@Component({
  selector: 'app-patient-liste',
  imports: [FormsModule, RouterLink, Avatar, Badge, PatientFormulaire],
  template: `
    <div class="page">
      <div class="page-entete">
        <div>
          <h1>Patients</h1>
          <p>Dossiers patients, recherche et historique des analyses.</p>
        </div>
        @if (auth.aLeRole('RECEPTIONNISTE')) {
          <button class="btn btn--primaire" (click)="formulaireOuvert.set(true)">
            <span class="icone">person_add</span>Nouveau patient
          </button>
        }
      </div>

      <div class="onglets">
        @for (o of onglets; track o.cle) {
          <button class="onglet" [class.actif]="filtre() === o.cle" (click)="filtre.set(o.cle)">
            {{ o.libelle }}<span class="compteur">{{ compter(o.cle) }}</span>
          </button>
        }
      </div>

      <section class="carte carte--sans-marge">
        <div class="carte__entete">
          <div class="recherche">
            <span class="icone">search</span>
            <input placeholder="Nom, n° de dossier ou téléphone…" [ngModel]="recherche()" (ngModelChange)="recherche.set($event)" />
          </div>
          <span class="doux petit">{{ affiches().length }} patient(s)</span>
        </div>

        <div class="tableau-conteneur mt">
          <table class="tableau">
            <thead>
              <tr>
                <th>Patient</th><th>N° de dossier</th><th>Âge / Sexe</th><th>Téléphone</th>
                <th>Assurance</th><th>Statut</th><th></th>
              </tr>
            </thead>
            <tbody>
              @for (p of affiches(); track p.id) {
                <tr class="cliquable" (click)="ouvrir(p)">
                  <td>
                    <div class="personne">
                      <app-avatar [nom]="p.nom + ' ' + p.prenom" />
                      <div>
                        <div class="personne__nom">{{ p.nom }} {{ p.prenom }}</div>
                        <div class="personne__sous">{{ p.adresse }}</div>
                      </div>
                    </div>
                  </td>
                  <td><a class="lien-ligne mono" [routerLink]="['/patients', p.id]">{{ p.numeroDossier }}</a></td>
                  <td>{{ age(p.dateNaissance) }} ans · {{ p.sexe === 'M' ? 'Homme' : 'Femme' }}</td>
                  <td>{{ p.telephone }}</td>
                  <td>
                    @if (p.affiliation; as a) {
                      <div class="gras">{{ a.assuranceNom }}</div>
                      <div class="doux petit">{{ a.tauxCouverture * 100 }} % pris en charge</div>
                    } @else { <span class="doux">—</span> }
                  </td>
                  <td><app-badge [valeur]="p.actif ? 'ACTIF' : 'INACTIF'" /></td>
                  <td class="droite"><span class="icone doux">chevron_right</span></td>
                </tr>
              } @empty {
                <tr><td colspan="7"><div class="vide"><span class="icone">person_search</span>Aucun patient trouvé.</div></td></tr>
              }
            </tbody>
          </table>
        </div>
      </section>
    </div>

    @if (formulaireOuvert()) {
      <app-patient-formulaire (ferme)="formulaireOuvert.set(false)" (enregistre)="apresCreation($event)" />
    }
  `,
})
export class PatientListe {
  private readonly patientService = inject(PatientService);
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);

  protected readonly patients = signal<Patient[]>([]);
  protected readonly recherche = signal('');
  protected readonly filtre = signal<Filtre>('TOUS');
  protected readonly formulaireOuvert = signal(false);
  protected readonly age = calculerAge;

  protected readonly onglets: { cle: Filtre; libelle: string }[] = [
    { cle: 'TOUS', libelle: 'Tous' },
    { cle: 'ACTIFS', libelle: 'Actifs' },
    { cle: 'INACTIFS', libelle: 'Désactivés' },
  ];

  /** Filtrage côté écran (recherche + onglet). Le back-end accepte aussi ?recherche=. */
  protected readonly affiches = computed(() => {
    const q = this.recherche().trim().toLowerCase();
    return this.patients()
      .filter((p) => this.correspondFiltre(p, this.filtre()))
      .filter((p) => !q || `${p.nom} ${p.prenom} ${p.numeroDossier} ${p.telephone}`.toLowerCase().includes(q));
  });

  constructor() {
    this.charger();
  }

  protected compter(f: Filtre): number {
    return this.patients().filter((p) => this.correspondFiltre(p, f)).length;
  }

  protected ouvrir(p: Patient): void {
    this.router.navigate(['/patients', p.id]);
  }

  protected apresCreation(p: Patient): void {
    this.formulaireOuvert.set(false);
    this.router.navigate(['/patients', p.id]);
  }

  private correspondFiltre(p: Patient, f: Filtre): boolean {
    return f === 'TOUS' || (f === 'ACTIFS' ? p.actif : !p.actif);
  }

  private charger(): void {
    this.patientService.lister().subscribe((l) => this.patients.set(l));
  }
}
