import { DatePipe } from '@angular/common';
import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { messageErreur } from '../../core/api/api.service';
import { ORDRE_STATUTS_DEMANDE } from '../../core/models/enums';
import { Demande, Echantillon, Resultat } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';
import { DemandeService } from '../../core/services/demande.service';
import { EchantillonService } from '../../core/services/echantillon.service';
import { ResultatService } from '../../core/services/resultat.service';
import { LIBELLES } from '../../shared/libelles';
import { Avatar, Badge, FcfaPipe } from '../../shared/ui';
import { EtiquetteEchantillon } from '../echantillons/etiquette';

/** Acteur responsable de chaque statut (diagramme d'états de la demande). */
const ACTEURS: Record<string, string> = {
  CREEE: 'Réceptionniste', PRELEVEE: 'Préleveur', EN_ANALYSE: 'Technicien',
  RESULTATS_SAISIS: 'Technicien', VALIDEE: 'Biologiste', REMISE: 'Portail patient',
};
const ICONES: Record<string, string> = {
  CREEE: 'edit_note', PRELEVEE: 'vaccines', EN_ANALYSE: 'biotech',
  RESULTATS_SAISIS: 'edit_document', VALIDEE: 'verified', REMISE: 'outgoing_mail',
};

/** M4 – Détail d'une demande : frise des statuts (RG4), examens, échantillons, résultats. */
@Component({
  selector: 'app-demande-detail',
  imports: [RouterLink, DatePipe, Avatar, Badge, FcfaPipe, EtiquetteEchantillon],
  templateUrl: './demande-detail.html',
  styleUrl: './demande-detail.scss',
})
export class DemandeDetail {
  private readonly demandeService = inject(DemandeService);
  private readonly echantillonService = inject(EchantillonService);
  private readonly resultatService = inject(ResultatService);
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);

  readonly id = input.required<string>();

  protected readonly demande = signal<Demande | null>(null);
  protected readonly echantillons = signal<Echantillon[]>([]);
  protected readonly resultats = signal<Resultat[]>([]);
  protected readonly etiquette = signal<Echantillon | null>(null);
  protected readonly erreur = signal('');

  /** Étapes de la frise avec leur état : faite / courante / à venir. */
  protected readonly etapes = computed(() => {
    const courant = ORDRE_STATUTS_DEMANDE.indexOf(this.demande()?.statut ?? 'CREEE');
    return ORDRE_STATUTS_DEMANDE.map((s, i) => ({
      nom: LIBELLES[s].libelle,
      acteur: ACTEURS[s],
      icone: i < courant ? 'check' : ICONES[s],
      etat: i < courant ? 'faite' : i === courant ? 'courante' : '',
    }));
  });

  /** Le préleveur peut prélever si la demande est créée, ou après un rejet (RG10). */
  protected readonly peutPrelever = computed(() => {
    const d = this.demande();
    if (!d || !this.auth.aLeRole('PRELEVEUR')) return false;
    const actifs = this.echantillons().filter((e) => e.statut !== 'REJETE');
    return d.statut === 'CREEE' || (d.statut === 'PRELEVEE' && actifs.length === 0);
  });

  protected readonly compteRenduDispo = computed(() => {
    const s = this.demande()?.statut;
    return s === 'VALIDEE' || s === 'REMISE';
  });

  constructor() {
    effect(() => this.charger(Number(this.id())));
  }

  protected prelever(): void {
    const d = this.demande();
    if (!d) return;
    this.echantillonService.prelever(d.id).subscribe({
      next: (e) => {
        this.etiquette.set(e); // affiche l'étiquette à imprimer
        this.charger(d.id);
      },
      error: (err) => this.erreur.set(messageErreur(err)),
    });
  }

  private charger(id: number): void {
    forkJoin({
      d: this.demandeService.obtenir(id),
      e: this.echantillonService.deLaDemande(id),
      r: this.resultatService.deLaDemande(id),
    }).subscribe({
      next: (x) => {
        this.demande.set(x.d);
        this.echantillons.set(x.e);
        this.resultats.set(x.r);
      },
      error: () => this.router.navigate(['/demandes']),
    });
  }
}
