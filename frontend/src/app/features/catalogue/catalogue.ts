import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { messageErreur } from '../../core/api/api.service';
import { TypeEchantillon } from '../../core/models/enums';
import { Bilan, Examen, FamilleExamen } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';
import { CatalogueService } from '../../core/services/catalogue.service';
import { Badge, FcfaPipe } from '../../shared/ui';

/** M3 – Catalogue des examens, valeurs de référence (RG8) et bilans. */
@Component({
  selector: 'app-catalogue',
  imports: [FormsModule, Badge, FcfaPipe],
  templateUrl: './catalogue.html',
  styleUrl: './catalogue.scss',
})
export class Catalogue {
  private readonly catalogue = inject(CatalogueService);
  protected readonly auth = inject(AuthService);

  protected readonly examens = signal<Examen[]>([]);
  protected readonly familles = signal<FamilleExamen[]>([]);
  protected readonly bilans = signal<Bilan[]>([]);
  protected readonly onglet = signal<'EXAMENS' | 'BILANS'>('EXAMENS');
  protected readonly familleChoisie = signal<number | null>(null);
  protected readonly recherche = signal('');
  protected readonly ouvert = signal<number | null>(null); // examen dont on montre les valeurs de référence
  protected readonly formulaireOuvert = signal(false);
  protected readonly erreur = signal('');

  protected readonly types: TypeEchantillon[] = ['SANG', 'URINE', 'SELLES', 'AUTRE'];

  protected readonly affiches = computed(() => {
    const q = this.recherche().trim().toLowerCase();
    const f = this.familleChoisie();
    return this.examens()
      .filter((e) => f === null || e.familleId === f)
      .filter((e) => !q || `${e.code} ${e.libelle}`.toLowerCase().includes(q));
  });

  /** Nouvel examen (administrateur). */
  protected nouveau = this.examenVide();

  constructor() {
    forkJoin({ e: this.catalogue.examens(), f: this.catalogue.familles(), b: this.catalogue.bilans() }).subscribe((r) => {
      this.examens.set(r.e);
      this.familles.set(r.f);
      this.bilans.set(r.b);
    });
  }

  protected libellesExamens(b: Bilan): string[] {
    return b.examenIds.map((id) => this.examens().find((e) => e.id === id)?.libelle ?? '?');
  }

  protected basculer(e: Examen): void {
    this.catalogue.basculerActif(e.id).subscribe((maj) =>
      this.examens.update((l) => l.map((x) => (x.id === maj.id ? maj : x))),
    );
  }

  protected creer(): void {
    const n = this.nouveau;
    if (!n.code || !n.libelle || !n.prix) {
      this.erreur.set('Code, libellé et prix sont obligatoires.');
      return;
    }
    this.catalogue.creer(n).subscribe({
      next: (e) => {
        this.examens.update((l) => [...l, e]);
        this.formulaireOuvert.set(false);
        this.nouveau = this.examenVide();
      },
      error: (err) => this.erreur.set(messageErreur(err)),
    });
  }

  private examenVide() {
    return {
      code: '', libelle: '', prix: 0, delaiHeures: 24, typeEchantillon: 'SANG' as TypeEchantillon, unite: '',
      familleId: 1,
      valeursReference: [
        { id: 0, sexe: 'M' as const, ageMin: 18, ageMax: 120, valeurMin: 0, valeurMax: 0 },
        { id: 0, sexe: 'F' as const, ageMin: 18, ageMax: 120, valeurMin: 0, valeurMax: 0 },
      ],
    };
  }
}
