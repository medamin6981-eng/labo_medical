import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { StatutDemande } from '../../core/models/enums';
import { Demande, Patient, RendezVous, StatistiquesJour } from '../../core/models/models';
import { DemandeService } from '../../core/services/demande.service';
import { PatientService } from '../../core/services/patient.service';
import { RendezVousService } from '../../core/services/rendez-vous.service';
import { AuthService } from '../../core/services/auth.service';
import { aujourdhui, calculerAge } from '../../shared/libelles';
import { Avatar, Badge, FcfaPipe } from '../../shared/ui';

/** Tableau de bord de la RÉCEPTIONNISTE (maquette « LifeCare ») : accueil, demandes, rendez-vous, encaissements. */
@Component({
  selector: 'app-tdb-reception',
  imports: [RouterLink, DatePipe, Badge, Avatar, FcfaPipe],
  templateUrl: './tdb-reception.html',
  styleUrl: './tdb.scss',
})
export class TdbReception {
  private readonly demandeService = inject(DemandeService);
  private readonly patientService = inject(PatientService);
  private readonly rdvService = inject(RendezVousService);
  protected readonly auth = inject(AuthService);

  protected readonly stats = signal<StatistiquesJour | null>(null);
  protected readonly demandes = signal<Demande[]>([]);
  protected readonly patients = signal<Patient[]>([]);
  protected readonly rendezVous = signal<RendezVous[]>([]);
  protected readonly calculerAge = calculerAge;

  /** File de travail : nombre de demandes à chaque étape (RG4). */
  protected readonly file = computed(() => {
    const compter = (s: StatutDemande) => this.demandes().filter((d) => d.statut === s).length;
    return [
      { libelle: 'À prélever', valeur: compter('CREEE'), classe: 'gris' },
      { libelle: 'Prélevées', valeur: compter('PRELEVEE'), classe: 'orange' },
      { libelle: 'En analyse', valeur: compter('EN_ANALYSE'), classe: 'bleu' },
      { libelle: 'À valider', valeur: compter('RESULTATS_SAISIS'), classe: 'violet' },
    ];
  });

  /** Demandes créées aujourd'hui (les plus récentes d'abord). */
  protected readonly demandesDuJour = computed(() => {
    const auj = aujourdhui();
    return this.demandes().filter((d) => d.dateCreation.startsWith(auj)).slice(0, 6);
  });

  protected readonly rdvDuJour = computed(() => {
    const auj = aujourdhui();
    return this.rendezVous()
      .filter((r) => r.date === auj && r.statut !== 'ANNULE')
      .sort((a, b) => a.heureDebut.localeCompare(b.heureDebut));
  });

  /** Répartition des montants du jour : part assurance / part patient (RG11). */
  protected readonly recette = computed(() => {
    const auj = aujourdhui();
    const duJour = this.demandes().filter((d) => d.dateCreation.startsWith(auj));
    const assurance = duJour.reduce((s, d) => s + d.partAssurance, 0);
    const patient = duJour.reduce((s, d) => s + d.partPatient, 0);
    const total = assurance + patient;
    return { assurance, patient, total, pctPatient: total ? Math.round((patient / total) * 100) : 0 };
  });

  constructor() {
    forkJoin({
      stats: this.demandeService.statistiques(),
      demandes: this.demandeService.lister(),
      patients: this.patientService.lister(),
      rdv: this.rdvService.lister(),
    }).subscribe((r) => {
      this.stats.set(r.stats);
      this.demandes.set(r.demandes);
      this.patients.set(r.patients.slice(-5).reverse());
      this.rendezVous.set(r.rdv);
    });
  }

  protected examens(d: Demande): string {
    return d.lignes.map((l) => l.examenCode).join(' · ');
  }
}
