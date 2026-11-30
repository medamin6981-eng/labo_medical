import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable, forkJoin } from 'rxjs';
import { messageErreur } from '../../core/api/api.service';
import { LieuRdv } from '../../core/models/enums';
import { Creneau, Patient, RendezVous } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';
import { PatientService } from '../../core/services/patient.service';
import { RendezVousService } from '../../core/services/rendez-vous.service';
import { Badge } from '../../shared/ui';

const pad = (n: number) => String(n).padStart(2, '0');
const iso = (d: Date) => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;

/**
 * M5 – Agenda des rendez-vous (maquette « Youcare – Appointment »).
 * Vue semaine : une colonne par jour, une ligne par créneau.
 * Un créneau plein est grisé (RG9). Clic sur un créneau libre → réservation.
 */
@Component({
  selector: 'app-rendez-vous',
  imports: [FormsModule, DatePipe, Badge],
  templateUrl: './rendez-vous.html',
  styleUrl: './rendez-vous.scss',
})
export class RendezVousPage {
  private readonly rdvService = inject(RendezVousService);
  private readonly patientService = inject(PatientService);
  protected readonly auth = inject(AuthService);

  /** Lundi de la semaine affichée. */
  protected readonly lundi = signal(this.debutSemaine(new Date()));
  protected readonly creneaux = signal<Creneau[]>([]);
  protected readonly rendezVous = signal<RendezVous[]>([]);
  protected readonly patients = signal<Patient[]>([]);
  protected readonly selection = signal<RendezVous | null>(null);
  protected readonly creneauChoisi = signal<Creneau | null>(null);
  protected readonly message = signal<{ type: 'succes' | 'erreur'; texte: string } | null>(null);
  protected readonly modeReport = signal(false);

  protected form = { patientId: 0, lieu: 'LABORATOIRE' as LieuRdv, adresseDomicile: '', motif: '' };

  /** Les 6 jours ouvrés (lundi → samedi) de la semaine affichée. */
  protected readonly jours = computed(() =>
    Array.from({ length: 6 }, (_, i) => {
      const d = new Date(this.lundi());
      d.setDate(d.getDate() + i);
      return { date: iso(d), objet: d };
    }),
  );

  /** Plages horaires distinctes (lignes de la grille). */
  protected readonly plages = computed(() =>
    [...new Set(this.creneaux().map((c) => `${c.heureDebut}-${c.heureFin}`))].sort(),
  );

  protected readonly aujourdhui = iso(new Date());

  constructor() {
    this.patientService.lister().subscribe((p) => this.patients.set(p.filter((x) => x.actif)));
    this.charger();
  }

  protected changerSemaine(decalage: number): void {
    const d = new Date(this.lundi());
    d.setDate(d.getDate() + 7 * decalage);
    this.lundi.set(d);
    this.charger();
  }

  protected creneau(date: string, plage: string): Creneau | undefined {
    return this.creneaux().find((c) => c.date === date && `${c.heureDebut}-${c.heureFin}` === plage);
  }

  protected rdvDuCreneau(c: Creneau): RendezVous[] {
    return this.rendezVous().filter((r) => r.creneauId === c.id && r.statut !== 'ANNULE');
  }

  protected estComplet(c: Creneau): boolean {
    return c.nbReservations >= c.capacite; // Creneau.estComplet() – RG9
  }

  /** Clic sur un créneau : réservation, ou choix du nouveau créneau en mode report. */
  protected cliquerCreneau(c: Creneau): void {
    if (this.estComplet(c) || !this.auth.aLeRole('RECEPTIONNISTE')) return;
    const r = this.selection();
    if (this.modeReport() && r) {
      this.action(this.rdvService.reporter(r.id, c.id), 'Rendez-vous reporté.');
      this.modeReport.set(false);
      return;
    }
    this.form = { patientId: 0, lieu: 'LABORATOIRE', adresseDomicile: '', motif: '' };
    this.creneauChoisi.set(c);
  }

  protected reserver(): void {
    const c = this.creneauChoisi();
    if (!c) return;
    if (!this.form.patientId) return this.message.set({ type: 'erreur', texte: 'Choisissez un patient.' });
    this.action(
      this.rdvService.reserver({ creneauId: c.id, ...this.form }),
      'Rendez-vous enregistré.',
      () => this.creneauChoisi.set(null),
    );
  }

  protected confirmer(r: RendezVous): void {
    this.action(this.rdvService.confirmer(r.id), 'Rendez-vous confirmé.');
  }

  protected annuler(r: RendezVous): void {
    if (confirm('Annuler ce rendez-vous ?')) this.action(this.rdvService.annuler(r.id), 'Rendez-vous annulé.');
  }

  protected commencerReport(): void {
    this.modeReport.set(true);
    this.message.set({ type: 'succes', texte: 'Cliquez sur le nouveau créneau dans l\'agenda.' });
  }

  private action(obs: Observable<unknown>, texte: string, ensuite?: () => void): void {
    obs.subscribe({
      next: () => {
        this.message.set({ type: 'succes', texte });
        this.selection.set(null);
        ensuite?.();
        this.charger();
      },
      error: (e) => this.message.set({ type: 'erreur', texte: messageErreur(e) }),
    });
  }

  private charger(): void {
    const debut = iso(this.lundi());
    const fin = new Date(this.lundi());
    fin.setDate(fin.getDate() + 5);
    forkJoin({ c: this.rdvService.creneaux(debut, iso(fin)), r: this.rdvService.lister() }).subscribe((x) => {
      this.creneaux.set(x.c);
      this.rendezVous.set(x.r);
    });
  }

  private debutSemaine(d: Date): Date {
    const l = new Date(d);
    l.setDate(l.getDate() - ((l.getDay() + 6) % 7));
    return l;
  }
}
