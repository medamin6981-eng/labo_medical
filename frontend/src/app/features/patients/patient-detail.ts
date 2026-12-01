import { DatePipe } from '@angular/common';
import { Component, effect, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { messageErreur } from '../../core/api/api.service';
import { Demande, Patient, RendezVous } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';
import { PatientService } from '../../core/services/patient.service';
import { calculerAge } from '../../shared/libelles';
import { Avatar, Badge, FcfaPipe } from '../../shared/ui';
import { PatientFormulaire } from './patient-formulaire';

/** M2 – Fiche patient (maquettes « Dentalica » / « ProvoHeal »). */
@Component({
  selector: 'app-patient-detail',
  imports: [RouterLink, FormsModule, DatePipe, Avatar, Badge, FcfaPipe, PatientFormulaire],
  templateUrl: './patient-detail.html',
  styleUrl: './patient-detail.scss',
})
export class PatientDetail {
  private readonly patientService = inject(PatientService);
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);

  /** Paramètre « :id » de l'URL /patients/:id */
  readonly id = input.required<string>();

  protected readonly patient = signal<Patient | null>(null);
  protected readonly demandes = signal<Demande[]>([]);
  protected readonly rendezVous = signal<RendezVous[]>([]);
  protected readonly formulaireOuvert = signal(false);
  protected readonly age = calculerAge;
  /** Ouverture du compte portail (M9). */
  protected readonly compteOuvert = signal(false);
  protected readonly erreurCompte = signal('');
  protected compte = { email: '', motDePasse: '' };

  constructor() {
    // Recharge la fiche à chaque changement d'id dans l'URL.
    effect(() => this.charger(Number(this.id())));
  }

  protected basculerActif(): void {
    const p = this.patient();
    if (!p) return;
    const verbe = p.actif ? 'désactiver' : 'réactiver';
    if (!confirm(`Voulez-vous ${verbe} ce dossier ? (aucune suppression, RG12)`)) return;
    this.patientService.basculerActif(p.id).subscribe((maj) => this.patient.set(maj));
  }

  protected nouvelleDemande(): void {
    this.router.navigate(['/demandes/nouvelle'], { queryParams: { patient: this.patient()?.id } });
  }

  protected ouvrirCompte(): void {
    this.compte = { email: '', motDePasse: '' };
    this.erreurCompte.set('');
    this.compteOuvert.set(true);
  }

  /** POST /api/patients/{id}/compte */
  protected creerCompte(): void {
    const p = this.patient();
    if (!p) return;
    if (!this.compte.email.trim() || this.compte.motDePasse.length < 8) {
      this.erreurCompte.set('Email et mot de passe (8 caractères minimum) obligatoires.');
      return;
    }
    this.patientService.creerCompte(p.id, this.compte.email.trim(), this.compte.motDePasse).subscribe({
      next: (maj) => {
        this.patient.set(maj);
        this.compteOuvert.set(false);
      },
      error: (e) => this.erreurCompte.set(messageErreur(e)),
    });
  }

  protected apresModification(p: Patient): void {
    this.patient.set(p);
    this.formulaireOuvert.set(false);
  }

  private charger(id: number): void {
    forkJoin({
      patient: this.patientService.obtenir(id),
      demandes: this.patientService.historique(id),
      rdv: this.patientService.rendezVous(id),
    }).subscribe({
      next: (r) => {
        this.patient.set(r.patient);
        this.demandes.set(r.demandes);
        this.rendezVous.set([...r.rdv].sort((a, b) => b.date.localeCompare(a.date)));
      },
      error: () => this.router.navigate(['/patients']),
    });
  }
}
