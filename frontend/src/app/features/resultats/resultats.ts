import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { messageErreur } from '../../core/api/api.service';
import { Indicateur } from '../../core/models/enums';
import { Resultat } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';
import { ResultatService } from '../../core/services/resultat.service';
import { Badge } from '../../shared/ui';

type Onglet = 'A_SAISIR' | 'A_VALIDER' | 'VALIDES';

/**
 * M7 – Résultats.
 *  - Technicien : saisit les valeurs (onglet « À saisir »).
 *  - Biologiste : valide (« À valider ») ; un résultat validé est verrouillé
 *    et ne peut plus être que CORRIGÉ avec un motif (RG5, RG6).
 * Les résultats sont regroupés par demande, comme sur une feuille de paillasse.
 */
@Component({
  selector: 'app-resultats',
  imports: [FormsModule, RouterLink, DatePipe, Badge],
  templateUrl: './resultats.html',
  styleUrl: './resultats.scss',
})
export class Resultats {
  private readonly resultatService = inject(ResultatService);
  protected readonly auth = inject(AuthService);

  protected readonly resultats = signal<Resultat[]>([]);
  protected readonly onglet = signal<Onglet>(this.auth.aLeRole('BIOLOGISTE') ? 'A_VALIDER' : 'A_SAISIR');
  protected readonly message = signal<{ type: 'succes' | 'erreur'; texte: string } | null>(null);
  /** Valeurs en cours de saisie, par id de résultat. */
  protected brouillons: Record<number, string> = {};
  /** Correction d'un résultat validé (RG6). */
  protected readonly aCorriger = signal<Resultat | null>(null);
  protected correction = { valeur: '', motif: '' };

  protected readonly onglets: { cle: Onglet; libelle: string }[] = [
    { cle: 'A_SAISIR', libelle: 'À saisir' },
    { cle: 'A_VALIDER', libelle: 'À valider' },
    { cle: 'VALIDES', libelle: 'Validés' },
  ];

  /** Résultats de l'onglet courant, regroupés par demande. */
  protected readonly groupes = computed(() => {
    const filtres = this.resultats().filter((r) => this.dansOnglet(r, this.onglet()));
    const parDemande = new Map<number, Resultat[]>();
    for (const r of filtres) parDemande.set(r.demandeId, [...(parDemande.get(r.demandeId) ?? []), r]);
    return [...parDemande.values()].map((liste) => ({
      demandeId: liste[0].demandeId,
      numero: liste[0].demandeNumero,
      patient: liste[0].patientNom,
      liste,
    }));
  });

  constructor() {
    this.charger();
  }

  protected compter(o: Onglet): number {
    return this.resultats().filter((r) => this.dansOnglet(r, o)).length;
  }

  /**
   * Aperçu de l'indicateur pendant la saisie (RG8). La valeur officielle
   * est recalculée par le back-end à l'enregistrement.
   */
  protected apercu(r: Resultat): Indicateur | null {
    const v = Number(String(this.brouillons[r.id] ?? '').replace(',', '.'));
    if (!this.brouillons[r.id] || Number.isNaN(v) || r.valeurMin === null || r.valeurMax === null) return null;
    return v < r.valeurMin ? 'BAS' : v > r.valeurMax ? 'ELEVE' : 'NORMAL';
  }

  protected saisir(r: Resultat): void {
    const valeur = (this.brouillons[r.id] ?? '').trim();
    if (!valeur) return;
    this.executer(this.resultatService.saisir(r.id, valeur), `${r.examenCode} enregistré.`);
  }

  protected valider(r: Resultat): void {
    this.executer(this.resultatService.valider(r.id), `${r.examenCode} validé et verrouillé.`);
  }

  protected toutValider(liste: Resultat[]): void {
    liste.forEach((r) => this.valider(r));
  }

  protected ouvrirCorrection(r: Resultat): void {
    this.correction = { valeur: r.valeur ?? '', motif: '' };
    this.aCorriger.set(r);
  }

  protected corriger(): void {
    const r = this.aCorriger();
    if (!r) return;
    this.executer(this.resultatService.corriger(r.id, this.correction.valeur, this.correction.motif), 'Correction enregistrée et tracée.');
    this.aCorriger.set(null);
  }

  private dansOnglet(r: Resultat, o: Onglet): boolean {
    if (o === 'A_SAISIR') return r.valeur === null;
    if (o === 'A_VALIDER') return r.valeur !== null && !r.verrouille;
    return r.verrouille;
  }

  private executer<T>(action: Observable<T>, succes: string): void {
    action.subscribe({
      next: () => {
        this.message.set({ type: 'succes', texte: succes });
        this.charger();
      },
      error: (e) => this.message.set({ type: 'erreur', texte: messageErreur(e) }),
    });
  }

  private charger(): void {
    this.resultatService.lister().subscribe((l) => {
      this.resultats.set(l);
      for (const r of l) if (r.valeur !== null && !(r.id in this.brouillons)) this.brouillons[r.id] = r.valeur;
    });
  }
}
