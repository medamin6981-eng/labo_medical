import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { messageErreur } from '../../core/api/api.service';
import { LieuRdv } from '../../core/models/enums';
import { Creneau, Demande, Patient, RendezVous } from '../../core/models/models';
import { PortailService } from '../../core/services/autres.service';
import { RendezVousService } from '../../core/services/rendez-vous.service';
import { aujourdhui } from '../../shared/libelles';
import { Badge, FcfaPipe } from '../../shared/ui';

/**
 * M9 – Portail patient (maquette « medux – Medical Test Results »).
 * Le patient ne voit QUE ses résultats validés (RG7) et ses rendez-vous.
 */
@Component({
  selector: 'app-portail',
  imports: [FormsModule, RouterLink, DatePipe, Badge, FcfaPipe],
  templateUrl: './portail.html',
  styleUrl: './portail.scss',
})
export class Portail {
  private readonly portail = inject(PortailService);
  private readonly rdvService = inject(RendezVousService);

  protected readonly dossier = signal<Patient | null>(null);
  protected readonly demandes = signal<Demande[]>([]);
  protected readonly rendezVous = signal<RendezVous[]>([]);
  protected readonly creneauxLibres = signal<Creneau[]>([]);
  protected readonly priseRdv = signal(false);
  protected readonly message = signal<{ type: 'succes' | 'erreur'; texte: string } | null>(null);
  protected form = { creneauId: 0, lieu: 'LABORATOIRE' as LieuRdv, adresseDomicile: '', motif: '' };

  protected readonly prochains = computed(() =>
    this.rendezVous()
      .filter((r) => r.date >= aujourdhui() && r.statut !== 'ANNULE')
      .sort((a, b) => (a.date + a.heureDebut).localeCompare(b.date + b.heureDebut)),
  );

  constructor() {
    this.charger();
  }

  protected ouvrirPriseRdv(): void {
    const debut = aujourdhui();
    const fin = new Date();
    fin.setDate(fin.getDate() + 10);
    this.rdvService.creneaux(debut, fin.toISOString().slice(0, 10)).subscribe((c) => {
      this.creneauxLibres.set(c.filter((x) => x.nbReservations < x.capacite && x.date >= debut));
      this.form = { creneauId: 0, lieu: 'LABORATOIRE', adresseDomicile: this.dossier()?.adresse ?? '', motif: '' };
      this.priseRdv.set(true);
    });
  }

  protected reserver(): void {
    const p = this.dossier();
    if (!p || !this.form.creneauId) return;
    this.rdvService.reserver({ patientId: p.id, ...this.form }).subscribe({
      next: () => {
        this.priseRdv.set(false);
        this.message.set({ type: 'succes', texte: 'Votre demande de rendez-vous est enregistrée. Le laboratoire va la confirmer.' });
        this.charger();
      },
      error: (e) => this.message.set({ type: 'erreur', texte: messageErreur(e) }),
    });
  }

  protected examens(d: Demande): string {
    return d.lignes.map((l) => l.examenLibelle).join(', ');
  }

  private charger(): void {
    forkJoin({ p: this.portail.monDossier(), d: this.portail.mesDemandes(), r: this.portail.mesRendezVous() }).subscribe((x) => {
      this.dossier.set(x.p);
      this.demandes.set(x.d);
      this.rendezVous.set(x.r);
    });
  }
}
