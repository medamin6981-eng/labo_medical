import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Observable, forkJoin } from 'rxjs';
import { messageErreur } from '../../core/api/api.service';
import { StatutEchantillon } from '../../core/models/enums';
import { Demande, Echantillon } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';
import { DemandeService } from '../../core/services/demande.service';
import { EchantillonService } from '../../core/services/echantillon.service';
import { Avatar, Badge } from '../../shared/ui';
import { EtiquetteEchantillon } from './etiquette';

/**
 * M6 – Échantillons.
 *  - Préleveur : liste des demandes à prélever → crée l'échantillon + étiquette.
 *  - Technicien : réception, contrôle de conformité ou rejet avec motif (RG10).
 * Astuce : la zone de recherche accepte un scan de code-barres (douchette = clavier).
 */
@Component({
  selector: 'app-echantillons',
  imports: [FormsModule, RouterLink, DatePipe, Avatar, Badge, EtiquetteEchantillon],
  templateUrl: './echantillons.html',
  styleUrl: './echantillons.scss',
})
export class Echantillons {
  private readonly echantillonService = inject(EchantillonService);
  private readonly demandeService = inject(DemandeService);
  protected readonly auth = inject(AuthService);

  protected readonly echantillons = signal<Echantillon[]>([]);
  protected readonly demandes = signal<Demande[]>([]);
  protected readonly onglet = signal<StatutEchantillon>('PRELEVE');
  protected readonly recherche = signal('');
  protected readonly etiquette = signal<Echantillon | null>(null);
  protected readonly aRejeter = signal<Echantillon | null>(null);
  protected readonly message = signal<{ type: 'succes' | 'erreur'; texte: string } | null>(null);
  protected motifRejet = '';

  protected readonly onglets: { statut: StatutEchantillon; libelle: string }[] = [
    { statut: 'PRELEVE', libelle: 'À réceptionner' },
    { statut: 'RECEPTIONNE', libelle: 'À contrôler' },
    { statut: 'CONFORME', libelle: 'Conformes' },
    { statut: 'REJETE', libelle: 'Rejetés' },
  ];
  protected readonly motifsFrequents = ['Échantillon hémolysé', 'Volume insuffisant', 'Tube mal identifié', 'Flacon non stérile', 'Délai dépassé'];

  /** Demandes en attente de prélèvement : créées, ou dont l'échantillon a été rejeté (RG10). */
  protected readonly aPrelever = computed(() =>
    this.demandes().filter((d) => {
      const actifs = this.echantillons().filter((e) => e.demandeId === d.id && e.statut !== 'REJETE');
      return d.statut === 'CREEE' || (d.statut === 'PRELEVEE' && actifs.length === 0);
    }),
  );

  protected readonly affiches = computed(() => {
    const q = this.recherche().trim().toLowerCase();
    return this.echantillons()
      .filter((e) => (q ? true : e.statut === this.onglet())) // une recherche cherche dans tous les onglets
      .filter((e) => !q || `${e.identifiant} ${e.patientNom} ${e.demandeNumero}`.toLowerCase().includes(q));
  });

  constructor() {
    this.charger();
  }

  protected compter(s: StatutEchantillon): number {
    return this.echantillons().filter((e) => e.statut === s).length;
  }

  protected prelever(d: Demande): void {
    this.executer(this.echantillonService.prelever(d.id), (e) => {
      this.etiquette.set(e);
      return `Échantillon ${e.identifiant} créé pour ${d.patientNom}.`;
    });
  }

  protected receptionner(e: Echantillon): void {
    this.executer(this.echantillonService.receptionner(e.id), () => `${e.identifiant} réceptionné.`);
  }

  protected conforme(e: Echantillon): void {
    this.executer(this.echantillonService.declarerConforme(e.id), () => `${e.identifiant} conforme : la demande passe « En analyse ».`);
  }

  protected ouvrirRejet(e: Echantillon): void {
    this.motifRejet = '';
    this.aRejeter.set(e);
  }

  protected confirmerRejet(): void {
    const e = this.aRejeter();
    if (!e) return;
    this.executer(this.echantillonService.rejeter(e.id, this.motifRejet), () => {
      this.aRejeter.set(null);
      return `${e.identifiant} rejeté : un nouveau prélèvement est demandé (RG10).`;
    });
  }

  /** Lance une action, affiche un message puis recharge les listes. */
  private executer<T>(action: Observable<T>, succes: (r: T) => string): void {
    action.subscribe({
      next: (r) => {
        this.message.set({ type: 'succes', texte: succes(r) });
        this.charger();
      },
      error: (err) => this.message.set({ type: 'erreur', texte: messageErreur(err) }),
    });
  }

  private charger(): void {
    forkJoin({ e: this.echantillonService.lister(), d: this.demandeService.lister() }).subscribe((r) => {
      this.echantillons.set(r.e);
      this.demandes.set(r.d);
    });
  }
}
