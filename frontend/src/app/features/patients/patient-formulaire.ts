import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { messageErreur } from '../../core/api/api.service';
import { Assurance, Patient, PatientRequest } from '../../core/models/models';
import { AssuranceService } from '../../core/services/autres.service';
import { PatientService } from '../../core/services/patient.service';

/**
 * Formulaire patient (création ou modification), affiché dans une fenêtre.
 *   <app-patient-formulaire (enregistre)="…" (ferme)="…" />           → création
 *   <app-patient-formulaire [patient]="p" (enregistre)="…" … />       → modification
 */
@Component({
  selector: 'app-patient-formulaire',
  imports: [FormsModule],
  template: `
    <div class="modale-fond" (click)="ferme.emit()">
      <form class="modale" (click)="$event.stopPropagation()" (ngSubmit)="enregistrer()">
        <h2>{{ patient() ? 'Modifier le patient' : 'Nouveau patient' }}</h2>

        <div class="formulaire">
          <div class="champ"><label>Nom *</label><input name="nom" [(ngModel)]="f.nom" required /></div>
          <div class="champ"><label>Prénom *</label><input name="prenom" [(ngModel)]="f.prenom" required /></div>
          <div class="champ">
            <label>Sexe *</label>
            <select name="sexe" [(ngModel)]="f.sexe">
              <option value="M">Masculin</option>
              <option value="F">Féminin</option>
            </select>
          </div>
          <div class="champ"><label>Date de naissance *</label><input name="dn" type="date" [(ngModel)]="f.dateNaissance" /></div>
          <div class="champ"><label>Téléphone *</label><input name="tel" [(ngModel)]="f.telephone" placeholder="+237 6xx xx xx xx" /></div>
          <div class="champ"><label>Adresse</label><input name="adr" [(ngModel)]="f.adresse" placeholder="Quartier, ville" /></div>

          <div class="champ">
            <label>Assurance (M10)</label>
            <select name="conv" [(ngModel)]="f.conventionId">
              <option [ngValue]="undefined">Aucune assurance</option>
              @for (a of assurances(); track a.id) {
                <optgroup [label]="a.nom">
                  @for (c of a.conventions; track c.id) {
                    <option [ngValue]="c.id">{{ c.libelle }} – {{ c.tauxCouverture * 100 }} %</option>
                  }
                </optgroup>
              }
            </select>
          </div>
          <div class="champ">
            <label>N° d'adhérent</label>
            <input name="adh" [(ngModel)]="f.numeroAdherent" [disabled]="!f.conventionId" />
          </div>
        </div>

        @if (!patient()) {
          <p class="doux petit">Le numéro de dossier est généré automatiquement (RG1).</p>
        }
        @if (erreur()) {
          <div class="alerte alerte--erreur mt"><span class="icone">error</span>{{ erreur() }}</div>
        }

        <div class="modale__pied">
          <button type="button" class="btn" (click)="ferme.emit()">Annuler</button>
          <button type="submit" class="btn btn--primaire" [disabled]="enCours()">Enregistrer</button>
        </div>
      </form>
    </div>
  `,
})
export class PatientFormulaire implements OnInit {
  private readonly patientService = inject(PatientService);
  private readonly assuranceService = inject(AssuranceService);

  /** Patient à modifier (absent = création). */
  readonly patient = input<Patient | null>(null);
  readonly enregistre = output<Patient>();
  readonly ferme = output<void>();

  protected readonly assurances = signal<Assurance[]>([]);
  protected readonly erreur = signal('');
  protected readonly enCours = signal(false);

  protected f: PatientRequest = {
    nom: '', prenom: '', sexe: 'M', dateNaissance: '', telephone: '', adresse: '',
    conventionId: undefined, numeroAdherent: '',
  };

  ngOnInit(): void {
    this.assuranceService.lister().subscribe((a) => this.assurances.set(a));
    const p = this.patient();
    if (p) {
      this.f = {
        nom: p.nom, prenom: p.prenom, sexe: p.sexe, dateNaissance: p.dateNaissance,
        telephone: p.telephone, adresse: p.adresse,
        conventionId: p.affiliation?.conventionId, numeroAdherent: p.affiliation?.numeroAdherent ?? '',
      };
    }
  }

  protected enregistrer(): void {
    if (!this.f.nom || !this.f.prenom || !this.f.dateNaissance || !this.f.telephone) {
      this.erreur.set('Les champs marqués * sont obligatoires.');
      return;
    }
    this.enCours.set(true);
    const p = this.patient();
    const requete = p ? this.patientService.modifier(p.id, this.f) : this.patientService.creer(this.f);
    requete.subscribe({
      next: (res) => this.enregistre.emit(res),
      error: (e) => {
        this.erreur.set(messageErreur(e));
        this.enCours.set(false);
      },
    });
  }
}
